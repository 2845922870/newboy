package com.petfuneral.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Redis 工具类
 *
 * 所有方法均做容错处理：当 Redis 不可用时（连接失败/未部署），
 * 自动降级为无缓存模式，get 返回 null（走数据库）、hasKey 返回 true
 * （放行已通过 JWT 签名校验的请求），保证核心业务可用。
 */
@Slf4j
@Component
public class RedisUtils {

    private final RedisTemplate<String, Object> redisTemplate;
    private volatile boolean redisAvailable = true;
    private volatile long nextRetryTime = 0;

    public RedisUtils(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Redis 是否可用（连接失败后短时间内标记不可用，避免反复重试拖慢响应）
     */
    private boolean isAvailable() {
        if (redisAvailable) return true;
        // 30 秒后允许重试一次
        if (System.currentTimeMillis() > nextRetryTime) {
            redisAvailable = true;
            return true;
        }
        return false;
    }

    private void markUnavailable(Exception e) {
        redisAvailable = false;
        nextRetryTime = System.currentTimeMillis() + 30_000L;
        log.warn("Redis 不可用，降级为无缓存模式: {}", e.getMessage());
    }

    /**
     * 写入缓存（不设过期）
     */
    public void set(String key, Object value) {
        if (!isAvailable()) return;
        try {
            redisTemplate.opsForValue().set(key, value);
        } catch (Exception e) {
            markUnavailable(e);
        }
    }

    /**
     * 写入缓存并设置过期时间
     */
    public void set(String key, Object value, long timeout, TimeUnit timeUnit) {
        if (!isAvailable()) return;
        try {
            redisTemplate.opsForValue().set(key, value, timeout, timeUnit);
        } catch (Exception e) {
            markUnavailable(e);
        }
    }

    /**
     * 读取缓存
     */
    public Object get(String key) {
        if (!isAvailable()) return null;
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            markUnavailable(e);
            return null;
        }
    }

    /**
     * 删除缓存
     */
    public Boolean delete(String key) {
        if (!isAvailable()) return false;
        try {
            return redisTemplate.delete(key);
        } catch (Exception e) {
            markUnavailable(e);
            return false;
        }
    }

    /**
     * 按通配符模式删除缓存（使用 SCAN，生产安全）
     *
     * @param pattern 键模式，如 "service:item:list:*"
     */
    public void deleteByPattern(String pattern) {
        if (!isAvailable()) return;
        Set<String> keys = new HashSet<>();
        ScanOptions options = ScanOptions.scanOptions().match(pattern).count(100).build();
        try (Cursor<byte[]> cursor = redisTemplate.getConnectionFactory()
                .getConnection().scan(options)) {
            while (cursor.hasNext()) {
                keys.add(new String(cursor.next()));
            }
        } catch (Exception e) {
            markUnavailable(e);
            return;
        }
        if (!keys.isEmpty()) {
            try {
                redisTemplate.delete(keys);
            } catch (Exception e) {
                markUnavailable(e);
            }
        }
    }

    /**
     * 是否存在
     *
     * 注意：Redis 不可用时返回 true，表示"放行"。
     * 因为调用方（如 JwtAuthenticationFilter）已在 JWT 签名校验通过后
     * 才查询此 key，Redis 不可用时放行不会带来安全风险，
     * 仅失去"登出立即失效"能力（降级为纯 JWT 过期失效）。
     */
    public Boolean hasKey(String key) {
        if (!isAvailable()) return true;
        try {
            return redisTemplate.hasKey(key);
        } catch (Exception e) {
            markUnavailable(e);
            // Redis 不可用时放行（已通过 JWT 签名校验）
            return true;
        }
    }

    /**
     * 设置过期时间
     */
    public Boolean expire(String key, long timeout, TimeUnit timeUnit) {
        if (!isAvailable()) return false;
        try {
            return redisTemplate.expire(key, timeout, timeUnit);
        } catch (Exception e) {
            markUnavailable(e);
            return false;
        }
    }

    /**
     * 递增
     */
    public Long incr(String key, long delta) {
        if (!isAvailable()) return null;
        try {
            return redisTemplate.opsForValue().increment(key, delta);
        } catch (Exception e) {
            markUnavailable(e);
            return null;
        }
    }
}
