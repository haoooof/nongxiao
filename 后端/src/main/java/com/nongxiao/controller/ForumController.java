package com.nongxiao.controller;

import com.nongxiao.common.Result;
import com.nongxiao.entity.ForumPost;
import com.nongxiao.entity.ForumComment;
import com.nongxiao.service.ForumService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@Api(tags = "论坛社区")
@RestController
@RequestMapping("/api/forum")
@RequiredArgsConstructor
public class ForumController {

    private final ForumService forumService;

    @ApiOperation("发帖")
    @PostMapping("/post")
    public Result<ForumPost> createPost(HttpServletRequest request,
                                         @RequestParam String title,
                                         @RequestParam String content,
                                         @RequestParam(required = false) String images,
                                         @RequestParam(required = false, defaultValue = "qa") String category,
                                         @RequestParam(required = false, defaultValue = "0") Integer points) {
        Long userId = (Long) request.getAttribute("userId");
        String username = (String) request.getAttribute("username");
        return Result.success(forumService.createPost(userId, username, title, content, images, category, points));
    }

    @ApiOperation("帖子列表")
    @GetMapping("/list")
    public Result<List<ForumPost>> listPosts(@RequestParam(required = false) String category,
                                              @RequestParam(required = false) String keyword,
                                              @RequestParam(defaultValue = "1") int pageNum,
                                              @RequestParam(defaultValue = "15") int pageSize) {
        return Result.success(forumService.listPosts(category, keyword, pageNum, pageSize));
    }

    @ApiOperation("帖子详情")
    @GetMapping("/detail/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        return Result.success(forumService.getPostDetail(id));
    }

    @ApiOperation("发表评论")
    @PostMapping("/comment")
    public Result<ForumComment> comment(HttpServletRequest request,
                                         @RequestParam Long postId,
                                         @RequestParam String content,
                                         @RequestParam(required = false) Long parentId) {
        Long userId = (Long) request.getAttribute("userId");
        String username = (String) request.getAttribute("username");
        return Result.success(forumService.addComment(postId, userId, username, content, parentId));
    }

    @ApiOperation("点赞/取消点赞")
    @PostMapping("/like/{postId}")
    public Result<?> toggleLike(@PathVariable Long postId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        forumService.toggleLike(postId, userId);
        return Result.success();
    }

    @ApiOperation("收藏/取消收藏")
    @PostMapping("/collect/{postId}")
    public Result<?> toggleCollect(@PathVariable Long postId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        forumService.toggleCollect(postId, userId);
        return Result.success();
    }

    @ApiOperation("检查点赞状态")
    @GetMapping("/like/check/{postId}")
    public Result<Boolean> checkLike(@PathVariable Long postId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(forumService.isLiked(postId, userId));
    }

    @ApiOperation("检查收藏状态")
    @GetMapping("/collect/check/{postId}")
    public Result<Boolean> checkCollect(@PathVariable Long postId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(forumService.isCollected(postId, userId));
    }

    @ApiOperation("我的帖子")
    @GetMapping("/my")
    public Result<List<ForumPost>> myPosts(HttpServletRequest request,
                                            @RequestParam(defaultValue = "1") int pageNum,
                                            @RequestParam(defaultValue = "10") int pageSize) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(forumService.getMyPosts(userId, pageNum, pageSize));
    }

    @ApiOperation("获取评论")
    @GetMapping("/comments/{postId}")
    public Result<List<ForumComment>> comments(@PathVariable Long postId) {
        return Result.success(forumService.getComments(postId));
    }
}
