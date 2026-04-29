-- ============================================================
-- 种子数据：活动 + 公告
-- 注意：本脚本会被 DemoAccountInitializer 自动执行
-- 使用 INSERT IGNORE 保证可重复执行
-- ============================================================

-- 活动数据（仅当无活动时插入）
INSERT IGNORE INTO activity (organization_id, title, category, location, recruit_number, service_hours, start_time, end_time, registration_start, registration_end, min_age, max_age, identity_requirement, additional_conditions, content, status, audit_status, create_time)
SELECT o.id, '河岸清洁行动 —— 守护母亲河', '环保服务', '江滨公园沿河段', 30, 3.0, DATE_ADD(NOW(), INTERVAL 5 DAY), DATE_ADD(NOW(), INTERVAL 5 DAY) + 4, NOW(), DATE_ADD(NOW(), INTERVAL 4 DAY), 12, 70, NULL, '需自带手套；建议穿运动鞋；提供饮用水', '组织志愿者沿河岸清理垃圾，分类回收。提供手套、垃圾袋和饮用水。请在集合点签到，活动结束后将记录服务时长。', 1, 1, NOW()
FROM organization o LIMIT 1;

INSERT IGNORE INTO activity (organization_id, title, category, location, recruit_number, service_hours, start_time, end_time, registration_start, registration_end, min_age, max_age, identity_requirement, additional_conditions, content, status, audit_status, create_time)
SELECT o.id, '敬老院探访 —— 温暖夕阳红', '关爱帮扶', '夕阳红敬老院', 25, 3.0, DATE_ADD(NOW(), INTERVAL 7 DAY), DATE_ADD(NOW(), INTERVAL 7 DAY) + 3, NOW(), DATE_ADD(NOW(), INTERVAL 6 DAY), 18, NULL, NULL, '需参加岗前培训（活动前1天）；请勿穿高跟鞋；有才艺者优先', '陪伴老人聊天、下棋、读报，帮助打扫庭院。有才艺的志愿者可以准备小节目。请勿穿高跟鞋。', 1, 1, NOW()
FROM organization o LIMIT 1;

INSERT IGNORE INTO activity (organization_id, title, category, location, recruit_number, service_hours, start_time, end_time, registration_start, registration_end, min_age, max_age, identity_requirement, additional_conditions, content, status, audit_status, create_time)
SELECT o.id, '图书馆志愿服务 —— 书香使者', '文化教育', '市图书馆', 20, 3.0, DATE_ADD(NOW(), INTERVAL 10 DAY), DATE_ADD(NOW(), INTERVAL 10 DAY) + 3, NOW(), DATE_ADD(NOW(), INTERVAL 9 DAY), 16, NULL, '学生优先', '需自带水杯；活动后赠送纪念书签', '协助图书整理上架、借阅引导、维护阅读秩序。志愿者可免费办理借阅卡。活动结束后可自由阅读。', 1, 1, NOW()
FROM organization o LIMIT 1;

INSERT IGNORE INTO activity (organization_id, title, category, location, recruit_number, service_hours, start_time, end_time, registration_start, registration_end, min_age, max_age, identity_requirement, additional_conditions, content, status, audit_status, create_time)
SELECT o.id, '急救技能培训 —— CPR与海姆立克', '应急救援', '市红十字会培训中心', 40, 4.0, DATE_ADD(NOW(), INTERVAL 12 DAY), DATE_ADD(NOW(), INTERVAL 12 DAY) + 4, NOW(), DATE_ADD(NOW(), INTERVAL 11 DAY), 18, 60, NULL, '需全程参与；考核通过颁发证书', '系统学习心肺复苏（CPR）、海姆立克急救法和AED使用。通过考核后可获得红十字会颁发的急救员证书。', 1, 1, NOW()
FROM organization o LIMIT 1;

INSERT IGNORE INTO activity (organization_id, title, category, location, recruit_number, service_hours, start_time, end_time, registration_start, registration_end, min_age, max_age, identity_requirement, additional_conditions, content, status, audit_status, create_time)
SELECT o.id, '社区运动会裁判与组织', '赛事保障', '全民健身中心', 20, 4.0, DATE_ADD(NOW(), INTERVAL 14 DAY), DATE_ADD(NOW(), INTERVAL 14 DAY) + 4, NOW(), DATE_ADD(NOW(), INTERVAL 13 DAY), 18, 50, NULL, '需参加赛前培训（活动前2天）；提供哨子和志愿者帽子', '担任社区运动会各项目裁判员和场地组织员。项目包括拔河、跳绳、羽毛球等。提供哨子和志愿者帽子。', 1, 1, NOW()
FROM organization o LIMIT 1;

