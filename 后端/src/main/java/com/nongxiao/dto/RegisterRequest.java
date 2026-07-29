package com.nongxiao.dto;

import lombok.Data;

/**
 * 用户注册请求
 */
@Data
public class RegisterRequest {
    private String username;
    private String password;
    private String phone;
    private String nickname;
    private String role;
    private String province;
    private String city;
    private String crops;
    private String verifyCode;
}
