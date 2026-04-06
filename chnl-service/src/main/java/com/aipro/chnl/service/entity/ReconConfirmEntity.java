package com.aipro.chnl.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 对账确认实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("recon_confirm")
public class ReconConfirmEntity extends BaseEntity {

    /** 对账编号 */
    private String reconNo;

    /** 确认批次号 */
    private String batchId;

    /** 文件URL */
    private String fileUrl;

    /** 文件名 */
    private String fileName;

    /** 投保保费总额（正数） */
    private BigDecimal premiumIn;

    /** 退保保费总额（正数） */
    private BigDecimal premiumOut;

    /** 轧差净额 = premiumIn - premiumOut */
    private BigDecimal premium;

    /** 总记录数 */
    private Integer totalCount;

    /** 确认状态: 0=不匹配 1=匹配 */
    private Integer confirmStatus;
}