INSERT IGNORE INTO activity (organization_id, title, category, location, recruit_number, service_hours, start_time, end_time, registration_start, registration_end, min_age, max_age, identity_requirement, additional_conditions, content, status, audit_status, create_time)
SELECT o.id, '无偿献血日志愿服务', '医疗健康', '市中心血站', 15, 3.0, DATE_ADD(NOW(), INTERVAL 16 DAY), DATE_ADD(NOW(), INTERVAL 16 DAY) + 4, NOW(), DATE_ADD(NOW(), INTERVAL 15 DAY), 18, 55, NULL, '鼓励符合条件的志愿者同时参与献血', '协助血站工作人员进行献血者引导、登记、后勤保障和献血后关怀。鼓励符合条件的志愿者同时参与献血。', 1, 1, NOW()
FROM organization o LIMIT 1;

INSERT IGNORE INTO activity (organization_id, title, category, location, recruit_number, service_hours, start_time, end_time, registration_start, registration_end, min_age, max_age, identity_requirement, additional_conditions, content, status, audit_status, create_time)
SELECT o.id, '智能手机教学 —— 助老跨越数字鸿沟', '社区服务', '各社区活动中心', 30, 2.5, DATE_ADD(NOW(), INTERVAL 18 DAY), DATE_ADD(NOW(), INTERVAL 18 DAY) + 3, NOW(), DATE_ADD(NOW(), INTERVAL 17 DAY), 16, NULL, NULL, '需有耐心；自带智能手机（教学用）；提供简易教材', '手把手教老年人使用智能手机：微信视频、预约挂号、手机支付、地图导航等。需要耐心细致，编有简易教材。', 1, 1, NOW()
FROM organization o LIMIT 1;

INSERT IGNORE INTO activity (organization_id, title, category, location, recruit_number, service_hours, start_time, end_time, registration_start, registration_end, min_age, max_age, identity_requirement, additional_conditions, content, status, audit_status, create_time)
SELECT o.id, '垃圾分类进社区宣传活动', '环保服务', '阳光花园社区广场', 20, 2.5, DATE_ADD(NOW(), INTERVAL 20 DAY), DATE_ADD(NOW(), INTERVAL 20 DAY) + 3, NOW(), DATE_ADD(NOW(), INTERVAL 19 DAY), 12, NULL, NULL, '提供志愿者培训', '通过趣味游戏和展板向社区居民普及垃圾分类知识。志愿者将担任讲解员和游戏引导员。提供志愿者培训。', 1, 1, NOW()
FROM organization o LIMIT 1;

INSERT IGNORE INTO activity (organization_id, title, category, location, recruit_number, service_hours, start_time, end_time, registration_start, registration_end, min_age, max_age, identity_requirement, additional_conditions, content, status, audit_status, create_time)
SELECT o.id, '关爱留守儿童 · 周末课堂', '关爱帮扶', '石桥镇留守儿童之家', 15, 4.0, DATE_ADD(NOW(), INTERVAL 22 DAY), DATE_ADD(NOW(), INTERVAL 22 DAY) + 4, NOW(), DATE_ADD(NOW(), INTERVAL 21 DAY), 20, NULL, '有教育经验者优先', '需参加课前培训；有耐心和爱心', '为留守儿童提供课业辅导和兴趣培养（绘画、音乐、手工）。需要耐心和爱心，有教育经验者优先。', 1, 1, NOW()
FROM organization o LIMIT 1;

INSERT IGNORE INTO activity (organization_id, title, category, location, recruit_number, service_hours, start_time, end_time, registration_start, registration_end, min_age, max_age, identity_requirement, additional_conditions, content, status, audit_status, create_time)
SELECT o.id, '端午龙舟赛志愿服务', '大型活动', '东湖公园水域', 60, 5.0, DATE_ADD(NOW(), INTERVAL 25 DAY), DATE_ADD(NOW(), INTERVAL 25 DAY) + 6, NOW(), DATE_ADD(NOW(), INTERVAL 24 DAY), 18, 45, '会游泳者优先', '活动后供应粽子；提供统一服装；需参加赛前协调会', '为龙舟赛提供选手签到、船只调度、计时辅助、观众引导和救援配合。活动后有粽子分享！', 1, 1, NOW()
FROM organization o LIMIT 1;

