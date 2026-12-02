-- ---------------------------------------------------------
-- 复刻 asset 工程 (asset-v1) 的 sys_user 表到 oldstar_db
-- 来源：java-asset-server/src/main/java/com/asset/entity/SysUser.java
-- 日期：2026-12-02
-- 说明：工号/姓名/部门 对应 user_id / username / department
-- ---------------------------------------------------------

USE `oldstar_db`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `user_id`         VARCHAR(32)  NOT NULL                COMMENT '工号（登录账号，主键）',
  `ADAccount`       VARCHAR(64)  DEFAULT NULL            COMMENT '域账号',
  `username`        VARCHAR(64)  DEFAULT NULL            COMMENT '姓名',
  `password`        VARCHAR(64)  DEFAULT NULL            COMMENT '密码（MD5）',
  `pinyin`          VARCHAR(64)  DEFAULT NULL            COMMENT '姓名拼音',
  `gender`          VARCHAR(10)  DEFAULT NULL            COMMENT '性别',
  `empNo4`          VARCHAR(20)  DEFAULT NULL            COMMENT '4位工号',
  `empNo7`          VARCHAR(20)  DEFAULT NULL            COMMENT '7位工号',
  `department`      VARCHAR(100) DEFAULT NULL            COMMENT '部门',
  `dep_id`          INT          DEFAULT NULL            COMMENT '部门ID',
  `team_id`         INT          DEFAULT NULL            COMMENT '团队ID',
  `group_id`        INT          DEFAULT NULL            COMMENT '小组ID',
  `position`        VARCHAR(64)  DEFAULT NULL            COMMENT '职位',
  `base`            VARCHAR(64)  DEFAULT NULL            COMMENT '工作地',
  `cellphone1`      VARCHAR(32)  DEFAULT NULL            COMMENT '手机1',
  `cellphone2`      VARCHAR(32)  DEFAULT NULL            COMMENT '手机2',
  `ipPhone`         VARCHAR(32)  DEFAULT NULL            COMMENT 'IP电话',
  `fax`             VARCHAR(32)  DEFAULT NULL            COMMENT '传真',
  `location1`       VARCHAR(128) DEFAULT NULL            COMMENT '工位地址1',
  `phone1`          VARCHAR(32)  DEFAULT NULL            COMMENT '座机1',
  `station1`        VARCHAR(64)  DEFAULT NULL            COMMENT '座位号1',
  `location2`       VARCHAR(128) DEFAULT NULL            COMMENT '工位地址2',
  `phone2`          VARCHAR(32)  DEFAULT NULL            COMMENT '座机2',
  `station2`        VARCHAR(64)  DEFAULT NULL            COMMENT '座位号2',
  `superior`        VARCHAR(32)  DEFAULT NULL            COMMENT '上级工号',
  `createOperator`  VARCHAR(32)  DEFAULT NULL            COMMENT '创建人',
  `createTime`      DATETIME     DEFAULT NULL            COMMENT '创建时间',
  `lastOperator`    VARCHAR(32)  DEFAULT NULL            COMMENT '最后修改人',
  `lastTime`        DATETIME     DEFAULT NULL            COMMENT '最后修改时间',
  `rank_num`        VARCHAR(32)  DEFAULT NULL            COMMENT '职级',
  `created_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '记录创建时间',
  `updated_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '记录更新时间',
  PRIMARY KEY (`user_id`),
  KEY `idx_department` (`department`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户信息表（复刻自 asset 工程 sys_user）';

SET FOREIGN_KEY_CHECKS = 1;

-- ----------------------------
-- 测试数据（工号 / 姓名 / 部门 = user_id / username / department）
-- ----------------------------
INSERT INTO `sys_user`
  (`user_id`, `ADAccount`, `username`, `password`, `pinyin`, `gender`, `empNo4`, `empNo7`, `department`, `dep_id`, `team_id`, `group_id`, `position`, `base`, `cellphone1`, `superior`, `rank_num`)
VALUES
  ('NO.0001', 'zhangsan',   '张三',   NULL, 'zhangsan',   '男', '0001', '1000001', '研发一部', 1, 11, 111, '开发工程师', '上海', '13800000001', NULL,      'P5'),
  ('NO.0002', 'lisi',       '李四',   NULL, 'lisi',       '女', '0002', '1000002', '研发一部', 1, 11, 111, '高级工程师', '上海', '13800000002', 'NO.0001', 'P6'),
  ('NO.0003', 'wangwu',     '王五',   NULL, 'wangwu',     '男', '0003', '1000003', '研发二部', 2, 12, 121, '开发工程师', '北京', '13800000003', NULL,      'P5'),
  ('NO.0004', 'zhaoliu',    '赵六',   NULL, 'zhaoliu',    '女', '0004', '1000004', '测试团队', 3, 13, 131, '测试工程师', '北京', '13800000004', NULL,      'P4'),
  ('NO.0005', 'sunqi',      '孙七',   NULL, 'sunqi',      '男', '0005', '1000005', '测试团队', 3, 13, 131, '测试经理',   '深圳', '13800000005', 'NO.0001', 'P7'),
  ('NO.0006', 'zhouba',     '周八',   NULL, 'zhouba',     '女', '0006', '1000006', '研发二部', 2, 12, 121, '运维工程师', '深圳', '13800000006', 'NO.0003', 'P4');
