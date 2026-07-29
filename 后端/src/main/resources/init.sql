-- ============================================
-- 农晓 - 智慧农业病虫害诊断与知识服务平台
-- 数据库初始化脚本
-- ============================================

CREATE DATABASE IF NOT EXISTS nongxiao DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE nongxiao;

-- 用户表
CREATE TABLE IF NOT EXISTS nx_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码(MD5)',
    phone VARCHAR(20) COMMENT '手机号',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(500) COMMENT '头像URL',
    role VARCHAR(20) NOT NULL DEFAULT 'farmer' COMMENT '角色: farmer/expert/admin',
    expertise VARCHAR(200) COMMENT '专家专长',
    introduction TEXT COMMENT '专家简介',
    expert_status INT DEFAULT 0 COMMENT '专家认证: 0待审核 1通过 2拒绝',
    province VARCHAR(50) COMMENT '省份',
    city VARCHAR(50) COMMENT '城市',
    crops VARCHAR(500) COMMENT '种植作物',
    points INT DEFAULT 0 COMMENT '积分',
    status INT DEFAULT 1 COMMENT '状态: 0禁用 1正常',
    deleted INT DEFAULT 0 COMMENT '逻辑删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 农作物表
CREATE TABLE IF NOT EXISTS nx_crop (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '作物名称',
    category VARCHAR(50) COMMENT '分类: grain/vegetable/fruit/economic',
    icon VARCHAR(500) COMMENT '图标',
    planting_season VARCHAR(200) COMMENT '种植季节',
    growth_cycle INT COMMENT '生长周期(天)',
    description TEXT COMMENT '简介',
    sort_order INT DEFAULT 0 COMMENT '排序',
    deleted INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='农作物表';

-- 病虫害表
CREATE TABLE IF NOT EXISTS nx_pest_disease (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL COMMENT '病虫害名称',
    crop_id BIGINT COMMENT '所属作物ID',
    crop_name VARCHAR(100) COMMENT '所属作物名称',
    type VARCHAR(20) COMMENT '类型: pest/disease',
    alias VARCHAR(200) COMMENT '别名',
    symptoms TEXT COMMENT '症状描述',
    occurrence_rule TEXT COMMENT '发生规律',
    harm_part VARCHAR(100) COMMENT '危害部位',
    images TEXT COMMENT '图片URL列表(JSON数组)',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    search_count INT DEFAULT 0 COMMENT '搜索次数',
    deleted INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_crop_id (crop_id),
    KEY idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='病虫害表';

-- 防治方法表
CREATE TABLE IF NOT EXISTS nx_control_method (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pest_disease_id BIGINT NOT NULL COMMENT '病虫害ID',
    method_type INT COMMENT '类型: 1化学 2生物 3农业 4物理',
    title VARCHAR(200) NOT NULL COMMENT '方法标题',
    content TEXT COMMENT '详细内容',
    pesticide_name VARCHAR(200) COMMENT '推荐农药',
    dosage VARCHAR(200) COMMENT '用量',
    safety_interval INT COMMENT '安全间隔期(天)',
    precautions TEXT COMMENT '注意事项',
    sort_order INT DEFAULT 0,
    deleted INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    KEY idx_disease_id (pest_disease_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='防治方法表';

-- 诊断记录表
CREATE TABLE IF NOT EXISTS nx_diagnosis_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT COMMENT '用户ID',
    image_url VARCHAR(500) COMMENT '图片URL',
    crop_type VARCHAR(100) COMMENT '作物类型',
    disease_name VARCHAR(200) COMMENT '识别病虫害名称',
    disease_id BIGINT COMMENT '病虫害ID',
    confidence DOUBLE COMMENT '置信度',
    severity INT COMMENT '严重程度: 1轻度 2中度 3重度',
    suggestion TEXT COMMENT 'AI防治建议',
    cost_time BIGINT COMMENT '识别耗时(ms)',
    feedback INT DEFAULT 0 COMMENT '用户反馈: 1准确 2不准确 0未反馈',
    deleted INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    KEY idx_user_id (user_id),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='诊断记录表';

-- 专家问诊表
CREATE TABLE IF NOT EXISTS nx_consultation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    farmer_id BIGINT COMMENT '农户ID',
    farmer_name VARCHAR(50) COMMENT '农户名称',
    expert_id BIGINT COMMENT '专家ID',
    expert_name VARCHAR(50) COMMENT '专家名称',
    title VARCHAR(200) COMMENT '咨询标题',
    description TEXT COMMENT '咨询描述',
    images TEXT COMMENT '相关图片(JSON数组)',
    status INT DEFAULT 0 COMMENT '状态: 0待接诊 1问诊中 2已完成 3已取消',
    conclusion TEXT COMMENT '诊断结论',
    prescription TEXT COMMENT '防治处方',
    rating INT COMMENT '评分 1-5',
    review VARCHAR(500) COMMENT '评价内容',
    fee INT DEFAULT 0 COMMENT '问诊费用',
    deleted INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_farmer_id (farmer_id),
    KEY idx_expert_id (expert_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='专家问诊表';

-- 知识文章表
CREATE TABLE IF NOT EXISTS nx_knowledge_article (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL COMMENT '标题',
    content LONGTEXT COMMENT '内容(富文本)',
    summary VARCHAR(500) COMMENT '摘要',
    cover_image VARCHAR(500) COMMENT '封面图',
    category VARCHAR(50) COMMENT '分类',
    crop_id BIGINT COMMENT '关联作物ID',
    crop_name VARCHAR(100) COMMENT '关联作物名称',
    pest_disease_id BIGINT COMMENT '关联病虫害ID',
    source VARCHAR(200) COMMENT '来源',
    author VARCHAR(100) COMMENT '作者',
    view_count INT DEFAULT 0,
    like_count INT DEFAULT 0,
    collect_count INT DEFAULT 0,
    publish_status INT DEFAULT 1 COMMENT '0草稿 1已发布',
    deleted INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_category (category),
    KEY idx_crop_id (crop_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识文章表';

-- ============================================
-- 初始化种子数据
-- ============================================

-- 管理员账号
INSERT INTO nx_user (username, password, nickname, role, status) VALUES
('admin', MD5('admin123'), '系统管理员', 'admin', 1);

-- 主要农作物
INSERT INTO nx_crop (name, category, planting_season, growth_cycle, description, sort_order) VALUES
('水稻', 'grain', '春季/夏季', 120, '主要粮食作物，喜温喜湿', 1),
('小麦', 'grain', '秋季播种，次年夏季收获', 230, '主要粮食作物，耐寒', 2),
('玉米', 'grain', '春播/夏播', 100, '高产粮食作物，适应性强', 3),
('番茄', 'vegetable', '春/秋', 90, '常见蔬菜，喜温', 4),
('黄瓜', 'vegetable', '春/夏', 60, '蔓生蔬菜，喜温喜湿', 5),
('苹果', 'fruit', '多年生', 365, '主要水果，温带果树', 6),
('柑橘', 'fruit', '多年生', 240, '亚热带水果', 7),
('棉花', 'economic', '春季', 180, '重要经济作物', 8);

-- 示例病虫害
INSERT INTO nx_pest_disease (name, crop_id, crop_name, type, symptoms, occurrence_rule, harm_part, view_count, search_count) VALUES
('稻瘟病', 1, '水稻', 'disease', '苗瘟、叶瘟、节瘟、穗颈瘟，病斑呈梭形或椭圆形，边缘褐色，中央灰白色', '高温高湿条件易发，偏施氮肥加重发生', '叶片、茎节、穗颈', 1000, 500),
('稻飞虱', 1, '水稻', 'pest', '成虫和若虫群集稻株基部吸食汁液，造成稻株枯黄甚至枯死', '迁飞性害虫，夏季多雨年份重发', '茎基部', 800, 400),
('小麦锈病', 2, '小麦', 'disease', '叶片和茎秆上出现铁锈色粉状物，有条锈、叶锈、秆锈三种', '湿度大、温度适宜时流行', '叶片、茎秆', 600, 300),
('玉米螟', 3, '玉米', 'pest', '幼虫蛀入茎秆、果穗危害，造成茎折、穗腐', '一年发生2-6代，越冬幼虫春季化蛹', '茎秆、果穗', 500, 250),
('番茄晚疫病', 4, '番茄', 'disease', '叶片出现水渍状斑点，迅速扩大变褐，茎部出现黑褐色条斑', '低温高湿易流行，保护地栽培重发', '叶片、茎、果实', 700, 350),
('黄瓜霜霉病', 5, '黄瓜', 'disease', '叶片出现多角形黄褐色病斑，叶背有灰黑色霉层', '多雨、多雾、多露时严重发生', '叶片', 650, 320),
('苹果腐烂病', 6, '苹果', 'disease', '枝干皮层腐烂坏死，病部呈红褐色，有酒糟味', '树势衰弱、伤口多发时重', '枝干', 550, 280),
('蚜虫', 8, '棉花', 'pest', '群集嫩叶、嫩茎和花蕾吸食汁液，造成卷叶和生长不良', '干旱年份重发，天敌少时易暴发', '嫩叶、嫩茎', 450, 200);

-- 示例防治方法
INSERT INTO nx_control_method (pest_disease_id, method_type, title, content, pesticide_name, dosage, safety_interval, sort_order) VALUES
(1, 1, '化学防治-稻瘟病', '在发病初期喷施三环唑或稻瘟灵', '75%三环唑可湿性粉剂', '每亩25-30克兑水50公斤喷雾', 21, 1),
(1, 2, '生物防治-稻瘟病', '使用枯草芽孢杆菌制剂进行生物防治', '枯草芽孢杆菌', '稀释500倍喷施', 7, 2),
(1, 3, '农业防治-稻瘟病', '选用抗病品种，合理施肥，避免偏施氮肥，增施磷钾肥', NULL, NULL, NULL, 3);

INSERT INTO nx_control_method (pest_disease_id, method_type, title, content, pesticide_name, dosage, safety_interval, sort_order) VALUES
(2, 1, '化学防治-稻飞虱', '在若虫高峰期喷施吡虫啉或噻虫嗪', '25%吡虫啉可湿性粉剂', '每亩10-15克兑水50公斤喷雾', 14, 1),
(2, 4, '物理防治-稻飞虱', '安装频振式杀虫灯诱杀成虫，每亩安装1盏', NULL, NULL, NULL, 2);

-- 示例知识文章
INSERT INTO nx_knowledge_article (title, content, summary, category, crop_id, crop_name, author, view_count, like_count, publish_status) VALUES
('水稻病虫害综合防治技术', '<p>水稻是我国最重要的粮食作物之一，病虫害防治是保证水稻高产稳产的关键措施。</p><p>一、农业防治：选用抗病品种，合理密植，科学施肥灌水。</p><p>二、生物防治：保护和利用天敌，推广生物农药。</p><p>三、化学防治：抓住关键时期，选用高效低毒农药。</p>', '全面介绍水稻病虫害的综合防治策略', 'pest_control', 1, '水稻', '农晓团队', 1200, 85, 1),
('夏季蔬菜病虫害识别指南', '<p>夏季高温多雨，是蔬菜病虫害的高发期。本文将介绍常见夏季蔬菜病虫害的识别方法与防治措施。</p>', '夏季常见蔬菜病虫害的快速识别与防治', 'pest_control', 4, '番茄', '农晓专家', 900, 62, 1),
('科学施肥提高作物抗病力', '<p>合理施肥不仅能提高作物产量，还能增强作物对病虫害的抵抗能力。</p><p>关键原则：有机肥与化肥配合，氮磷钾配比合理，微量元素适量补充。</p>', '科学施肥方法与作物抗病性的关系', 'fertilization', NULL, NULL, '农科院', 750, 48, 1);
