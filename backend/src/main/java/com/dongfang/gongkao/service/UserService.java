package com.dongfang.gongkao.service;

import com.dongfang.gongkao.dto.LoginDTO;
import com.dongfang.gongkao.entity.User;

/**
 * 用户服务 —— 前端登记登录
 */
public interface UserService {
    User loginOrRegister(LoginDTO dto);
}
