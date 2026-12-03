-- Wiki 在线文档功能建表脚本（对齐 docs/重构wiki功能.md）
-- 库字符集 utf8mb4；字段 created_at / updated_at 按工程规范命名

CREATE TABLE IF NOT EXISTS `wiki_document` (
    `id`         VARCHAR(32)  NOT NULL COMMENT '唯一主键（雪花ID）',
    `emp_no`     VARCHAR(16)  NOT NULL COMMENT '归属操作员工号（7位，完全按人隔离）',
    `title`      VARCHAR(255) NOT NULL COMMENT '文档或文件夹标题',
    `content`    LONGTEXT     NULL COMMENT 'Markdown原始内容（文件夹此项为空）',
    `type`       TINYINT      NOT NULL DEFAULT 2 COMMENT '节点类型: 1-文件夹, 2-文档',
    `parent_id`  VARCHAR(32)  NOT NULL DEFAULT '0' COMMENT '父级ID，0表示根目录',
    `sort_order` INT          NOT NULL DEFAULT 0 COMMENT '同层级排序权重，数字越小越靠前',
    `is_public`  TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '文档公开状态：0=私密，1=公开',
    `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_emp_parent` (`emp_no`, `parent_id`),
    KEY `idx_wiki_doc_public_user` (`is_public`, `emp_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Wiki文档主表';

CREATE TABLE IF NOT EXISTS `wiki_favorites` (
    `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
    `emp_no`         VARCHAR(16)  NOT NULL COMMENT '收藏动作的发起人（当前用户工号）',
    `document_id`    VARCHAR(32)  NOT NULL COMMENT '被收藏的文档 ID（关联 wiki_document.id）',
    `document_title` VARCHAR(255) NULL COMMENT '收藏时的文档标题（冗余，源文档删除后仍可显示）',
    `created_at`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_emp_document` (`emp_no`, `document_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Wiki 文档收藏关系表';
