-- 车间零件工序报工统计系统 建表脚本 v4.0
CREATE DATABASE IF NOT EXISTS workshop_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE workshop_db;

-- 工人表
CREATE TABLE IF NOT EXISTS workers (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    work_no     VARCHAR(20)  NOT NULL UNIQUE COMMENT '工号',
    name        VARCHAR(20)  NOT NULL COMMENT '姓名',
    password    VARCHAR(255) NOT NULL COMMENT 'BCrypt密码',
    phone       VARCHAR(11)  DEFAULT NULL COMMENT '手机号',
    is_admin    TINYINT      NOT NULL DEFAULT 0 COMMENT '1管理员/0工人',
    first_login TINYINT      NOT NULL DEFAULT 1 COMMENT '1首次登录需改密',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1在职/0离职',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工人表';

-- 零件表
CREATE TABLE IF NOT EXISTS parts (
    id         INT PRIMARY KEY AUTO_INCREMENT,
    part_code  VARCHAR(20) NOT NULL UNIQUE COMMENT '零件编号',
    part_name  VARCHAR(50) NOT NULL COMMENT '零件名称',
    status     TINYINT     NOT NULL DEFAULT 1 COMMENT '1启用/0停用',
    created_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME    DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='零件表';

-- 工序表（含统一工价）
CREATE TABLE IF NOT EXISTS processes (
    id           INT PRIMARY KEY AUTO_INCREMENT,
    process_code VARCHAR(20)    NOT NULL UNIQUE COMMENT '工序编号',
    process_name VARCHAR(50)    NOT NULL COMMENT '工序名称',
    unit_price   DECIMAL(19,4)  NOT NULL DEFAULT 0.0000 COMMENT '计件单价',
    status       TINYINT        NOT NULL DEFAULT 1 COMMENT '1启用/0停用',
    created_at   DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   DATETIME       DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工序字典表';

-- 零件工序关联表
CREATE TABLE IF NOT EXISTS part_processes (
    id         INT PRIMARY KEY AUTO_INCREMENT,
    part_id    INT      NOT NULL COMMENT '零件ID',
    process_id INT      NOT NULL COMMENT '工序ID',
    sort_order INT      NOT NULL DEFAULT 0 COMMENT '加工顺序',
    status     TINYINT  NOT NULL DEFAULT 1 COMMENT '1启用/0停用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_part_process (part_id, process_id),
    KEY idx_part_id (part_id),
    KEY idx_process_id (process_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='零件工序关联表';

-- 批次表
CREATE TABLE IF NOT EXISTS batches (
    id             INT PRIMARY KEY AUTO_INCREMENT,
    batch_no       VARCHAR(30) NOT NULL UNIQUE COMMENT '批次号',
    part_id        INT         NOT NULL COMMENT '零件ID',
    total_quantity INT         NOT NULL COMMENT '批次总数',
    status         TINYINT     NOT NULL DEFAULT 1 COMMENT '1生产中/2已完成/0已取消',
    created_by     INT         NOT NULL COMMENT '创建人',
    remark         VARCHAR(255) DEFAULT NULL,
    created_at     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME    DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_part_id (part_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='批次表';

-- 报工记录表
CREATE TABLE IF NOT EXISTS work_records (
    id                    INT PRIMARY KEY AUTO_INCREMENT,
    worker_id             INT            NOT NULL,
    batch_id              INT            NOT NULL,
    part_id               INT            NOT NULL,
    process_id            INT            NOT NULL,
    good_count            INT            NOT NULL DEFAULT 0 COMMENT '成品数',
    bad_count             INT            NOT NULL DEFAULT 0 COMMENT '报废数',
    total_price           DECIMAL(19,4)  NOT NULL DEFAULT 0.0000 COMMENT '金额',
    unit_price_snapshot   DECIMAL(19,4)  NOT NULL COMMENT '工价快照',
    process_name_snapshot VARCHAR(50)    NOT NULL COMMENT '工序名快照',
    part_name_snapshot    VARCHAR(50)    NOT NULL COMMENT '零件名快照',
    batch_no_snapshot     VARCHAR(30)    NOT NULL COMMENT '批次号快照',
    work_date             DATE           NOT NULL COMMENT '报工日期',
    remark                VARCHAR(255)   DEFAULT NULL,
    created_at            DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at            DATETIME       DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_worker_batch_process_date (worker_id, batch_id, process_id, work_date),
    KEY idx_worker_id (worker_id),
    KEY idx_batch_id (batch_id),
    KEY idx_work_date (work_date),
    KEY idx_part_process (part_id, process_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报工记录表';

-- 工人工序权限表
CREATE TABLE IF NOT EXISTS worker_processes (
    id         INT PRIMARY KEY AUTO_INCREMENT,
    worker_id  INT      NOT NULL,
    process_id INT      NOT NULL,
    status     TINYINT  NOT NULL DEFAULT 1 COMMENT '1启用/0停用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_worker_process (worker_id, process_id),
    KEY idx_worker_id (worker_id),
    KEY idx_process_id (process_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工人工序权限表';

-- 登录日志
CREATE TABLE IF NOT EXISTS login_logs (
    id         INT PRIMARY KEY AUTO_INCREMENT,
    worker_id  INT          NOT NULL,
    login_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ip         VARCHAR(45)  DEFAULT NULL,
    user_agent VARCHAR(255) DEFAULT NULL,
    KEY idx_worker_id (worker_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志表';

-- 操作日志
CREATE TABLE IF NOT EXISTS operation_logs (
    id            INT PRIMARY KEY AUTO_INCREMENT,
    operator_id   INT          NOT NULL,
    operator_name VARCHAR(20)  NOT NULL,
    action_type   VARCHAR(50)  NOT NULL,
    detail        TEXT,
    ip            VARCHAR(45)  DEFAULT NULL,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_operator_id (operator_id),
    KEY idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 默认账号由应用启动时 DataInitializer 初始化（BCrypt）
