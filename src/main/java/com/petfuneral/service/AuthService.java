package com.petfuneral.service;

import com.petfuneral.dto.LoginDTO;
import com.petfuneral.dto.RegisterDTO;
import com.petfuneral.vo.LoginVO;
import com.petfuneral.vo.UserInfoVO;

/**
 * 认证服务
 */
public interface AuthService {

    /**
     * 用户注册
     */
    void register(RegisterDTO dto);

    /**
     * 用户登录
     */
    LoginVO login(LoginDTO dto);

    /**
     * 用户登出
     */
    void logout(String token);

    /**
     * 管理员登录
     */
    LoginVO adminLogin(LoginDTO dto);

    /**
     * 获取当前用户信息
     */
    UserInfoVO currentUserInfo();
}
