package com.petfuneral.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petfuneral.entity.User;

/**
 * 用户管理服务
 */
public interface UserService {

    /**
     * 分页查询用户
     */
    IPage<User> page(long current, long size, String keyword, Integer status);

    /**
     * 更新用户状态
     */
    void updateStatus(Long id, Integer status);

    /**
     * 根据 ID 查询
     */
    User getById(Long id);
}
