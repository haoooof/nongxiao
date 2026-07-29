package com.nongxiao.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 农作物实体
 */
@Data
@TableName("nx_crop")
public class Crop {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 作物名称 */
    private String name;

    /** 作物分类: grain/vegetable/fruit/economic */
    private String category;

    /** 作物图标 */
    private String icon;

    /** 种植季节 */
    private String plantingSeason;

    /** 生长周期（天） */
    private Integer growthCycle;

    /** 作物简介 */
    private String description;

    /** 排序 */
    private Integer sortOrder;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
