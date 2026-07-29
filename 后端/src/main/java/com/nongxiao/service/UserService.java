package com.nongxiao.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nongxiao.dto.LoginRequest;
import com.nongxiao.dto.RegisterRequest;
import com.nongxiao.entity.User;

import java.util.Map;

/**
 * 用户服务接口
 */
public interface UserService extends IService<User> {

    /**
     * 用户注册
     */
    Map<String, Object> register(RegisterRequest request);

    /**
     * 用户登录
     */
    Map<String, Object> login(LoginRequest request);

    /**
     * 发送短信验证码
     */
    void sendVerifyCode(String phone);

    /**
     * 退出登录
     */
    void logout(Long userId);

    /**
     * 通过Token获取当前用户
     */
    User getCurrentUser(Long userId);

    /**
     * 专家认证申请
     */
    void applyExpert(Long userId, String expertise, String introduction);

    /**
     * 审核专家认证
     */
    void auditExpert(Long userId, Integer status);
}
