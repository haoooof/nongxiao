package com.nongxiao.interceptor;

import cn.hutool.core.util.StrUtil;
import com.nongxiao.common.Constants;
import com.nongxiao.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * JWT 认证拦截器 (Redis 可选)
 */
@Slf4j
@Component
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtils jwtUtils;

    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;

    public JwtInterceptor(JwtUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = request.getHeader("Authorization");
        if (StrUtil.isBlank(token) || !token.startsWith("Bearer ")) {
            response.setStatus(401);
            return false;
        }

        token = token.substring(7);
        if (!jwtUtils.validateToken(token)) {
            response.setStatus(401);
            return false;
        }

        // Redis 检查（仅当 Redis 可用时）
        if (redisTemplate != null) {
            try {
                String redisKey = Constants.REDIS_TOKEN_PREFIX + jwtUtils.getUserId(token);
                String cachedToken = (String) redisTemplate.opsForValue().get(redisKey);
                if (cachedToken == null || !cachedToken.equals(token)) {
                    response.setStatus(401);
                    return false;
                }
            } catch (Exception e) {
                log.warn("Redis不可用，跳过Token缓存检查");
            }
        }

        request.setAttribute("userId", jwtUtils.getUserId(token));
        request.setAttribute("username", jwtUtils.getUsername(token));
        request.setAttribute("role", jwtUtils.getRole(token));
        return true;
    }
}
