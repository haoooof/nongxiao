package com.nongxiao.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nongxiao.entity.ForumPost;
import com.nongxiao.entity.ForumComment;
import java.util.List;
import java.util.Map;

public interface ForumService extends IService<ForumPost> {

    /** 发帖 */
    ForumPost createPost(Long userId, String username, String title, String content, String images, String category, Integer points);

    /** 帖子列表(分页) */
    List<ForumPost> listPosts(String category, String keyword, int pageNum, int pageSize);

    /** 帖子详情 */
    Map<String, Object> getPostDetail(Long postId);

    /** 评论 */
    ForumComment addComment(Long postId, Long userId, String username, String content, Long parentId);

    /** 获取评论列表 */
    List<ForumComment> getComments(Long postId);

    /** 点赞 */
    void toggleLike(Long postId, Long userId);

    /** 收藏 */
    void toggleCollect(Long postId, Long userId);

    /** 是否已点赞 */
    boolean isLiked(Long postId, Long userId);

    /** 是否已收藏 */
    boolean isCollected(Long postId, Long userId);

    /** 我的帖子 */
    List<ForumPost> getMyPosts(Long userId, int pageNum, int pageSize);
}
