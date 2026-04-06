package com.aipro.chnl.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 确认明细实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("recon_confirm_detail")
public class ReconConfirmDetailEntity extends BaseEntity {

    /** 对账编号 */
    private String reconNo;

    /** 确认批次号 */
    private String batchId;

    /** 渠道编码 */
    private String chlCode;

    /** 渠道方订单号 */
    private String chlOrderNo;

    /** 保单号 */
    private String plyNo;

    /** 保单状态: 1=出保 2=退保 */
    private Integer plyStatus;

    /** 保费金额 */
    private BigDecimal premium;

    /** 投退保时间 */
    private LocalDateTime proTm;

    /** 款别编码 */
    private String plan;

    /** 支付流水号 */
    private String payFlowId;

    /** 确认状态: 0=不匹配 1=匹配 */
    private Integer confirmStatus;

    /** 支付状态: 0=未支付 1=已支付 */
    private Integer paymentStatus;

    /** 核销状态: 0=未核销 1=已核销 */
    private Integer writeOffStatus;

    /** 不匹配原因 */
    private String remark;
}
