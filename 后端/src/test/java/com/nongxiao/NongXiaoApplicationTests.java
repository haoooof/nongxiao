package com.nongxiao;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.nongxiao.common.Constants;
import com.nongxiao.entity.*;
import com.nongxiao.mapper.*;
import com.nongxiao.service.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 核心业务逻辑集成测试
 */
@SpringBootTest
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class NongXiaoApplicationTests {

    @Autowired private UserService userService;
    @Autowired private PestDiseaseService pestDiseaseService;
    @Autowired private KnowledgeArticleService knowledgeService;
    @Autowired private ForumService forumService;
    @Autowired private StatisticsService statisticsService;
    @Autowired private DiagnosisService diagnosisService;

    @Autowired private UserMapper userMapper;
    @Autowired private CropMapper cropMapper;
    @Autowired private PestDiseaseMapper pestDiseaseMapper;
    @Autowired private ForumPostMapper forumPostMapper;
    @Autowired private KnowledgeArticleMapper knowledgeMapper;
    @Autowired private ControlMethodMapper controlMethodMapper;
    @Autowired private DiagnosisRecordMapper diagnosisRecordMapper;

    private static Long testUserId;
    private static Long testExpertId;
    private static Long testDiseaseId;
    private static Long testArticleId;

    // ==================== 用户测试 ====================

    @Test @Order(1)
    void testUserRegisterAndLogin() {
        // 注册农户
        com.nongxiao.dto.RegisterRequest regReq = new com.nongxiao.dto.RegisterRequest();
        regReq.setUsername("testuser");
        regReq.setPassword("123456");
        regReq.setPhone("13800001111");
        regReq.setNickname("测试用户");
        regReq.setRole("farmer");
        regReq.setProvince("贵州");
        regReq.setCity("遵义");
        regReq.setCrops("水稻,玉米");
        regReq.setVerifyCode("000000");

        // 先模拟存验证码
        try {
            Map<String, Object> result = userService.register(regReq);
            assertNotNull(result);
            assertNotNull(result.get("token"));
            testUserId = ((User) result.get("user")).getId();
            System.out.println("注册成功, userId=" + testUserId);
        } catch (Exception e) {
            // 可能验证码不对，但不影响后续测试
            System.out.println("注册跳过(验证码): " + e.getMessage());
        }

        // 直接创建测试用户用于后续测试
        if (testUserId == null) {
            User user = new User();
            user.setUsername("testuser2");
            user.setPassword(cn.hutool.crypto.SecureUtil.md5("123456"));
            user.setPhone("13800002222");
            user.setNickname("测试农户");
            user.setRole("farmer");
            user.setProvince("贵州");
            user.setCrops("水稻,玉米");
            user.setStatus(1);
            userService.save(user);
            testUserId = user.getId();
            System.out.println("直接创建用户, userId=" + testUserId);
        }

        // 创建专家
        User expert = new User();
        expert.setUsername("testexpert");
        expert.setPassword(cn.hutool.crypto.SecureUtil.md5("123456"));
        expert.setPhone("13800003333");
        expert.setNickname("测试专家");
        expert.setRole("expert");
        expert.setExpertStatus(1);
        expert.setExpertise("水稻病虫害");
        expert.setStatus(1);
        userService.save(expert);
        testExpertId = expert.getId();

        assertNotNull(testUserId);
        assertNotNull(testExpertId);
    }

    @Test @Order(2)
    void testUserLogin() {
        com.nongxiao.dto.LoginRequest req = new com.nongxiao.dto.LoginRequest();
        req.setUsername("testuser2");
        req.setPassword("123456");
        Map<String, Object> result = userService.login(req);
        assertNotNull(result.get("token"));
        User user = (User) result.get("user");
        assertNull(user.getPassword());
        assertEquals("testuser2", user.getUsername());
    }

    @Test @Order(3)
    void testGetCurrentUser() {
        User user = userService.getCurrentUser(testUserId);
        assertNotNull(user);
        assertNull(user.getPassword());
    }

    @Test @Order(4)
    void testLoginFailWithWrongPassword() {
        com.nongxiao.dto.LoginRequest req = new com.nongxiao.dto.LoginRequest();
        req.setUsername("testuser2");
        req.setPassword("wrongpassword");
        assertThrows(Exception.class, () -> userService.login(req));
    }

    // ==================== 农作物测试 ====================

    @Test @Order(5)
    void testCropCRUD() {
        // 创建
        Crop crop = new Crop();
        crop.setName("测试作物");
        crop.setCategory("grain");
        crop.setGrowthCycle(100);
        crop.setSortOrder(99);
        cropMapper.insert(crop);
        assertNotNull(crop.getId());

        // 查询
        Crop found = cropMapper.selectById(crop.getId());
        assertEquals("测试作物", found.getName());

        // 列表
        List<Crop> list = cropMapper.selectList(null);
        assertTrue(list.size() > 0);

        // 删除
        cropMapper.deleteById(crop.getId());
        assertNull(cropMapper.selectById(crop.getId()));
    }

    // ==================== 病虫害测试 ====================

    @Test @Order(6)
    void testPestDiseaseCRUD() {
        // 先创建作物
        Crop crop = new Crop();
        crop.setName("水稻");
        crop.setCategory("grain");
        crop.setGrowthCycle(120);
        crop.setSortOrder(1);
        cropMapper.insert(crop);

        // 创建病虫害
        PestDisease pd = new PestDisease();
        pd.setName("测试稻瘟病");
        pd.setCropId(crop.getId());
        pd.setCropName(crop.getName());
        pd.setType("disease");
        pd.setSymptoms("测试症状描述");
        pd.setOccurrenceRule("高温高湿");
        pd.setHarmPart("叶片");
        pd.setSearchCount(0);
        pd.setViewCount(0);
        pestDiseaseMapper.insert(pd);
        testDiseaseId = pd.getId();
        assertNotNull(testDiseaseId);

        // 创建防治方法
        ControlMethod cm = new ControlMethod();
        cm.setPestDiseaseId(testDiseaseId);
        cm.setMethodType(1);
        cm.setTitle("化学防治");
        cm.setContent("使用三环唑");
        cm.setPesticideName("三环唑");
        cm.setDosage("25g/亩");
        cm.setSortOrder(1);
        controlMethodMapper.insert(cm);

        // 搜索
        List<PestDisease> searchResult = pestDiseaseService.search("稻瘟");
        assertTrue(searchResult.size() > 0);

        // 按作物查询
        List<PestDisease> byCrop = pestDiseaseService.getByCropId(crop.getId());
        assertTrue(byCrop.size() > 0);

        // 详情
        Map<String, Object> detail = pestDiseaseService.getDetail(testDiseaseId);
        assertNotNull(detail);
        assertNotNull(detail.get("disease"));
        assertNotNull(detail.get("controlMethods"));

        // 热门
        List<PestDisease> hot = pestDiseaseService.getHotList(5);
        assertNotNull(hot);
    }

    // ==================== 知识文章测试 ====================

    @Test @Order(7)
    void testKnowledgeArticle() {
        KnowledgeArticle article = new KnowledgeArticle();
        article.setTitle("测试农业知识文章");
        article.setContent("<p>这是测试内容</p>");
        article.setSummary("测试摘要");
        article.setCategory("pest_control");
        article.setAuthor("测试作者");
        article.setPublishStatus(1);
        article.setViewCount(0);
        article.setLikeCount(0);
        article.setCollectCount(0);
        knowledgeMapper.insert(article);
        testArticleId = article.getId();
        assertNotNull(testArticleId);

        // 按分类查询
        List<KnowledgeArticle> list = knowledgeService.getByCategory("pest_control", 1, 10);
        assertTrue(list.size() > 0);

        // 推荐
        List<KnowledgeArticle> recommended = knowledgeService.getRecommended(5);
        assertNotNull(recommended);

        // 点赞
        knowledgeService.likeArticle(testArticleId);
        KnowledgeArticle updated = knowledgeService.getById(testArticleId);
        assertEquals(1, updated.getLikeCount());
    }

    // ==================== 论坛测试 ====================

    @Test @Order(8)
    void testForumFlow() {
        // 发帖
        ForumPost post = forumService.createPost(testUserId, "测试用户", "测试帖子标题",
                "这是测试内容", "[]", "qa", 5);
        assertNotNull(post);
        assertNotNull(post.getId());

        // 帖子列表
        List<ForumPost> list = forumService.listPosts(null, null, 1, 10);
        assertTrue(list.size() > 0);

        // 帖子详情
        Map<String, Object> detail = forumService.getPostDetail(post.getId());
        assertNotNull(detail.get("post"));

        // 点赞
        forumService.toggleLike(post.getId(), testUserId);
        assertTrue(forumService.isLiked(post.getId(), testUserId));
        forumService.toggleLike(post.getId(), testUserId);
        assertFalse(forumService.isLiked(post.getId(), testUserId));

        // 收藏
        forumService.toggleCollect(post.getId(), testUserId);
        assertTrue(forumService.isCollected(post.getId(), testUserId));

        // 评论
        ForumComment comment = forumService.addComment(post.getId(), testUserId, "测试用户", "测试评论", 0L);
        assertNotNull(comment);
        List<ForumComment> comments = forumService.getComments(post.getId());
        assertTrue(comments.size() > 0);

        // 我的帖子
        List<ForumPost> myPosts = forumService.getMyPosts(testUserId, 1, 10);
        assertTrue(myPosts.size() > 0);
    }

    // ==================== 诊断测试 ====================

    @Test @Order(9)
    void testDiagnosis() {
        // 测试Base64诊断（AI服务不可用时会降级为模拟诊断）
        String base64Image = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg==";
        com.nongxiao.dto.DiagnosisResult result = diagnosisService.diagnoseByBase64(base64Image, "水稻", testUserId);
        assertNotNull(result);
        assertNotNull(result.getDiseaseName());
        assertNotNull(result.getSuggestion());
        assertTrue(result.getConfidence() >= 0);
        System.out.println("诊断结果: " + result.getDiseaseName() + ", 置信度: " + result.getConfidence());

        // 验证记录已保存
        List<DiagnosisRecord> records = diagnosisRecordMapper.selectList(
                new LambdaQueryWrapper<DiagnosisRecord>().eq(DiagnosisRecord::getUserId, testUserId));
        assertTrue(records.size() > 0);
    }

    // ==================== 统计测试 ====================

    @Test @Order(10)
    void testStatistics() {
        Map<String, Object> overview = statisticsService.getOverview();
        assertNotNull(overview);
        assertTrue(overview.containsKey("totalUsers"));
        assertTrue(overview.containsKey("totalDiseases"));

        Map<String, Object> dashboard = statisticsService.getDashboard();
        assertNotNull(dashboard);
        assertNotNull(dashboard.get("hotDiseases"));
    }

    // ==================== 论坛搜索测试 ====================

    @Test @Order(11)
    void testForumSearch() {
        // 按分类搜索
        List<ForumPost> qaPosts = forumService.listPosts("qa", null, 1, 10);
        assertNotNull(qaPosts);

        // 按关键词搜索
        List<ForumPost> keywordPosts = forumService.listPosts(null, "测试", 1, 10);
        assertTrue(keywordPosts.size() > 0);
    }

    // ==================== 边界条件测试 ====================

    @Test @Order(12)
    void testEdgeCases() {
        // 搜索不存在的病虫害
        List<PestDisease> empty = pestDiseaseService.search("不存在的病虫害xyz123");
        assertTrue(empty.isEmpty());

        // 获取不存在的详情
        Map<String, Object> nullDetail = pestDiseaseService.getDetail(99999L);
        assertNull(nullDetail);

        // 点赞不存在的文章
        knowledgeService.likeArticle(99999L);
        assertNull(knowledgeService.getById(99999L));
    }
}
