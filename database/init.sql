-- =============================================================
-- 校园活动发现与个人计划平台（CampusCompass）数据库初始化脚本
-- 对应接口文档：docs/api/ 下的 5 份模块文档
-- 使用方式：在 MySQL 8.0+ 中执行本脚本，自动建库、建表并写入测试数据
--   mysql -u root -p < database/init.sql
-- =============================================================

-- 1. 创建数据库（utf8mb4 支持中文与 emoji）
CREATE DATABASE IF NOT EXISTS campus_compass
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE campus_compass;

-- 重跑脚本时先清掉旧表（注意外键顺序：先删子表）
DROP TABLE IF EXISTS browse_history;
DROP TABLE IF EXISTS user_activity;
DROP TABLE IF EXISTS activities;
DROP TABLE IF EXISTS users;

-- =============================================================
-- 2. 用户表 users（必做）
--    对应：auth-api.md / user-api.md
-- =============================================================
CREATE TABLE users (
  id         BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '用户主键',
  username   VARCHAR(32)  NOT NULL UNIQUE              COMMENT '登录用户名',
  password   VARCHAR(128) NOT NULL                     COMMENT '密码（加密存储，示例为 MD5）',
  nickname   VARCHAR(32)  NOT NULL                     COMMENT '昵称',
  email      VARCHAR(64)  DEFAULT NULL                 COMMENT '邮箱',
  phone      VARCHAR(20)  DEFAULT NULL                 COMMENT '手机号',
  college    VARCHAR(64)  DEFAULT NULL                 COMMENT '所在学院',
  avatar     VARCHAR(255) DEFAULT NULL                 COMMENT '头像 URL',
  created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP                COMMENT '创建时间',
  updated_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
                          ON UPDATE CURRENT_TIMESTAMP                       COMMENT '更新时间'
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户表';

-- =============================================================
-- 3. 活动表 activities
--    对应：activity-api.md
--    说明：活动状态（upcoming/ongoing/ended）不落库，
--          由后端按当前时间与 start_time/end_time 实时计算
-- =============================================================
CREATE TABLE activities (
  id          BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '活动主键',
  title       VARCHAR(128) NOT NULL                     COMMENT '活动名称',
  category    VARCHAR(32)  NOT NULL                     COMMENT '活动类别',
  college     VARCHAR(64)  DEFAULT NULL                 COMMENT '主办学院',
  image       VARCHAR(255) DEFAULT NULL                 COMMENT '封面图 URL',
  start_time  DATETIME     NOT NULL                     COMMENT '开始时间',
  end_time    DATETIME     NOT NULL                     COMMENT '结束时间',
  location    VARCHAR(128) DEFAULT NULL                 COMMENT '活动地点',
  description TEXT                                      COMMENT '活动简介',
  organizer   VARCHAR(64)  DEFAULT NULL                 COMMENT '主办方',
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX idx_category (category),
  INDEX idx_college (college),
  INDEX idx_start_time (start_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '活动表';

-- =============================================================
-- 4. 报名表 user_activity
--    对应：registration-api.md
--    UNIQUE(user_id, activity_id)：同一活动在我的活动中只显示一条
--    热门排序/报名统计：GROUP BY activity_id COUNT(*)
-- =============================================================
CREATE TABLE user_activity (
  id          BIGINT   PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
  user_id     BIGINT   NOT NULL                     COMMENT '用户 ID',
  activity_id BIGINT   NOT NULL                     COMMENT '活动 ID',
  joined_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
  UNIQUE KEY uk_user_activity (user_id, activity_id),
  CONSTRAINT fk_ua_user     FOREIGN KEY (user_id)     REFERENCES users (id)      ON DELETE CASCADE,
  CONSTRAINT fk_ua_activity FOREIGN KEY (activity_id) REFERENCES activities (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户报名表';

-- =============================================================
-- 5. 浏览记录表 browse_history（扩展功能：最近浏览）
--    对应：history-api.md
--    UNIQUE(user_id, activity_id)：同一活动只保留一条，重复浏览更新 viewed_at
-- =============================================================
CREATE TABLE browse_history (
  id          BIGINT   PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
  user_id     BIGINT   NOT NULL                     COMMENT '用户 ID',
  activity_id BIGINT   NOT NULL                     COMMENT '活动 ID',
  viewed_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
                       ON UPDATE CURRENT_TIMESTAMP    COMMENT '最近一次浏览时间',
  UNIQUE KEY uk_user_activity (user_id, activity_id),
  CONSTRAINT fk_bh_user     FOREIGN KEY (user_id)     REFERENCES users (id)      ON DELETE CASCADE,
  CONSTRAINT fk_bh_activity FOREIGN KEY (activity_id) REFERENCES activities (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '浏览记录表';

-- =============================================================
-- 6. 默认测试用户（提交要求：含默认测试用户初始资料）
--    密码统一为 123456（MD5: e10adc3949ba59abbe56e057f20f883e）
--    若后端采用其他加密方式，请同步替换此处的密文
-- =============================================================
INSERT INTO users (username, password, nickname, email, phone, college, avatar) VALUES
('zhangsan', 'e10adc3949ba59abbe56e057f20f883e', '张三', 'zhangsan@example.com', '13800000001', '计算机学院', NULL),
('lisi',     'e10adc3949ba59abbe56e057f20f883e', '李四', 'lisi@example.com',     '13800000002', '软件学院',     NULL),
('wangwu',   'e10adc3949ba59abbe56e057f20f883e', '王五', 'wangwu@example.com',   '13800000003', '外国语学院',   NULL);

-- =============================================================
-- 7. 活动基础数据
--    时间围绕当前学期设置，涵盖 已结束/进行中/即将开始 三种状态
--    image 为后端静态资源相对路径：图片文件位于
--    backend/src/main/resources/static/images/ 下，
--    Spring Boot 启动后可通过 http://localhost:8080/images/xxx.jpg 访问
-- =============================================================
INSERT INTO activities (title, category, college, image, start_time, end_time, location, description, organizer) VALUES
('校园编程马拉松', '竞赛', '计算机学院', '/images/competition.jpg', '2026-11-25 09:00:00', '2026-11-26 18:00:00', '创新楼 A101', '48 小时极限编程，三人一队，现场命题，丰厚奖品，提供餐饮与导师辅导。', '计算机学院学生会'),
('人工智能前沿讲座', '讲座', '计算机学院', '/images/lecture.jpg', '2026-11-25 14:00:00', '2026-11-25 16:00:00', '图书馆报告厅', '邀请 industry 专家分享大模型与智能体的最新进展，现场答疑并发放实践资料。', '人工智能协会'),
('秋季运动会', '体育', '体育部', '/images/sports.jpg', '2026-11-25 08:00:00', '2026-11-27 17:00:00', '东区田径场', '全校田径赛事，设短跑、长跑、接力、跳远等项目，以学院为单位报名参赛。', '校体育部'),
('迎新文艺晚会', '文艺', '校团委', '/images/arts.jpg', '2026-11-20 19:00:00', '2026-11-20 21:30:00', '大学生活动中心', '歌舞、话剧、器乐演奏轮番上演，欢迎全体新生参与，现场抽奖惊喜不断。', '校团委文艺部'),
('校园图书义卖志愿服务', '志愿服务', '图书馆', '/images/volunteer.jpg', '2026-11-22 09:00:00', '2026-11-22 17:00:00', '图书馆前广场', '整理捐赠图书、协助义卖，所得款项全部捐入山区助学基金，计入志愿时长。', '青年志愿者协会'),
('ACM 程序设计校赛', '竞赛', '计算机学院', '/images/competition.jpg', '2026-12-05 13:00:00', '2026-12-05 18:00:00', '计算中心机房', '5 小时 10 题，单人参赛，成绩计入校队选拔，现场提供气球与排名榜。', 'ACM 集训队'),
('英语角：留学经验分享', '讲座', '外国语学院', '/images/lecture.jpg', '2026-12-02 19:00:00', '2026-12-02 20:30:00', '外语楼 203', '邀请海外交换归来的学长学姐分享申请与海外生活经验，全英文交流环境。', '外国语学院学习部'),
('校园篮球联赛', '体育', '体育部', '/images/sports.jpg', '2026-12-01 14:00:00', '2026-12-20 18:00:00', '西区体育馆', '以学院为单位组队的五人制篮球联赛，小组赛加淘汰赛制，欢迎到场助威。', '校篮球协会'),
('摄影社秋季外拍', '社团招新', '艺术学院', '/images/club.jpg', '2026-11-23 08:00:00', '2026-11-23 12:00:00', '东湖公园集合', '摄影社秋季外拍活动，主题「校园的秋天」，欢迎新成员带设备参加，现场教学。', '摄影社'),
('心理健康知识讲座', '讲座', '学生工作部', '/images/lecture.jpg', '2026-11-10 15:00:00', '2026-11-10 17:00:00', '综合楼 B201', '期末季压力管理与情绪调节专题讲座，由校心理咨询中心老师主讲。', '学生工作部'),
('机器人创新工作坊', '竞赛', '自动化学院', '/images/competition.jpg', '2026-12-12 09:00:00', '2026-12-13 17:00:00', '工程训练中心', '两天一夜机器人搭建与对抗工作坊，零基础可参加，器材由主办方提供。', '机器人协会'),
('校园歌手大赛复赛', '文艺', '校团委', '/images/arts.jpg', '2026-12-08 19:00:00', '2026-12-08 22:00:00', '音乐厅', '校园歌手大赛复赛，20 强争夺 10 个决赛席位，观众可现场投票。', '校学生会文艺部');

-- =============================================================
-- 8. 测试报名数据（供“我的活动 / 热门排序 / 报名统计”演示）
-- =============================================================
INSERT INTO user_activity (user_id, activity_id, joined_at) VALUES
(1, 1,  '2026-11-18 20:30:00'),
(1, 2,  '2026-11-18 20:35:00'),
(1, 6,  '2026-11-19 09:00:00'),
(2, 1,  '2026-11-17 10:00:00'),
(2, 3,  '2026-11-17 10:05:00'),
(3, 1,  '2026-11-16 15:00:00'),
(3, 8,  '2026-11-16 15:10:00');

-- =============================================================
-- 9. 测试浏览记录（扩展功能演示）
-- =============================================================
INSERT INTO browse_history (user_id, activity_id, viewed_at) VALUES
(1, 1, '2026-11-19 21:05:00'),
(1, 7, '2026-11-19 20:40:00'),
(2, 3, '2026-11-18 09:20:00');
