# 数据库表结构

## Overview

PostgreSQL 数据库，共 7 张表。所有表使用 `create_tm`/`update_tm`/`is_deleted` 公共字段。

## 公共约定

- 所有表使用自增 bigint 主键 `id`
- `create_tm` 默认 `CURRENT_TIMESTAMP`，不可更新
- `update_tm` 默认 `CURRENT_TIMESTAMP`，每次更新自动刷新
- `is_deleted` 默认 `0`（0=未删除, 1=已删除），使用 MyBatis-Plus `@TableLogic`
- decimal 统一使用 `decimal(16, 2)`
- varchar 长度没有特别说明的默认 `varchar(64)`

## recon_task（对账任务）

```sql
CREATE TABLE recon_task (
    id              BIGSERIAL       PRIMARY KEY,
    recon_no        VARCHAR(64)     NOT NULL,
    recon_scene     VARCHAR(32)     NOT NULL,   -- premium/surrender/netting/claim
    recon_state     VARCHAR(32)     NOT NULL,   -- submit/confirm/payment/payment_pending/writeOff/completed/manual_closed
    recon_date      VARCHAR(8)      NOT NULL,   -- yyyyMMdd
    recon_start_tm  TIMESTAMP       NOT NULL,   -- 账期开始(含)
    recon_end_tm    TIMESTAMP       NOT NULL,   -- 账期结束(不含)
    create_tm       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_tm       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_deleted      INT             NOT NULL DEFAULT 0,
    CONSTRAINT uk_recon_task_recon_no UNIQUE (recon_no)
);

CREATE INDEX idx_recon_task_date ON recon_task (recon_date);
CREATE INDEX idx_recon_task_state ON recon_task (recon_state);
CREATE INDEX idx_recon_task_scene_state ON recon_task (recon_scene, recon_state);
```

## recon_submit（对账提交）

```sql
CREATE TABLE recon_submit (
    id              BIGSERIAL       PRIMARY KEY,
    recon_no        VARCHAR(64)     NOT NULL,
    batch_id        VARCHAR(64)     NOT NULL,
    file_url        VARCHAR(512)    NOT NULL,   -- SFTP 文件路径
    file_name       VARCHAR(256),               -- 文件名
    total_count     INT             NOT NULL,
    submit_status   INT             NOT NULL DEFAULT 0,  -- 0=待处理 1=解析成功 2=解析失败
    create_tm       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_tm       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_deleted      INT             NOT NULL DEFAULT 0,
    CONSTRAINT uk_recon_submit_batch_id UNIQUE (batch_id)
);

CREATE INDEX idx_recon_submit_recon_no ON recon_submit (recon_no);
```

## recon_submit_detail（提交明细）

```sql
CREATE TABLE recon_submit_detail (
    id              BIGSERIAL       PRIMARY KEY,
    recon_no        VARCHAR(64)     NOT NULL,
    batch_id        VARCHAR(64)     NOT NULL,   -- 关联 recon_submit.batch_id
    chl_code        VARCHAR(32)     NOT NULL,   -- 渠道编码
    chl_order_no    VARCHAR(64)     NOT NULL,   -- 渠道方订单号
    ply_no          VARCHAR(64)     NOT NULL,   -- 保单号
    ply_status      INT             NOT NULL,   -- 1=出保 2=退保
    premium         DECIMAL(16,2)   NOT NULL,   -- 保费金额
    pro_tm          TIMESTAMP       NOT NULL,   -- 投退保时间
    plan            VARCHAR(64)     NOT NULL,   -- 款别编码
    create_tm       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_tm       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_deleted      INT             NOT NULL DEFAULT 0
);

CREATE INDEX idx_recon_submit_detail_batch ON recon_submit_detail (batch_id);
CREATE INDEX idx_recon_submit_detail_recon ON recon_submit_detail (recon_no);
CREATE INDEX idx_recon_submit_detail_ply ON recon_submit_detail (ply_no);
```

## recon_confirm（对账确认）

```sql
CREATE TABLE recon_confirm (
    id              BIGSERIAL       PRIMARY KEY,
    recon_no        VARCHAR(64)     NOT NULL,
    batch_id        VARCHAR(64)     NOT NULL,
    file_url        VARCHAR(512)    NOT NULL,
    file_name       VARCHAR(256),
    premium_in      DECIMAL(16,2)   NOT NULL,   -- 投保保费总额（正数）
    premium_out     DECIMAL(16,2)   NOT NULL,   -- 退保保费总额（正数）
    premium         DECIMAL(16,2)   NOT NULL,   -- 轧差净额 = premium_in - premium_out
    total_count     INT             NOT NULL,
    confirm_status  INT             NOT NULL,   -- 0=不匹配 1=匹配
    create_tm       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_tm       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_deleted      INT             NOT NULL DEFAULT 0,
    CONSTRAINT uk_recon_confirm_batch_id UNIQUE (batch_id)
);

CREATE INDEX idx_recon_confirm_recon_no ON recon_confirm (recon_no);
```

## recon_confirm_detail（确认明细）

