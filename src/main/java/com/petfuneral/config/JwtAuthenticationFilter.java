package com.petfuneral.config;

import com.petfuneral.utils.JwtUtils;
import com.petfuneral.utils.RedisUtils;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * JWT 认证过滤器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final RedisUtils redisUtils;

    private static final String REDIS_TOKEN_PREFIX = "auth:token:";
    private static final String REDIS_ADMIN_TOKEN_PREFIX = "admin:token:";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String token = resolveToken(request);
        if (StringUtils.hasText(token) && jwtUtils.validateToken(token)) {
            try {
                // 校验 Redis 中 token 是否仍存在（登出会删除，实现立即失效）
                boolean userTokenValid = redisUtils.hasKey(REDIS_TOKEN_PREFIX + token);
                boolean adminTokenValid = redisUtils.hasKey(REDIS_ADMIN_TOKEN_PREFIX + token);
                if (!userTokenValid && !adminTokenValid) {
                    // token 已登出，拒绝认证
                    SecurityContextHolder.clearContext();
                    filterChain.doFilter(request, response);
                    return;
                }
                Claims claims = jwtUtils.parseToken(token);
                // 稳健解析 id（jjwt 反序列化数字可能是 Integer 或 Long）
                Object idObj = claims.get("id");
                Long id = null;
                if (idObj instanceof Number) {
                    id = ((Number) idObj).longValue();
                }
                String username = claims.get("username", String.class);
                String role = claims.get("role", String.class);
                Boolean isAdmin = claims.get("isAdmin", Boolean.class);
                boolean admin = isAdmin != null && isAdmin;

                SecurityUserDetails details = new SecurityUserDetails(id, username, "", role, admin, true);
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (Exception e) {
                log.warn("解析 token 失败: {}", e.getMessage());
                SecurityContextHolder.clearContext();
            }
        }
        filterChain.doFilter(request, response);
    }

    /**
     * 从请求头中提取 token
     */
    private String resolveToken(HttpServletRequest request) {
        String header = request.getHeader(jwtUtils.getHeader());
        if (StringUtils.hasText(header) && header.startsWith(jwtUtils.getPrefix())) {
            return header.substring(jwtUtils.getPrefix().length());
        }
        return null;
    }
}
