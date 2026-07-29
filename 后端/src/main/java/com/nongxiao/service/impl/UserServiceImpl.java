package com.nongxiao.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nongxiao.common.BusinessException;
import com.nongxiao.common.Constants;
import com.nongxiao.dto.LoginRequest;
import com.nongxiao.dto.RegisterRequest;
import com.nongxiao.entity.User;
import com.nongxiao.mapper.UserMapper;
import com.nongxiao.service.UserService;
import com.nongxiao.utils.JwtUtils;
import com.nongxiao.utils.VerifyCodeUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final JwtUtils jwtUtils;

    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;

    /** 内存存储，Redis 不可用时的降级方案 */
    private final Map<String, String> memoryTokens = new ConcurrentHashMap<>();
    private final Map<String, String> memoryCodes = new ConcurrentHashMap<>();

    public UserServiceImpl(JwtUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
    }

    private void saveToRedis(String key, String value, long timeout, TimeUnit unit) {
        if (redisTemplate != null) {
            try {
                redisTemplate.opsForValue().set(key, value, timeout, unit);
                return;
            } catch (Exception e) {
                log.warn("Redis不可用，使用内存存储: {}", key);
            }
        }
        memoryTokens.put(key, value);
    }

    private String getFromRedis(String key) {
        if (redisTemplate != null) {
            try {
                return (String) redisTemplate.opsForValue().get(key);
            } catch (Exception e) {
                log.warn("Redis不可用，从内存读取: {}", key);
            }
        }
        return memoryTokens.get(key);
    }

    private void deleteFromRedis(String key) {
        if (redisTemplate != null) {
            try {
                redisTemplate.delete(key);
                return;
            } catch (Exception e) {
                log.warn("Redis不可用，从内存删除: {}", key);
            }
        }
        memoryTokens.remove(key);
        memoryCodes.remove(key);
    }

    @Override
    public Map<String, Object> register(RegisterRequest request) {
        // 校验验证码
        String codeKey = Constants.REDIS_VERIFY_CODE + request.getPhone();
        String cachedCode = getFromRedis(codeKey);
        if (cachedCode == null || !cachedCode.equals(request.getVerifyCode())) {
            throw new BusinessException("验证码错误或已过期");
        }

        long count = count(new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(SecureUtil.md5(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setNickname(StrUtil.isNotBlank(request.getNickname()) ? request.getNickname() : request.getUsername());
        user.setRole(request.getRole());
        user.setProvince(request.getProvince());
        user.setCity(request.getCity());
        user.setCrops(request.getCrops());
        user.setPoints(100);
        user.setStatus(1);
        save(user);

        deleteFromRedis(codeKey);

        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole());
        saveToRedis(Constants.REDIS_TOKEN_PREFIX + user.getId(), token, 7, TimeUnit.DAYS);

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
        return result;
    }

    @Override
    public Map<String, Object> login(LoginRequest request) {
        User user = getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.getUsername()));

        if (user == null || !SecureUtil.md5(request.getPassword()).equals(user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        if (user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }

        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole());
        saveToRedis(Constants.REDIS_TOKEN_PREFIX + user.getId(), token, 7, TimeUnit.DAYS);

        user.setPassword(null);
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
        return result;
    }

    @Override
    public void sendVerifyCode(String phone) {
        String code = VerifyCodeUtils.generateCode();
        saveToRedis(Constants.REDIS_VERIFY_CODE + phone, code, 5, TimeUnit.MINUTES);
        System.out.println("【农晓】验证码：" + code + "，5分钟内有效。");
    }

    @Override
    public void logout(Long userId) {
        deleteFromRedis(Constants.REDIS_TOKEN_PREFIX + userId);
    }

    @Override
    public User getCurrentUser(Long userId) {
        User user = getById(userId);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }

    @Override
    public void applyExpert(Long userId, String expertise, String introduction) {
        User user = getById(userId);
        if (user == null || !"farmer".equals(user.getRole())) {
            throw new BusinessException("只有农户可以申请成为专家");
        }
        user.setExpertise(expertise);
        user.setIntroduction(introduction);
        user.setExpertStatus(0);
        updateById(user);
    }

    @Override
    public void auditExpert(Long userId, Integer status) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setExpertStatus(status);
        if (status == 1) {
            user.setRole("expert");
        }
        updateById(user);
    }
}
