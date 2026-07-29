package com.nongxiao.common;

/**
 * 常量定义
 */
public class Constants {

    /** 用户角色 */
    public static final String ROLE_FARMER = "farmer";      // 农户
    public static final String ROLE_EXPERT = "expert";      // 专家
    public static final String ROLE_ADMIN = "admin";        // 管理员

    /** 问诊状态 */
    public static final int CONSULT_PENDING = 0;            // 待接诊
    public static final int CONSULT_ONGOING = 1;            // 问诊中
    public static final int CONSULT_FINISHED = 2;           // 已完成
    public static final int CONSULT_CANCELLED = 3;          // 已取消

    /** 病虫害严重程度 */
    public static final int SEVERITY_MILD = 1;              // 轻度
    public static final int SEVERITY_MODERATE = 2;          // 中度
    public static final int SEVERITY_SEVERE = 3;            // 重度

    /** 防治方法类型 */
    public static final int METHOD_CHEMICAL = 1;            // 化学防治
    public static final int METHOD_BIOLOGICAL = 2;          // 生物防治
    public static final int METHOD_AGRICULTURAL = 3;        // 农业防治
    public static final int METHOD_PHYSICAL = 4;            // 物理防治

    /** Redis Key 前缀 */
    public static final String REDIS_TOKEN_PREFIX = "nongxiao:token:";
    public static final String REDIS_VERIFY_CODE = "nongxiao:verify:";
    public static final String REDIS_DIAGNOSIS_LIMIT = "nongxiao:diag:";
}
