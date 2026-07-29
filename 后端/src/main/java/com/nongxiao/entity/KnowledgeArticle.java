package com.nongxiao.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 农业知识文章实体
 */
@Data
@TableName("nx_knowledge_article")
public class KnowledgeArticle {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 文章标题 */
    private String title;

    /** 文章内容（富文本） */
    private String content;

    /** 摘要 */
    private String summary;

    /** 封面图 */
    private String coverImage;

    /** 分类: pest_control/fertilization/cultivation/weather/policy */
    private String category;

    /** 关联作物ID */
    private Long cropId;

    /** 关联作物名称 */
    private String cropName;

    /** 关联病虫害ID */
    private Long pestDiseaseId;

    /** 文章来源 */
    private String source;

    /** 作者 */
    private String author;

    /** 浏览次数 */
    private Integer viewCount;

    /** 点赞数 */
    private Integer likeCount;

    /** 收藏数 */
    private Integer collectCount;

    /** 发布状态: 0草稿 1已发布 */
    private Integer publishStatus;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
