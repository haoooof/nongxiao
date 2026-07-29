package com.nongxiao.controller;

import com.nongxiao.common.Result;
import com.nongxiao.entity.KnowledgeArticle;
import com.nongxiao.service.KnowledgeArticleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 农业知识文章控制器
 */
@Api(tags = "农业知识库")
@RestController
@RequestMapping("/api/knowledge")
@RequiredArgsConstructor
public class KnowledgeArticleController {

    private final KnowledgeArticleService knowledgeService;

    @ApiOperation("按分类获取文章")
    @GetMapping("/category/{category}")
    public Result<List<KnowledgeArticle>> getByCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(knowledgeService.getByCategory(category, pageNum, pageSize));
    }

    @ApiOperation("推荐文章")
    @GetMapping("/recommended")
    public Result<List<KnowledgeArticle>> getRecommended(@RequestParam(defaultValue = "5") int limit) {
        return Result.success(knowledgeService.getRecommended(limit));
    }

    @ApiOperation("热门文章")
    @GetMapping("/hot")
    public Result<List<KnowledgeArticle>> getHot(@RequestParam(defaultValue = "5") int limit) {
        return Result.success(knowledgeService.getHotArticles(limit));
    }

    @ApiOperation("文章详情")
    @GetMapping("/detail/{id}")
    public Result<KnowledgeArticle> detail(@PathVariable Long id) {
        KnowledgeArticle article = knowledgeService.getById(id);
        if (article != null) {
            article.setViewCount(article.getViewCount() != null ? article.getViewCount() + 1 : 1);
            knowledgeService.updateById(article);
        }
        return Result.success(article);
    }

    @ApiOperation("点赞文章")
    @PostMapping("/like/{id}")
    public Result<?> like(@PathVariable Long id) {
        knowledgeService.likeArticle(id);
        return Result.success();
    }

    @ApiOperation("收藏文章")
    @PostMapping("/collect/{id}")
    public Result<?> collect(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        knowledgeService.collectArticle(id, userId);
        return Result.success();
    }
}
