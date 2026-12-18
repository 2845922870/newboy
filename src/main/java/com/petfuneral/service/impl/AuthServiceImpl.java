package com.petfuneral.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petfuneral.common.ResultCode;
import com.petfuneral.dto.LoginDTO;
import com.petfuneral.dto.RegisterDTO;
import com.petfuneral.entity.Admin;
import com.petfuneral.entity.User;
import com.petfuneral.exception.BusinessException;
import com.petfuneral.mapper.AdminMapper;
import com.petfuneral.mapper.UserMapper;
import com.petfuneral.service.AuthService;
import com.petfuneral.utils.JwtUtils;
import com.petfuneral.utils.RedisUtils;
import com.petfuneral.utils.SecurityUtils;
import com.petfuneral.vo.LoginVO;
import com.petfuneral.vo.UserInfoVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

/**
 * 认证服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final AdminMapper adminMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final RedisUtils redisUtils;

    private static final String REDIS_TOKEN_PREFIX = "auth:token:";
    private static final String REDIS_ADMIN_TOKEN_PREFIX = "admin:token:";

    @Override
    public void register(RegisterDTO dto) {
        // 校验用户名唯一
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (count != null && count > 0) {
            throw new BusinessException(ResultCode.USER_ALREADY_EXIST);
        }
        // 手机号唯一性（若填写）
        if (StringUtils.hasText(dto.getPhone())) {
            Long phoneCount = userMapper.selectCount(new LambdaQueryWrapper<User>()
                    .eq(User::getPhone, dto.getPhone()));
            if (phoneCount != null && phoneCount > 0) {
                throw new BusinessException("手机号已被使用");
            }
        }
        User user = new User();
        BeanUtils.copyProperties(dto, user);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setStatus(1);
        user.setMemberLevel(0);
        user.setGender(dto.getGender() == null ? 0 : dto.getGender());
        userMapper.insert(user);
        log.info("用户注册成功: {}", dto.getUsername());
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException(ResultCode.USER_DISABLED);
        }
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.USER_PASSWORD_ERROR);
        }
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), "USER", false);
        redisUtils.set(REDIS_TOKEN_PREFIX + token, user.getId(), 7, TimeUnit.DAYS);
        return buildLoginVO(token, user.getId(), user.getUsername(),
                user.getNickname() != null ? user.getNickname() : user.getUsername(),
                user.getAvatar(), "USER");
    }

    @Override
    public void logout(String token) {
        if (StringUtils.hasText(token)) {
            // 去除 "Bearer " 前缀，与登录时存的 Redis key 保持一致
            String rawToken = token.startsWith(jwtUtils.getPrefix())
                    ? token.substring(jwtUtils.getPrefix().length())
                    : token;
            redisUtils.delete(REDIS_TOKEN_PREFIX + rawToken);
            redisUtils.delete(REDIS_ADMIN_TOKEN_PREFIX + rawToken);
        }
    }

    @Override
    public LoginVO adminLogin(LoginDTO dto) {
        Admin admin = adminMapper.selectOne(new LambdaQueryWrapper<Admin>()
                .eq(Admin::getUsername, dto.getUsername()));
        if (admin == null) {
            throw new BusinessException(ResultCode.ADMIN_NOT_EXIST);
        }
        if (admin.getStatus() != null && admin.getStatus() == 0) {
            throw new BusinessException(ResultCode.USER_DISABLED);
        }
        if (!passwordEncoder.matches(dto.getPassword(), admin.getPassword())) {
            throw new BusinessException(ResultCode.USER_PASSWORD_ERROR);
        }
        // 更新最后登录时间
        Admin update = new Admin();
        update.setId(admin.getId());
        update.setLastLoginTime(LocalDateTime.now());
        adminMapper.updateById(update);
        String token = jwtUtils.generateToken(admin.getId(), admin.getUsername(), "ADMIN", true);
        redisUtils.set(REDIS_ADMIN_TOKEN_PREFIX + token, admin.getId(), 1, TimeUnit.DAYS);
        return buildLoginVO(token, admin.getId(), admin.getUsername(),
                admin.getRealName() != null ? admin.getRealName() : admin.getUsername(),
                null, "ADMIN");
    }

    @Override
    public UserInfoVO currentUserInfo() {
        Long userId = SecurityUtils.getCurrentUserId();
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }
        UserInfoVO vo = new UserInfoVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }

    private LoginVO buildLoginVO(String token, Long id, String username, String name, String avatar, String role) {
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setId(id);
        vo.setUsername(username);
        vo.setName(name);
        vo.setAvatar(avatar);
        vo.setRole(role);
        return vo;
    }
}