```sql
CREATE TABLE recon_confirm_detail (
    id              BIGSERIAL       PRIMARY KEY,
    recon_no        VARCHAR(64)     NOT NULL,
    batch_id        VARCHAR(64)     NOT NULL,   -- 关联 recon_confirm.batch_id
    chl_code        VARCHAR(32)     NOT NULL,
    chl_order_no    VARCHAR(64)     NOT NULL,
    ply_no          VARCHAR(64)     NOT NULL,
    ply_status      INT             NOT NULL,   -- 1=出保 2=退保
    premium         DECIMAL(16,2)   NOT NULL,
    pro_tm          TIMESTAMP       NOT NULL,
    plan            VARCHAR(64)     NOT NULL,
    pay_flow_id     VARCHAR(128),               -- 支付流水号，payment_status=1时有值
    confirm_status  INT             NOT NULL,   -- 0=不匹配 1=匹配
    payment_status  INT             NOT NULL DEFAULT 0,   -- 0=未支付 1=已支付
    writeOff_status INT             NOT NULL DEFAULT 0,   -- 0=未核销 1=已核销
    remark          VARCHAR(512),               -- 不匹配时填原因
    create_tm       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_tm       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_deleted      INT             NOT NULL DEFAULT 0
);

CREATE INDEX idx_recon_confirm_detail_batch ON recon_confirm_detail (batch_id);
CREATE INDEX idx_recon_confirm_detail_recon ON recon_confirm_detail (recon_no);
CREATE INDEX idx_recon_confirm_detail_ply ON recon_confirm_detail (ply_no);
```

## recon_payment（对账支付）

```sql
CREATE TABLE recon_payment (
    id                  BIGSERIAL       PRIMARY KEY,
    pay_time            TIMESTAMP       NOT NULL,
    pay_amount          DECIMAL(16,2)   NOT NULL,
    pay_flow_id         VARCHAR(128)    NOT NULL,   -- 银行流水号
    payer_name          VARCHAR(128)    NOT NULL,
    payer_account       VARCHAR(64)     NOT NULL,
    payer_bank          VARCHAR(128)    NOT NULL,
    payee_name          VARCHAR(128)    NOT NULL,
    payee_account       VARCHAR(64)     NOT NULL,
    payee_bank          VARCHAR(128)    NOT NULL,
    chnl_pay_no         VARCHAR(64),                -- 渠道内部支付批次号
    confirm_batch_ids   VARCHAR(64)[]   NOT NULL,   -- PostgreSQL ARRAY，关联 recon_confirm.batch_id
    verify_status       INT             NOT NULL,   -- 0=核算未通过 1=核算通过
    source              VARCHAR(16)     NOT NULL DEFAULT 'online',  -- online/offline
    create_tm           TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_tm           TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_deleted          INT             NOT NULL DEFAULT 0
);

CREATE INDEX idx_recon_payment_flow ON recon_payment (pay_flow_id);
```

## recon_audit_log（审计日志）

```sql
CREATE TABLE recon_audit_log (
    id              BIGSERIAL       PRIMARY KEY,
    recon_no        VARCHAR(64)     NOT NULL,
    batch_id        VARCHAR(64),
    target_table    VARCHAR(32)     NOT NULL,   -- 操作目标表名
    target_id       BIGINT,                     -- 操作目标记录ID
    action          VARCHAR(32)     NOT NULL,   -- 操作类型，见下方枚举
    before_state    VARCHAR(32),
    after_state     VARCHAR(32),
    operator        VARCHAR(64)     NOT NULL,   -- SYSTEM / 运维人员姓名
    remark          VARCHAR(512),
    create_tm       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 审计日志表无 update_tm 和 is_deleted，日志不可修改和删除
CREATE INDEX idx_recon_audit_log_recon ON recon_audit_log (recon_no);
CREATE INDEX idx_recon_audit_log_action ON recon_audit_log (action);
```

### action 枚举值

| 值 | 含义 | 说明 |
|----|------|------|
| `CREATE` | 创建记录 | 新建 task/submit/confirm/payment 时 |
| `STATE_CHANGE` | 状态变更 | task.recon_state 变更时 |
| `MANUAL_WRITE_OFF` | 手工核销 | 运维手动核销 |
| `OFFLINE_PAYMENT` | 线下打款补录 | 运维补录线下支付 |
| `SKIP_PAYMENT` | 跳过支付 | 运维确认免付 |
| `REPARSE` | 重新解析 | 运维重新触发文件解析 |

## MyBatis-Plus 配置要求

### ARRAY 类型处理

`recon_payment.confirm_batch_ids` 需要自定义 `TypeHandler`：

```java
@MappedJdbcTypes(JdbcType.ARRAY)
@MappedTypes(List.class)
public class VarcharArrayTypeHandler extends BaseTypeHandler<List<String>> {
    // 实现 Java List<String> ↔ PostgreSQL varchar[] 的互转
}
```

### 审计字段自动填充

```java
@Component
public class ReconMetaObjectHandler implements MetaObjectHandler {
    @Override
    public void insertFill(MetaObject metaObject) {
        this.strictInsertFill(metaObject, "createTm", LocalDateTime.class, LocalDateTime.now());
        this.strictInsertFill(metaObject, "updateTm", LocalDateTime.class, LocalDateTime.now());
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        this.strictUpdateFill(metaObject, "updateTm", LocalDateTime.class, LocalDateTime.now());
    }
}
```
