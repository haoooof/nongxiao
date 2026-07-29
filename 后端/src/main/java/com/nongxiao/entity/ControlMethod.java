package com.nongxiao.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 防治方法实体
 */
@Data
@TableName("nx_control_method")
public class ControlMethod {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属病虫害ID */
    private Long pestDiseaseId;

    /** 防治类型: 1化学 2生物 3农业 4物理 */
    private Integer methodType;

    /** 防治方法标题 */
    private String title;

    /** 详细内容 */
    private String content;

    /** 推荐农药名称（化学防治） */
    private String pesticideName;

    /** 稀释倍数/用量 */
    private String dosage;

    /** 安全间隔期（天） */
    private Integer safetyInterval;

    /** 注意事项 */
    private String precautions;

    /** 排序 */
    private Integer sortOrder;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
