package com.aipro.chnl.service.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.aipro.chnl.service.handler.VarcharArrayTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 对账支付实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "recon_payment", autoResultMap = true)
public class ReconPaymentEntity extends BaseEntity {

    /** 支付时间 */
    private LocalDateTime payTime;

    /** 支付金额 */
    private BigDecimal payAmount;

    /** 银行流水号 */
    private String payFlowId;

    /** 付款方户名 */
    private String payerName;

    /** 付款方账号 */
    private String payerAccount;

    /** 付款方银行 */
    private String payerBank;

    /** 收款方户名 */
    private String payeeName;

    /** 收款方账号 */
    private String payeeAccount;

    /** 收款方银行 */
    private String payeeBank;

    /** 渠道内部支付批次号 */
    private String chnlPayNo;

    /** 确认批次号列表 (PostgreSQL ARRAY) */
    @TableField(typeHandler = VarcharArrayTypeHandler.class)
    private List<String> confirmBatchIds;

    /** 校验状态: 0=核算未通过 1=核算通过 */
    private Integer verifyStatus;

    /** 支付来源: online/offline */
    private String source;
}
