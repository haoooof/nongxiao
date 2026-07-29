package com.nongxiao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nongxiao.entity.KnowledgeArticle;
import com.nongxiao.mapper.KnowledgeArticleMapper;
import com.nongxiao.service.KnowledgeArticleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class KnowledgeArticleServiceImpl extends ServiceImpl<KnowledgeArticleMapper, KnowledgeArticle>
        implements KnowledgeArticleService {

    @Override
    public List<KnowledgeArticle> getByCategory(String category, int pageNum, int pageSize) {
        Page<KnowledgeArticle> page = page(new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<KnowledgeArticle>()
                        .eq(KnowledgeArticle::getCategory, category)
                        .eq(KnowledgeArticle::getPublishStatus, 1)
                        .orderByDesc(KnowledgeArticle::getCreateTime));
        return page.getRecords();
    }

    @Override
    public List<KnowledgeArticle> getRecommended(int limit) {
        return list(new LambdaQueryWrapper<KnowledgeArticle>()
                .eq(KnowledgeArticle::getPublishStatus, 1)
                .orderByDesc(KnowledgeArticle::getViewCount)
                .last("LIMIT " + limit));
    }

    @Override
    public List<KnowledgeArticle> getHotArticles(int limit) {
        return list(new LambdaQueryWrapper<KnowledgeArticle>()
                .eq(KnowledgeArticle::getPublishStatus, 1)
                .orderByDesc(KnowledgeArticle::getLikeCount)
                .last("LIMIT " + limit));
    }

    @Override
    public void likeArticle(Long articleId) {
        KnowledgeArticle article = getById(articleId);
        if (article != null) {
            article.setLikeCount(article.getLikeCount() != null ? article.getLikeCount() + 1 : 1);
            updateById(article);
        }
    }

    @Override
    public void collectArticle(Long articleId, Long userId) {
        KnowledgeArticle article = getById(articleId);
        if (article != null) {
            article.setCollectCount(article.getCollectCount() != null ? article.getCollectCount() + 1 : 1);
            updateById(article);
        }
    }
}
