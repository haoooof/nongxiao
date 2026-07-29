package com.nongxiao.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 诊断记录实体
 */
@Data
@TableName("nx_diagnosis_record")
public class DiagnosisRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 上传图片URL */
    private String imageUrl;

    /** 作物类型 */
    private String cropType;

    /** 识别结果 - 病虫害名称 */
    private String diseaseName;

    /** 识别结果 - 病虫害ID */
    private Long diseaseId;

    /** 识别置信度 */
    private Double confidence;

    /** 严重程度: 1轻度 2中度 3重度 */
    private Integer severity;

    /** AI 防治建议 */
    private String suggestion;

    /** 识别耗时（毫秒） */
    private Long costTime;

    /** 用户反馈: 1准确 2不准确 0未反馈 */
    private Integer feedback;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
