package com.nongxiao.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 病虫害实体
 */
@Data
@TableName("nx_pest_disease")
public class PestDisease {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 病虫害名称 */
    private String name;

    /** 所属作物ID */
    private Long cropId;

    /** 所属作物名称 */
    private String cropName;

    /** 类型: pest(虫害) / disease(病害) */
    private String type;

    /** 别名 */
    private String alias;

    /** 症状描述 */
    private String symptoms;

    /** 发生规律 */
    private String occurrenceRule;

    /** 危害部位 */
    private String harmPart;

    /** 图片URL列表（JSON数组） */
    private String images;

    /** 浏览次数 */
    private Integer viewCount;

    /** 搜索次数 */
    private Integer searchCount;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
