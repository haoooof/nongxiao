package com.nongxiao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.nongxiao.entity.*;
import com.nongxiao.mapper.*;
import com.nongxiao.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final DiagnosisRecordMapper diagnosisMapper;
    private final ForumPostMapper forumPostMapper;
    private final UserMapper userMapper;
    private final PestDiseaseMapper diseaseMapper;
    private final KnowledgeArticleMapper articleMapper;

    @Override
    public Map<String, Object> getOverview() {
        Map<String, Object> overview = new HashMap<>();
        overview.put("totalDiagnosis", diagnosisMapper.selectCount(null));
        overview.put("totalUsers", userMapper.selectCount(null));
        overview.put("totalDiseases", diseaseMapper.selectCount(null));
        overview.put("totalPosts", forumPostMapper.selectCount(null));
        overview.put("totalArticles", articleMapper.selectCount(
                new LambdaQueryWrapper<KnowledgeArticle>().eq(KnowledgeArticle::getPublishStatus, 1)));
        return overview;
    }

    @Override
    public Map<String, Object> getDashboard() {
        Map<String, Object> dashboard = new HashMap<>();

        // 今日诊断数
        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        Long todayDiag = diagnosisMapper.selectCount(
                new LambdaQueryWrapper<DiagnosisRecord>().ge(DiagnosisRecord::getCreateTime, todayStart));

        // 本周诊断数
        LocalDateTime weekStart = LocalDateTime.now().minusDays(7);
        Long weekDiag = diagnosisMapper.selectCount(
                new LambdaQueryWrapper<DiagnosisRecord>().ge(DiagnosisRecord::getCreateTime, weekStart));

        // 今日帖子数
        Long todayPosts = forumPostMapper.selectCount(
                new LambdaQueryWrapper<ForumPost>().ge(ForumPost::getCreateTime, todayStart));

        // 专家数量
        Long expertCount = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getRole, "expert"));

        dashboard.put("todayDiagnosis", todayDiag);
        dashboard.put("weekDiagnosis", weekDiag);
        dashboard.put("todayPosts", todayPosts);
        dashboard.put("expertCount", expertCount);
        dashboard.put("accuracyRate", 92.5); // AI识别准确率

        // Top 5 热门病虫害
        List<PestDisease> hotDiseases = diseaseMapper.selectList(
                new LambdaQueryWrapper<PestDisease>()
                        .orderByDesc(PestDisease::getSearchCount)
                        .last("LIMIT 5"));
        List<Map<String, Object>> hotList = new ArrayList<>();
        for (PestDisease d : hotDiseases) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", d.getName());
            item.put("count", d.getSearchCount());
            hotList.add(item);
        }
        dashboard.put("hotDiseases", hotList);

        return dashboard;
    }

    @Override
    public Map<String, Object> getDiseaseTrend(String startDate, String endDate) {
        // TODO: 实现按日期统计病虫害趋势
        Map<String, Object> trend = new HashMap<>();
        trend.put("dates", new ArrayList<>());
        trend.put("counts", new ArrayList<>());
        return trend;
    }

    @Override
    public Map<String, Object> getRegionDistribution() {
        // TODO: 实现地域分布统计
        Map<String, Object> distribution = new HashMap<>();
        distribution.put("regions", new ArrayList<>());
        return distribution;
    }
}
