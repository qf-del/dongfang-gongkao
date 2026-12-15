package com.dongfang.gongkao.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

/**
 * 邮件发送服务。
 * 配置了 spring.mail.host 时走真实 SMTP；未配置时降级为控制台输出验证码（本地开发/答辩演示友好）。
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    @Value("${spring.mail.username:}")
    private String fromAddress;

    @Value("${app.mail.from-name:东方公考 · 杨林校区}")
    private String fromName;

    public EmailService(ObjectProvider<JavaMailSender> mailSenderProvider) {
        this.mailSenderProvider = mailSenderProvider;
    }

    public boolean isRealMailEnabled() {
        JavaMailSender sender = mailSenderProvider.getIfAvailable();
        return sender != null && fromAddress != null && !fromAddress.isBlank();
    }

    /**
     * @return true 表示已真实投递；false 表示降级为控制台输出
     */
    public boolean sendCode(String to, String code, String scene) {
        String title = "【东方公考·杨林校区】" + ("REGISTER".equals(scene) ? "注册" : "登录") + "验证码";
        String html = """
                <div style="font-family:-apple-system,'PingFang SC',sans-serif;padding:24px;background:#f6f8fa">
                  <div style="max-width:520px;margin:0 auto;background:#fff;border-radius:12px;padding:28px">
                    <h2 style="color:#2f6fed;margin:0 0 12px">东方公考 · 杨林校区</h2>
                    <p style="color:#333;font-size:15px">您好，本次操作的验证码为：</p>
                    <p style="font-size:32px;letter-spacing:8px;font-weight:700;color:#2f6fed;margin:16px 0">%s</p>
                    <p style="color:#888;font-size:13px">验证码 5 分钟内有效，请勿转发给他人。如非本人操作请忽略本邮件。</p>
                  </div>
                </div>
                """.formatted(code);
        if (!isRealMailEnabled()) {
            log.warn("[邮件降级模式] 未配置 SMTP，验证码直接输出到控制台 -> {} : {}", to, code);
            return false;
        }
        try {
            MimeMessage message = mailSenderProvider.getObject().createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromAddress, fromName);
            helper.setTo(to);
            helper.setSubject(title);
            helper.setText(html, true);
            mailSenderProvider.getObject().send(message);
            log.info("验证码邮件已发送 -> {}", to);
            return true;
        } catch (MessagingException | java.io.UnsupportedEncodingException e) {
            log.error("邮件发送失败 -> {}: {}", to, e.getMessage());
            throw new com.dongfang.gongkao.common.BusinessException(500, "验证码邮件发送失败，请稍后重试或改用密码登录");
        }
    }
}
