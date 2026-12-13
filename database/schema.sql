-- ============================================================
-- 个人记账系统 - 数据库结构（MySQL 8）
-- 执行: mysql -u root -p < database/schema.sql
-- ============================================================
CREATE DATABASE IF NOT EXISTS personal_ledger
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_general_ci;

USE personal_ledger;

DROP TABLE IF EXISTS sys_operation_log;
DROP TABLE IF EXISTS ledger_bill;
DROP TABLE IF EXISTS ledger_category;
DROP TABLE IF EXISTS sys_user;

-- 用户表
CREATE TABLE sys_user (
    id         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username   VARCHAR(64)  NOT NULL COMMENT '登录账号',
    password   VARCHAR(100) NOT NULL COMMENT 'BCrypt 密码哈希',
    nickname   VARCHAR(64)  NOT NULL COMMENT '昵称',
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户表';

-- 收支分类表
CREATE TABLE ledger_category (
    id         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id    BIGINT      NOT NULL COMMENT '所属用户',
    name       VARCHAR(32) NOT NULL COMMENT '分类名称',
    type       VARCHAR(16) NOT NULL COMMENT '类型：INCOME 收入 / EXPENSE 支出',
    sort_no    INT         NOT NULL DEFAULT 0 COMMENT '排序号',
    created_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_category_user_name_type (user_id, name, type),
    KEY idx_category_user (user_id),
    CONSTRAINT fk_category_user FOREIGN KEY (user_id) REFERENCES sys_user (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '收支分类表';

-- 账单表
CREATE TABLE ledger_bill (
    id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT        NOT NULL COMMENT '所属用户',
    category_id BIGINT        NOT NULL COMMENT '分类ID',
    type        VARCHAR(16)   NOT NULL COMMENT '类型：INCOME / EXPENSE',
    amount      DECIMAL(12,2) NOT NULL COMMENT '金额（元）',
    bill_date   DATE          NOT NULL COMMENT '记账日期',
    remark      VARCHAR(255)  NULL     COMMENT '备注',
    created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_bill_user_date (user_id, bill_date),
    KEY idx_bill_category (category_id),
    CONSTRAINT fk_bill_user FOREIGN KEY (user_id) REFERENCES sys_user (id),
    CONSTRAINT fk_bill_category FOREIGN KEY (category_id) REFERENCES ledger_category (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '账单表';

-- 操作日志表
CREATE TABLE sys_operation_log (
    id         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id    BIGINT       NULL     COMMENT '操作人',
    module     VARCHAR(32)  NOT NULL COMMENT '模块',
    action     VARCHAR(64)  NOT NULL COMMENT '操作',
    method     VARCHAR(10)  NOT NULL COMMENT 'HTTP 方法',
    uri        VARCHAR(255) NOT NULL COMMENT '请求路径',
    ip         VARCHAR(64)  NULL     COMMENT '客户端 IP',
    cost_ms    INT          NOT NULL DEFAULT 0 COMMENT '耗时（毫秒）',
    success    TINYINT      NOT NULL DEFAULT 1 COMMENT '是否成功',
    error_msg  VARCHAR(500) NULL     COMMENT '失败原因',
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '时间',
    PRIMARY KEY (id),
    KEY idx_op_user (user_id),
    KEY idx_op_time (created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '操作日志表';
