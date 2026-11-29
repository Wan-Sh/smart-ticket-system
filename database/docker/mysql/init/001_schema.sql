-- 智能客服工单管理与溯源系统：建表脚本
-- 严格对应实验报告表2-4 至表2-9 的字段、类型、约束与索引
-- 必须显式声明客户端字符集，否则 CHECK 约束中的中文字面量会被按 latin1 解析成乱码
SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS smart_ticket
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE smart_ticket;

-- 表2-4 t_user（用户表）：用户、客服、系统管理员三类账号
CREATE TABLE IF NOT EXISTS t_user (
    user_id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(32) COLLATE utf8mb4_bin NOT NULL,
    password VARCHAR(64) NOT NULL,
    role VARCHAR(16) NOT NULL DEFAULT 'USER',
    status TINYINT(1) NOT NULL DEFAULT 1,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id),
    UNIQUE KEY uk_t_user_username (username),
    KEY idx_t_user_role (role),
    CONSTRAINT chk_t_user_username_format CHECK (username REGEXP '^[A-Za-z0-9]{4,32}$'),
    CONSTRAINT chk_t_user_password_length CHECK (CHAR_LENGTH(password) BETWEEN 20 AND 64),
    CONSTRAINT chk_t_user_role CHECK (role IN ('USER', 'CS', 'ADMIN')),
    CONSTRAINT chk_t_user_status CHECK (status IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 表2-8 t_category_dict（分类词典表）：分类名称与关键词集合，供智能分类使用
CREATE TABLE IF NOT EXISTS t_category_dict (
    category_id BIGINT NOT NULL AUTO_INCREMENT,
    category_name VARCHAR(50) NOT NULL,
    keywords VARCHAR(255) NOT NULL,
    status TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (category_id),
    UNIQUE KEY uk_t_category_dict_name (category_name),
    CONSTRAINT chk_t_category_dict_status CHECK (status IN (0, 1)),
    CONSTRAINT chk_t_category_dict_keywords CHECK (CHAR_LENGTH(keywords) BETWEEN 1 AND 255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 表2-5 t_ticket（工单表）：状态只有“新建／处理中／已关闭”三种
CREATE TABLE IF NOT EXISTS t_ticket (
    ticket_id BIGINT NOT NULL AUTO_INCREMENT,
    ticket_no VARCHAR(20) NOT NULL,
    user_id BIGINT NOT NULL,
    title VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    category_id BIGINT DEFAULT NULL,
    status VARCHAR(16) NOT NULL DEFAULT '新建',
    handler_id BIGINT DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    accept_time DATETIME DEFAULT NULL,
    close_time DATETIME DEFAULT NULL,
    last_reply_time DATETIME DEFAULT NULL,
    PRIMARY KEY (ticket_id),
    UNIQUE KEY uk_t_ticket_no (ticket_no),
    KEY idx_t_ticket_user (user_id),
    KEY idx_t_ticket_status (status),
    KEY idx_t_ticket_category (category_id),
    KEY idx_t_ticket_handler (handler_id),
    KEY idx_t_ticket_create_time (create_time),
    CONSTRAINT fk_t_ticket_user FOREIGN KEY (user_id) REFERENCES t_user (user_id) ON DELETE RESTRICT,
    CONSTRAINT fk_t_ticket_handler FOREIGN KEY (handler_id) REFERENCES t_user (user_id) ON DELETE SET NULL,
    CONSTRAINT fk_t_ticket_category FOREIGN KEY (category_id) REFERENCES t_category_dict (category_id) ON DELETE SET NULL,
    CONSTRAINT chk_t_ticket_status CHECK (status IN ('新建', '处理中', '已关闭')),
    CONSTRAINT chk_t_ticket_title_length CHECK (CHAR_LENGTH(title) BETWEEN 1 AND 100),
    CONSTRAINT chk_t_ticket_description_length CHECK (CHAR_LENGTH(description) BETWEEN 1 AND 2000)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 表2-6 t_message（会话记录表）：支撑溯源，按发送时间升序回放
CREATE TABLE IF NOT EXISTS t_message (
    msg_id BIGINT NOT NULL AUTO_INCREMENT,
    ticket_id BIGINT NOT NULL,
    sender_id BIGINT NOT NULL,
    content VARCHAR(1000) NOT NULL,
    send_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (msg_id),
    KEY idx_t_message_ticket_time (ticket_id, send_time, msg_id),
    KEY idx_t_message_send_time (send_time),
    CONSTRAINT fk_t_message_ticket FOREIGN KEY (ticket_id) REFERENCES t_ticket (ticket_id) ON DELETE RESTRICT,
    CONSTRAINT fk_t_message_sender FOREIGN KEY (sender_id) REFERENCES t_user (user_id) ON DELETE RESTRICT,
    CONSTRAINT chk_t_message_content_length CHECK (CHAR_LENGTH(content) BETWEEN 1 AND 1000)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 表2-7 t_knowledge（知识库条目表）：常见问题与解决方案及关键词
CREATE TABLE IF NOT EXISTS t_knowledge (
    kb_id BIGINT NOT NULL AUTO_INCREMENT,
    question VARCHAR(200) NOT NULL,
    answer TEXT NOT NULL,
    keywords VARCHAR(255) NOT NULL,
    category_id BIGINT DEFAULT NULL,
    creator_id BIGINT NOT NULL,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    use_count INT NOT NULL DEFAULT 0,
    status TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (kb_id),
    KEY idx_t_knowledge_category (category_id),
    KEY idx_t_knowledge_status (status),
    CONSTRAINT fk_t_knowledge_category FOREIGN KEY (category_id) REFERENCES t_category_dict (category_id) ON DELETE SET NULL,
    CONSTRAINT fk_t_knowledge_creator FOREIGN KEY (creator_id) REFERENCES t_user (user_id) ON DELETE RESTRICT,
    CONSTRAINT chk_t_knowledge_question_length CHECK (CHAR_LENGTH(question) BETWEEN 1 AND 200),
    CONSTRAINT chk_t_knowledge_answer_length CHECK (CHAR_LENGTH(answer) BETWEEN 1 AND 2000),
    CONSTRAINT chk_t_knowledge_use_count CHECK (use_count >= 0),
    CONSTRAINT chk_t_knowledge_status CHECK (status IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 表2-9 t_operation_log（操作日志表）：记录接单、关闭、知识库变更等关键操作
CREATE TABLE IF NOT EXISTS t_operation_log (
    log_id BIGINT NOT NULL AUTO_INCREMENT,
    operator_id BIGINT NOT NULL,
    op_type VARCHAR(32) NOT NULL,
    target_id BIGINT NOT NULL,
    op_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (log_id),
    KEY idx_t_operation_log_operator (operator_id),
    KEY idx_t_operation_log_type (op_type),
    KEY idx_t_operation_log_time (op_time),
    CONSTRAINT fk_t_operation_log_operator FOREIGN KEY (operator_id) REFERENCES t_user (user_id) ON DELETE RESTRICT,
    CONSTRAINT chk_t_operation_log_type CHECK (op_type IN ('SUBMIT', 'ACCEPT', 'REPLY', 'CLOSE', 'KB_EDIT'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
