package com.petfuneral.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.petfuneral.common.Result;
import com.petfuneral.common.ResultCode;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.Collections;

/**
 * Spring Security 配置
 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final ObjectMapper objectMapper;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        // 不在这里绑定具体 UserDetailsService，登录由业务层自行校验后生成 JWT
        // 留空即可，认证上下文由 JwtAuthenticationFilter 设置
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                // 开启 CORS（使用下面的 CorsConfigurationSource）
                .cors().and()
                // 关闭 CSRF（无状态 JWT）
                .csrf().disable()
                // 无状态会话
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                .authorizeRequests()
                // 预检请求放行
                .antMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                // 公开接口
                .antMatchers(
                        "/api/auth/login",
                        "/api/auth/register",
                        "/api/admin/auth/login"
                ).permitAll()
                // 静态资源与文档
                .antMatchers(
                        "/upload/**",
                        "/swagger-ui/**",
                        "/swagger-ui.html",
                        "/v3/api-docs/**",
                        "/webjars/**",
                        "/swagger-resources/**"
                ).permitAll()
                // 需登录的 GET 接口（提前声明，避免被下面的公开规则误放行）
                .antMatchers(HttpMethod.GET,
                        "/api/memorials/my"
                ).authenticated()
                // 公开浏览接口
                .antMatchers(HttpMethod.GET,
                        "/api/services",
                        "/api/services/**",
                        "/api/service-categories",
                        "/api/packages",
                        "/api/packages/**",
                        "/api/memorials",
                        "/api/memorials/**",
                        "/api/memorials/*/messages",
                        "/api/products",
                        "/api/products/**"
                ).permitAll()
                // 管理端需要 ADMIN 角色
                .antMatchers("/api/admin/**").hasRole("ADMIN")
                // 其余 /api/** 需认证
                .antMatchers("/api/**").authenticated()
                .anyRequest().permitAll()
                .and()
                // 注册 JWT 过滤器
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                // 禁用默认表单登录与缓存
                .formLogin().disable()
                .httpBasic().disable()
                .logout().disable();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(Collections.singletonList("*"));
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(Collections.singletonList("*"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    /**
     * 未认证/无权限时返回 JSON（可选，主要过滤器已处理上下文）
     */
    private String writeJson(ResultCode resultCode) {
        try {
            return objectMapper.writeValueAsString(Result.error(resultCode));
        } catch (Exception e) {
            return "{}";
        }
    }
}
