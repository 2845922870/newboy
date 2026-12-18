package com.petfuneral.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 登录返回 VO
 */
@Data
public class LoginVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * token
     */
    private String token;

    /**
     * 用户ID
     */
    private Long id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 昵称/真实姓名
     */
    private String name;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 角色（USER/ADMIN）
     */
    private String role;
}
