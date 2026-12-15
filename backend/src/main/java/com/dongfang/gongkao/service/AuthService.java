package com.dongfang.gongkao.service;

import com.dongfang.gongkao.common.BusinessException;
import com.dongfang.gongkao.dto.*;
import com.dongfang.gongkao.entity.EmailCode;
import com.dongfang.gongkao.entity.SmsCode;
import com.dongfang.gongkao.entity.User;
import com.dongfang.gongkao.mapper.UserMapper;
import com.dongfang.gongkao.security.JwtUtil;
import com.dongfang.gongkao.security.AuthUser;
import com.dongfang.gongkao.security.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 认证服务：邮箱验证码、密码登录、注册、个人信息
 */
@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int CODE_TTL_MINUTES = 5;
    private static final int RESEND_SECONDS = 60;

    private final UserMapper userMapper;
    private final com.dongfang.gongkao.mapper.EmailCodeMapper emailCodeMapper;
    private final com.dongfang.gongkao.mapper.SmsCodeMapper smsCodeMapper;
    private final EmailService emailService;
    private final SmsService smsService;
    private final JwtUtil jwtUtil;
    private final String adminGate;
    private final String adminEmail;

    public AuthService(UserMapper userMapper,
                       com.dongfang.gongkao.mapper.EmailCodeMapper emailCodeMapper,
                       com.dongfang.gongkao.mapper.SmsCodeMapper smsCodeMapper,
                       EmailService emailService,
                       SmsService smsService,
                       JwtUtil jwtUtil,
                       @Value("${app.admin.gate:20242122129}") String adminGate,
                       @Value("${app.admin.email:admin@dongfang.com}") String adminEmail) {
        this.userMapper = userMapper;
        this.emailCodeMapper = emailCodeMapper;
        this.smsCodeMapper = smsCodeMapper;
        this.emailService = emailService;
        this.smsService = smsService;
        this.jwtUtil = jwtUtil;
        this.adminGate = adminGate;
        this.adminEmail = adminEmail;
    }

    /** 发送验证码（同一邮箱 60 秒内只允许一次） */
    public Map<String, Object> sendCode(String email, String scene) {
        String normalized = email.trim().toLowerCase();
        if ("REGISTER".equals(scene) && userMapper.findByEmail(normalized) != null) {
            throw new BusinessException("该邮箱已注册，请直接登录");
        }
        EmailCode last = emailCodeMapper.findLatest(normalized, scene);
        if (last != null && last.getCreatedAt() != null
                && last.getCreatedAt().plusSeconds(RESEND_SECONDS).isAfter(LocalDateTime.now())) {
            throw new BusinessException("验证码发送过于频繁，请 60 秒后再试");
        }
        String code = String.format("%06d", RANDOM.nextInt(1_000_000));
        EmailCode entity = new EmailCode();
        entity.setEmail(normalized);
        entity.setCode(code);
        entity.setScene(scene);
        entity.setExpireAt(LocalDateTime.now().plusMinutes(CODE_TTL_MINUTES));
        emailCodeMapper.insert(entity);

        boolean real = emailService.sendCode(normalized, code, scene);
        Map<String, Object> data = new HashMap<>();
        data.put("expireIn", CODE_TTL_MINUTES * 60);
        data.put("mode", real ? "smtp" : "console");
        if (!real) {
            // 降级模式方便本地/答辩演示，真实 SMTP 模式下不会返回验证码
            data.put("demoCode", code);
        }
        return data;
    }

    /** 发送短信验证码（同一手机号 60 秒内只允许一次） */
    public Map<String, Object> sendSmsCode(String phone, String scene) {
        String normalized = phone.trim();
        SmsCode last = smsCodeMapper.findLatest(normalized, scene);
        if (last != null && last.getCreatedAt() != null
                && last.getCreatedAt().plusSeconds(RESEND_SECONDS).isAfter(LocalDateTime.now())) {
            throw new BusinessException("验证码发送过于频繁，请 60 秒后再试");
        }
        smsCodeMapper.purgeOld();

        String code = String.format("%06d", RANDOM.nextInt(1_000_000));
        SmsCode entity = new SmsCode();
        entity.setPhone(normalized);
        entity.setCode(code);
        entity.setScene(scene);
        entity.setExpireAt(LocalDateTime.now().plusMinutes(CODE_TTL_MINUTES));
        smsCodeMapper.insert(entity);

        boolean real = smsService.sendLoginCode(normalized, code);
        Map<String, Object> data = new HashMap<>();
        data.put("expireIn", CODE_TTL_MINUTES * 60);
        data.put("mode", real ? "aliyun-sms" : "demo");
        if (!real) {
            // 演示模式方便本地/答辩展示；接入真实短信通道后不会回传验证码
            data.put("demoCode", code);
        }
        return data;
    }

    /** 手机号验证码登录：手机号首次登录自动创建学员账号 */
    @Transactional
    public LoginResult loginByPhone(SmsLoginRequest request) {
        String phone = request.getPhone().trim();
        SmsCode code = smsCodeMapper.findValid(phone, "LOGIN", request.getCode());
        if (code == null) {
            throw new BusinessException("验证码错误或已过期");
        }
        smsCodeMapper.markUsed(code.getId());

        User user = userMapper.findByPhone(phone);
        if (user == null) {
            user = new User();
            // sys_user.email 是非空唯一列，手机号用户用占位邮箱占位，避免与真实邮箱冲突
            user.setEmail(phone + "@sms.dongfang.com");
            user.setNickname(request.getNickname() == null || request.getNickname().isBlank()
                    ? "学员" + phone.substring(phone.length() - 4) : request.getNickname().trim());
            user.setPhone(phone);
            user.setRole("STUDENT");
            userMapper.insert(user);
            log.info("手机验证码首次登录，自动创建学员账号: {}", phone);
        }
        ensureEnabled(user);
        userMapper.touchLogin(user.getId());
        return issue(user);
    }

    /** 邮箱验证码登录：邮箱首次登录自动创建学员账号 */
    @Transactional
    public LoginResult loginByEmail(EmailLoginRequest request) {
        return loginByEmailWithRole(request.getEmail(), request.getCode(), request.getNickname(), null);
    }

    /**
     * 管理后台入口登录：只校验管理口令，通过后以系统管理员账号签发 ADMIN token。
     */
    @Transactional
    public LoginResult loginAsAdmin(AdminLoginRequest request) {
        if (request.getGateCode() == null || !adminGate.equals(request.getGateCode().trim())) {
            throw new BusinessException(403, "管理口令不正确");
        }
        User admin = userMapper.findByEmail(adminEmail);
        if (admin == null) {
            throw new BusinessException(500, "系统管理员账号不存在，请先执行 sql/init.sql");
        }
        ensureEnabled(admin);
        userMapper.touchLogin(admin.getId());
        log.info("管理后台口令登录成功: {}", admin.getEmail());
        return issue(admin, "ADMIN");
    }

    private LoginResult loginByEmailWithRole(String rawEmail, String rawCode, String nickname, String roleOverride) {
        String email = rawEmail.trim().toLowerCase();
        EmailCode code = emailCodeMapper.findValid(email, "LOGIN", rawCode);
        if (code == null) {
            throw new BusinessException("验证码错误或已过期");
        }
        emailCodeMapper.markUsed(code.getId());
        User user = userMapper.findByEmail(email);
        if (user == null) {
            user = new User();
            user.setEmail(email);
            user.setNickname(nickname == null || nickname.isBlank()
                    ? email.substring(0, email.indexOf('@')) : nickname.trim());
            user.setRole("STUDENT");
            userMapper.insert(user);
            log.info("邮箱验证码首次登录，自动创建学员账号: {}", email);
        }
        ensureEnabled(user);
        userMapper.touchLogin(user.getId());
        return issue(user, roleOverride == null ? user.getRole() : roleOverride);
    }

    public LoginResult loginByPassword(PasswordLoginRequest request) {
        User user = userMapper.findByEmail(request.getEmail().trim().toLowerCase());
        if (user == null || !PasswordUtil.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("邮箱或密码错误");
        }
        ensureEnabled(user);
        userMapper.touchLogin(user.getId());
        return issue(user);
    }

    @Transactional
    public LoginResult register(RegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        if (userMapper.findByEmail(email) != null) {
            throw new BusinessException("该邮箱已注册，请直接登录");
        }
        EmailCode code = emailCodeMapper.findValid(email, "REGISTER", request.getCode());
        if (code == null) {
            throw new BusinessException("验证码错误或已过期");
        }
        emailCodeMapper.markUsed(code.getId());
        User user = new User();
        user.setEmail(email);
        user.setNickname(request.getNickname().trim());
        user.setPhone(request.getPhone());
        user.setPassword(PasswordUtil.hash(request.getPassword()));
        user.setRole("STUDENT");
        userMapper.insert(user);
        return issue(user);
    }

    public void updateProfile(AuthUser user, String nickname, String phone) {
        User entity = new User();
        entity.setId(user.id());
        entity.setNickname(nickname);
        entity.setPhone(phone);
        userMapper.updateProfile(entity);
    }

    private void ensureEnabled(User user) {
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException(403, "账号已被禁用，请联系管理员");
        }
    }

    private LoginResult issue(User user) {
        return issue(user, user.getRole());
    }

    private LoginResult issue(User user, String role) {
        String token = jwtUtil.generate(user.getId(), user.getEmail(), user.getNickname(), role);
        return new LoginResult(token, user.getId(), user.getEmail(), user.getNickname(), role,
                jwtUtil.getExpireMillis() / 1000);
    }
}
