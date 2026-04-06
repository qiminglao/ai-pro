package com.aipro.chnl.service.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 审计日志实体
 * 注意：不继承 BaseEntity，因为审计日志无 update_tm 和 is_deleted
 */
@Data
@TableName("recon_audit_log")
public class ReconAuditLogEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 对账编号 */
    private String reconNo;

    /** 批次号 */
    private String batchId;

    /** 操作目标表名 */
    private String targetTable;

    /** 操作目标记录ID */
    private Long targetId;

    /** 操作类型: CREATE/STATE_CHANGE/MANUAL_WRITE_OFF/OFFLINE_PAYMENT/SKIP_PAYMENT/REPARSE */
    private String action;

    /** 变更前状态 */
    private String beforeState;

    /** 变更后状态 */
    private String afterState;

    /** 操作人: SYSTEM / 运维人员姓名 */
    private String operator;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createTm;
}
