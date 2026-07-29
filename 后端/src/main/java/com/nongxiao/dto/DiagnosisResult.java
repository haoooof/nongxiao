package com.nongxiao.dto;

import lombok.Data;

/**
 * 诊断结果响应
 */
@Data
public class DiagnosisResult {
    /** 病虫害名称 */
    private String diseaseName;
    /** 病虫害ID */
    private Long diseaseId;
    /** 置信度 */
    private Double confidence;
    /** 严重程度 */
    private Integer severity;
    /** 严重程度描述 */
    private String severityDesc;
    /** 症状匹配 */
    private String symptomMatch;
    /** AI 防治建议 */
    private String suggestion;
    /** 防治方法列表 */
    private Object controlMethods;
    /** 识别耗时 */
    private Long costTime;
    /** 是否为模拟结果（AI模型未加载） */
    private Boolean isMock;
}
