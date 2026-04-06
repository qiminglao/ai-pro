package com.aipro.chnl.common.dto.bytedance;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 接收字节跳动渠道推送文件下载链接的请求模型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ByteFileNotifyRequest {

    /** 批次号/对账日期标识 */
    @NotBlank(message = "批次号不能为空")
    private String batchNo;

    /** 业务场景代码 (如 premium - 保费, commission - 佣金) */
    @NotBlank(message = "业务场景代码不能为空")
    private String sceneCode;

    /** 字节侧提供的账单数据下载链接 */
    @NotBlank(message = "文件下载链接不能为空")
    private String fileUrl;

}
