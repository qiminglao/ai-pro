package com.aipro.chnl.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 对账任务实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("recon_task")
public class ReconTaskEntity extends BaseEntity {

    /** 对账编号 */
    private String reconNo;

    /** 对账场景: premium/surrender/netting/claim */
    private String reconScene;

    /** 对账状态: submit/confirm/payment/payment_pending/writeOff/completed/manual_closed */
    private String reconState;

    /** 对账日期 yyyyMMdd */
    private String reconDate;

    /** 账期开始(含) */
    private LocalDateTime reconStartTm;

    /** 账期结束(不含) */
    private LocalDateTime reconEndTm;
}
