package com.nongxiao.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nongxiao.entity.KnowledgeArticle;

import java.util.List;

/**
 * 知识文章服务接口
 */
public interface KnowledgeArticleService extends IService<KnowledgeArticle> {

    /**
     * 按分类获取文章列表
     */
    List<KnowledgeArticle> getByCategory(String category, int pageNum, int pageSize);

    /**
     * 获取推荐文章
     */
    List<KnowledgeArticle> getRecommended(int limit);

    /**
     * 获取热门文章
     */
    List<KnowledgeArticle> getHotArticles(int limit);

    /**
     * 点赞文章
     */
    void likeArticle(Long articleId);

    /**
     * 收藏文章
     */
    void collectArticle(Long articleId, Long userId);
}
