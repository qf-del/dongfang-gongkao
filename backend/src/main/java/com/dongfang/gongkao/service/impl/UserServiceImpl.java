package com.dongfang.gongkao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dongfang.gongkao.dto.LoginDTO;
import com.dongfang.gongkao.entity.User;
import com.dongfang.gongkao.mapper.UserMapper;
import com.dongfang.gongkao.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    @Override
    public User loginOrRegister(LoginDTO dto) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUCode, dto.getNo()));

        LocalDateTime now = LocalDateTime.now();
        if (user != null) {
            user.setName(dto.getName());
            user.setPhone(dto.getPhone());
            user.setCollege(dto.getCollege());
            user.setMajor(dto.getMajor());
            user.setGrade(dto.getGrade());
            user.setCls(dto.getCls());
            user.setLastAt(now);
            user.setLoginCount((user.getLoginCount() == null ? 1 : user.getLoginCount()) + 1);
            userMapper.updateById(user);
        } else {
            user = new User();
            user.setUCode(dto.getNo());
            user.setName(dto.getName());
            user.setPhone(dto.getPhone());
            user.setCollege(dto.getCollege());
            user.setMajor(dto.getMajor());
            user.setGrade(dto.getGrade());
            user.setCls(dto.getCls());
            user.setFirstAt(now);
            user.setLastAt(now);
            user.setLoginCount(1);
            userMapper.insert(user);
        }
        return user;
    }
}
