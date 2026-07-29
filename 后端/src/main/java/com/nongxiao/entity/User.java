package com.nongxiao.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户实体
 */
@Data
@TableName("nx_user")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户名 */
    private String username;

    /** 密码（加密存储） */
    private String password;

    /** 手机号 */
    private String phone;

    /** 昵称 */
    private String nickname;

    /** 头像 URL */
    private String avatar;

    /** 角色: farmer(农户) / expert(专家) / admin(管理员) */
    private String role;

    /** 专家专长领域（仅专家） */
    private String expertise;

    /** 专家简介（仅专家） */
    private String introduction;

    /** 专家认证状态: 0待审核 1通过 2拒绝 */
    private Integer expertStatus;

    /** 所在省份 */
    private String province;

    /** 所在城市 */
    private String city;

    /** 主要种植作物（逗号分隔，仅农户） */
    private String crops;

    /** 积分 */
    private Integer points;

    /** 状态: 0禁用 1正常 */
    private Integer status;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
