package com.nongxiao.utils;

import cn.hutool.core.util.RandomUtil;

/**
 * 验证码生成工具
 */
public class VerifyCodeUtils {

    /**
     * 生成6位数字验证码
     */
    public static String generateCode() {
        return RandomUtil.randomNumbers(6);
    }

    /**
     * 生成短信验证码提示模板
     */
    public static String buildSmsTemplate(String code) {
        return "【农晓】您的验证码是：" + code + "，5分钟内有效。助您智慧种田，丰收有道！";
    }
}
