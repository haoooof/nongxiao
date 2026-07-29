package com.nongxiao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nongxiao.common.BusinessException;
import com.nongxiao.entity.*;
import com.nongxiao.mapper.*;
import com.nongxiao.service.ForumService;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ForumServiceImpl extends ServiceImpl<ForumPostMapper, ForumPost> implements ForumService {

    private final ForumPostMapper postMapper;
    private final ForumCommentMapper commentMapper;
    private final UserMapper userMapper;
    private final JdbcTemplate jdbc;

    @Override
    @Transactional
    public ForumPost createPost(Long userId, String username, String title, String content, String images, String category, Integer points) {
        ForumPost post = new ForumPost();
        post.setUserId(userId);
        post.setUsername(username);
        post.setTitle(title);
        post.setContent(content);
        post.setImages(images);
        post.setCategory(category != null ? category : "qa");
        post.setPoints(points != null ? points : 0);
        post.setLikeCount(0);
        post.setCollectCount(0);
        post.setCommentCount(0);
        post.setViewCount(0);
        post.setIsResolved(0);
        post.setStatus(1);
        save(post);

        // 发帖奖励2积分
        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setPoints((user.getPoints() != null ? user.getPoints() : 0) + 2);
            userMapper.updateById(user);
        }
        return post;
    }

    @Override
    public List<ForumPost> listPosts(String category, String keyword, int pageNum, int pageSize) {
        LambdaQueryWrapper<ForumPost> wrapper = new LambdaQueryWrapper<>();
        if (category != null && !category.isEmpty()) {
            wrapper.eq(ForumPost::getCategory, category);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(ForumPost::getTitle, keyword).or().like(ForumPost::getContent, keyword));
        }
        wrapper.orderByDesc(ForumPost::getCreateTime);
        Page<ForumPost> page = page(new Page<>(pageNum, pageSize), wrapper);
        return page.getRecords();
    }

    @Override
    public Map<String, Object> getPostDetail(Long postId) {
        ForumPost post = getById(postId);
        if (post == null) throw new BusinessException("帖子不存在");

        // 增加浏览量
        post.setViewCount((post.getViewCount() != null ? post.getViewCount() : 0) + 1);
        updateById(post);

        List<ForumComment> comments = commentMapper.selectList(
            new LambdaQueryWrapper<ForumComment>()
                .eq(ForumComment::getPostId, postId)
                .orderByAsc(ForumComment::getCreateTime));

        Map<String, Object> result = new HashMap<>();
        result.put("post", post);
        result.put("comments", comments);
        return result;
    }

    @Override
    @Transactional
    public ForumComment addComment(Long postId, Long userId, String username, String content, Long parentId) {
        ForumComment comment = new ForumComment();
        comment.setPostId(postId);
        comment.setUserId(userId);
        comment.setUsername(username);
        comment.setContent(content);
        comment.setParentId(parentId != null ? parentId : 0L);
        comment.setLikeCount(0);
        commentMapper.insert(comment);

        // 更新帖子评论数
        ForumPost post = getById(postId);
        if (post != null) {
            post.setCommentCount((post.getCommentCount() != null ? post.getCommentCount() : 0) + 1);
            updateById(post);
        }

        // 评论奖励1积分
        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setPoints((user.getPoints() != null ? user.getPoints() : 0) + 1);
            userMapper.updateById(user);
        }
        return comment;
    }

    @Override
    public List<ForumComment> getComments(Long postId) {
        return commentMapper.selectList(
            new LambdaQueryWrapper<ForumComment>()
                .eq(ForumComment::getPostId, postId)
                .orderByAsc(ForumComment::getCreateTime));
    }

    @Override
    @Transactional
    public void toggleLike(Long postId, Long userId) {
        // 检查是否已点赞
        String sql = "SELECT COUNT(*) FROM nx_post_like WHERE user_id = ? AND post_id = ?";
        Integer count = jdbc.queryForObject(sql, Integer.class, userId, postId);

        if (count != null && count > 0) {
            // 取消点赞
            jdbc.update("DELETE FROM nx_post_like WHERE user_id = ? AND post_id = ?", userId, postId);
            ForumPost post = getById(postId);
            if (post != null && post.getLikeCount() > 0) {
                post.setLikeCount(post.getLikeCount() - 1);
                updateById(post);
            }
        } else {
            // 点赞
            jdbc.update("INSERT IGNORE INTO nx_post_like (user_id, post_id) VALUES (?, ?)", userId, postId);
            ForumPost post = getById(postId);
            if (post != null) {
                post.setLikeCount((post.getLikeCount() != null ? post.getLikeCount() : 0) + 1);
                updateById(post);
            }
            // 被点赞者得1积分
            ForumPost p = getById(postId);
            if (p != null && !p.getUserId().equals(userId)) {
                User author = userMapper.selectById(p.getUserId());
                if (author != null) {
                    author.setPoints((author.getPoints() != null ? author.getPoints() : 0) + 1);
                    userMapper.updateById(author);
                }
            }
        }
    }

    @Override
    @Transactional
    public void toggleCollect(Long postId, Long userId) {
        String sql = "SELECT COUNT(*) FROM nx_post_collect WHERE user_id = ? AND post_id = ?";
        Integer count = jdbc.queryForObject(sql, Integer.class, userId, postId);

        if (count != null && count > 0) {
            jdbc.update("DELETE FROM nx_post_collect WHERE user_id = ? AND post_id = ?", userId, postId);
            ForumPost post = getById(postId);
            if (post != null && post.getCollectCount() > 0) {
                post.setCollectCount(post.getCollectCount() - 1);
                updateById(post);
            }
        } else {
            jdbc.update("INSERT IGNORE INTO nx_post_collect (user_id, post_id) VALUES (?, ?)", userId, postId);
            ForumPost post = getById(postId);
            if (post != null) {
                post.setCollectCount((post.getCollectCount() != null ? post.getCollectCount() : 0) + 1);
                updateById(post);
            }
        }
    }

    @Override
    public boolean isLiked(Long postId, Long userId) {
        Integer count = jdbc.queryForObject(
            "SELECT COUNT(*) FROM nx_post_like WHERE user_id = ? AND post_id = ?",
            Integer.class, userId, postId);
        return count != null && count > 0;
    }

    @Override
    public boolean isCollected(Long postId, Long userId) {
        Integer count = jdbc.queryForObject(
            "SELECT COUNT(*) FROM nx_post_collect WHERE user_id = ? AND post_id = ?",
            Integer.class, userId, postId);
        return count != null && count > 0;
    }

    @Override
    public List<ForumPost> getMyPosts(Long userId, int pageNum, int pageSize) {
        Page<ForumPost> page = page(new Page<>(pageNum, pageSize),
            new LambdaQueryWrapper<ForumPost>()
                .eq(ForumPost::getUserId, userId)
                .orderByDesc(ForumPost::getCreateTime));
        return page.getRecords();
    }
}
