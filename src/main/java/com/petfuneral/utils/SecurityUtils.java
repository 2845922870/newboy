package com.petfuneral.utils;

import com.petfuneral.common.ResultCode;
import com.petfuneral.config.SecurityUserDetails;
import com.petfuneral.exception.BusinessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 当前登录用户工具
 */
public class SecurityUtils {

    private SecurityUtils() {
    }

    /**
     * 获取当前登录用户
     */
    public static SecurityUserDetails getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BusinessException(ResultCode.USER_NOT_LOGIN);
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof SecurityUserDetails) {
            return (SecurityUserDetails) principal;
        }
        throw new BusinessException(ResultCode.USER_NOT_LOGIN);
    }

    /**
     * 获取当前用户ID
     */
    public static Long getCurrentUserId() {
        return getCurrentUser().getId();
    }

    /**
     * 获取当前用户名
     */
    public static String getCurrentUsername() {
        return getCurrentUser().getUsername();
    }

    /**
     * 是否管理员
     */
    public static boolean isAdmin() {
        return getCurrentUser().isAdmin();
    }
}