INSERT IGNORE INTO activity (organization_id, title, category, location, recruit_number, service_hours, start_time, end_time, registration_start, registration_end, min_age, max_age, identity_requirement, additional_conditions, content, status, audit_status, create_time)
SELECT o.id, '城市绿肺 · 植树造林日', '环保服务', '北郊生态林规划区', 50, 4.0, DATE_ADD(NOW(), INTERVAL 28 DAY), DATE_ADD(NOW(), INTERVAL 28 DAY) + 5, NOW(), DATE_ADD(NOW(), INTERVAL 27 DAY), 12, 65, NULL, '自带锄头/铁锹（如有）；提供树苗和工具；户外活动注意防晒', '与市林业局合作，在城市周边规划区种植树苗。每个志愿者将种植3-5棵树苗，活动包含植树教学、树苗认养环节。', 1, 1, NOW()
FROM organization o LIMIT 1;

INSERT IGNORE INTO activity (organization_id, title, category, location, recruit_number, service_hours, start_time, end_time, registration_start, registration_end, min_age, max_age, identity_requirement, additional_conditions, content, status, audit_status, create_time)
SELECT o.id, '非遗文化传承 —— 剪纸体验课', '文化教育', '市民文化活动中心', 15, 2.5, DATE_ADD(NOW(), INTERVAL 30 DAY), DATE_ADD(NOW(), INTERVAL 30 DAY) + 3, NOW(), DATE_ADD(NOW(), INTERVAL 29 DAY), 10, NULL, NULL, '需自带剪刀；儿童需家长陪同', '跟随非遗剪纸传承人学习剪纸技艺，协助教学和材料分发。作品将用于社区文化长廊展览。', 1, 1, NOW()
FROM organization o LIMIT 1;

-- 公告数据（仅当无公告时插入）
INSERT IGNORE INTO notice (title, content, publisher_id, status, publish_time)
SELECT '欢迎加入志愿服务系统！', '欢迎注册成为志愿者！在这里您可以浏览各类活动并报名参与，服务社会的同时收获成长。请先完善您的个人资料。', u.id, 1, NOW()
FROM sys_user u WHERE u.username = 'admin01' LIMIT 1;

INSERT IGNORE INTO notice (title, content, publisher_id, status, publish_time)
SELECT '志愿者服务时长新规', '自2026年5月起，志愿者服务时长将按月汇总并上传至市信用平台，可作为个人信用积分参考。请确保每次活动按时签到签退。', u.id, 1, NOW()
FROM sys_user u WHERE u.username = 'admin01' LIMIT 1;

INSERT IGNORE INTO notice (title, content, publisher_id, status, publish_time)
SELECT '夏季志愿活动着装提醒', '进入夏季，户外活动增多，请各位志愿者注意防暑降温。参加活动时请穿着轻便透气的服装和运动鞋，自备水杯。', u.id, 1, NOW()
FROM sys_user u WHERE u.username = 'admin01' LIMIT 1;

INSERT IGNORE INTO notice (title, content, publisher_id, status, publish_time)
SELECT '优秀志愿者表彰大会预告', '拟定于2026年7月初召开上半年优秀志愿者表彰大会，服务时长超过50小时且无不良记录的志愿者将被提名。', u.id, 1, NOW()
FROM sys_user u WHERE u.username = 'admin01' LIMIT 1;

-- 轮播图数据
INSERT IGNORE INTO banner (title, subtitle, image_url, link_url, sort_order, status) VALUES
('汇聚微光，照亮他人', '加入志愿者行列，用行动传递温暖与力量', NULL, '/activities', 1, 1),
('2026年度优秀志愿者评选', '服务时长超过50小时即可获得提名，表彰您的无私付出', NULL, '/notices', 2, 1),
('夏季大型志愿服务活动', '环保行动、社区服务、文化教育等多类活动等您参与', NULL, '/activities', 3, 1);
