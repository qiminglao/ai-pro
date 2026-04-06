-- =============================================================
-- 渠道对账结算系统 DDL 脚本
-- Database: PostgreSQL 13+
-- Version:  V1
-- =============================================================

-- 1. 对账任务
CREATE TABLE recon_task (
    id              BIGSERIAL       PRIMARY KEY,
    recon_no        VARCHAR(64)     NOT NULL,
    recon_scene     VARCHAR(32)     NOT NULL,
    recon_state     VARCHAR(32)     NOT NULL,
    recon_date      VARCHAR(8)      NOT NULL,
    recon_start_tm  TIMESTAMP       NOT NULL,
    recon_end_tm    TIMESTAMP       NOT NULL,
    create_tm       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_tm       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_deleted      INT             NOT NULL DEFAULT 0,
    CONSTRAINT uk_recon_task_recon_no UNIQUE (recon_no)
);

CREATE INDEX idx_recon_task_date ON recon_task (recon_date);
CREATE INDEX idx_recon_task_state ON recon_task (recon_state);
CREATE INDEX idx_recon_task_scene_state ON recon_task (recon_scene, recon_state);

-- 2. 对账提交
CREATE TABLE recon_submit (
    id              BIGSERIAL       PRIMARY KEY,
    recon_no        VARCHAR(64)     NOT NULL,
    batch_id        VARCHAR(64)     NOT NULL,
    file_url        VARCHAR(512)    NOT NULL,
    file_name       VARCHAR(256),
    total_count     INT             NOT NULL,
    submit_status   INT             NOT NULL DEFAULT 0,
    create_tm       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_tm       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_deleted      INT             NOT NULL DEFAULT 0,
    CONSTRAINT uk_recon_submit_batch_id UNIQUE (batch_id)
);

CREATE INDEX idx_recon_submit_recon_no ON recon_submit (recon_no);

-- 3. 提交明细
CREATE TABLE recon_submit_detail (
    id              BIGSERIAL       PRIMARY KEY,
    recon_no        VARCHAR(64)     NOT NULL,
    batch_id        VARCHAR(64)     NOT NULL,
    chl_code        VARCHAR(32)     NOT NULL,
    chl_order_no    VARCHAR(64)     NOT NULL,
    ply_no          VARCHAR(64)     NOT NULL,
    ply_status      INT             NOT NULL,
    premium         DECIMAL(16,2)   NOT NULL,
    pro_tm          TIMESTAMP       NOT NULL,
    plan            VARCHAR(64)     NOT NULL,
    create_tm       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_tm       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_deleted      INT             NOT NULL DEFAULT 0
);

CREATE INDEX idx_recon_submit_detail_batch ON recon_submit_detail (batch_id);
CREATE INDEX idx_recon_submit_detail_recon ON recon_submit_detail (recon_no);
CREATE INDEX idx_recon_submit_detail_ply ON recon_submit_detail (ply_no);

-- 4. 对账确认
CREATE TABLE recon_confirm (
    id              BIGSERIAL       PRIMARY KEY,
    recon_no        VARCHAR(64)     NOT NULL,
    batch_id        VARCHAR(64)     NOT NULL,
    file_url        VARCHAR(512)    NOT NULL,
    file_name       VARCHAR(256),
    premium_in      DECIMAL(16,2)   NOT NULL,
    premium_out     DECIMAL(16,2)   NOT NULL,
    premium         DECIMAL(16,2)   NOT NULL,
    total_count     INT             NOT NULL,
    confirm_status  INT             NOT NULL,
    create_tm       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_tm       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_deleted      INT             NOT NULL DEFAULT 0,
    CONSTRAINT uk_recon_confirm_batch_id UNIQUE (batch_id)
);

CREATE INDEX idx_recon_confirm_recon_no ON recon_confirm (recon_no);

-- 5. 确认明细
CREATE TABLE recon_confirm_detail (
    id              BIGSERIAL       PRIMARY KEY,
    recon_no        VARCHAR(64)     NOT NULL,
    batch_id        VARCHAR(64)     NOT NULL,
    chl_code        VARCHAR(32)     NOT NULL,
    chl_order_no    VARCHAR(64)     NOT NULL,
    ply_no          VARCHAR(64)     NOT NULL,
    ply_status      INT             NOT NULL,
    premium         DECIMAL(16,2)   NOT NULL,
    pro_tm          TIMESTAMP       NOT NULL,
    plan            VARCHAR(64)     NOT NULL,
    pay_flow_id     VARCHAR(128),
    confirm_status  INT             NOT NULL,
    payment_status  INT             NOT NULL DEFAULT 0,
    writeOff_status INT             NOT NULL DEFAULT 0,
    remark          VARCHAR(512),
    create_tm       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_tm       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_deleted      INT             NOT NULL DEFAULT 0
);

CREATE INDEX idx_recon_confirm_detail_batch ON recon_confirm_detail (batch_id);
CREATE INDEX idx_recon_confirm_detail_recon ON recon_confirm_detail (recon_no);
CREATE INDEX idx_recon_confirm_detail_ply ON recon_confirm_detail (ply_no);

-- 6. 对账支付
CREATE TABLE recon_payment (
    id                  BIGSERIAL       PRIMARY KEY,
    pay_time            TIMESTAMP       NOT NULL,
    pay_amount          DECIMAL(16,2)   NOT NULL,
    pay_flow_id         VARCHAR(128)    NOT NULL,
    payer_name          VARCHAR(128)    NOT NULL,
    payer_account       VARCHAR(64)     NOT NULL,
    payer_bank          VARCHAR(128)    NOT NULL,
    payee_name          VARCHAR(128)    NOT NULL,
    payee_account       VARCHAR(64)     NOT NULL,
    payee_bank          VARCHAR(128)    NOT NULL,
    chnl_pay_no         VARCHAR(64),
    confirm_batch_ids   VARCHAR(64)[]   NOT NULL,
    verify_status       INT             NOT NULL,
    source              VARCHAR(16)     NOT NULL DEFAULT 'online',
    create_tm           TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_tm           TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_deleted          INT             NOT NULL DEFAULT 0
);

CREATE INDEX idx_recon_payment_flow ON recon_payment (pay_flow_id);

-- 7. 审计日志（无 update_tm 和 is_deleted，日志不可修改和删除）
CREATE TABLE recon_audit_log (
    id              BIGSERIAL       PRIMARY KEY,
    recon_no        VARCHAR(64)     NOT NULL,
    batch_id        VARCHAR(64),
    target_table    VARCHAR(32)     NOT NULL,
    target_id       BIGINT,
    action          VARCHAR(32)     NOT NULL,
    before_state    VARCHAR(32),
    after_state     VARCHAR(32),
    operator        VARCHAR(64)     NOT NULL,
    remark          VARCHAR(512),
    create_tm       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_recon_audit_log_recon ON recon_audit_log (recon_no);
CREATE INDEX idx_recon_audit_log_action ON recon_audit_log (action);
