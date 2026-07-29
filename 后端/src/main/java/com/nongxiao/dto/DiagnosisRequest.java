package com.nongxiao.dto;

import lombok.Data;

/**
 * 病虫害诊断请求
 */
@Data
public class DiagnosisRequest {
    /** 图片 Base64 编码 */
    private String imageBase64;
    /** 图片 URL（二选一） */
    private String imageUrl;
    /** 作物类型 */
    private String cropType;
    /** 用户ID */
    private Long userId;
}
