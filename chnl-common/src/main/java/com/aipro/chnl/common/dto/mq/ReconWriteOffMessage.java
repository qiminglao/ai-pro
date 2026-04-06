package com.aipro.chnl.common.dto.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 异步核销消息 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReconWriteOffMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 对账编号 */
    private String reconNo;

    /** 渠道编码 */
    private String chlCode;

    /** 对账场景 */
    private String reconScene;

    /** 操作人 */
    private String operator;

    /** 备注 */
    private String remark;

}
