package com.aipro.chnl.common.dto.tc;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 接收同程数据已准备通知 请求模型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TcConfirmNotifyRequest {

    /** 对账日期,格式yyyyMMdd */
    @NotBlank(message = "对账日期不能为空")
    private String billingDate;

    /** 账期开始时间,格式yyyyMMddHHmmss(含当前) */
    @NotBlank(message = "账期开始时间不能为空")
    private String billingStartTime;

    /** 账期结束时间,格式yyyyMMddHHmmss(不含当前) */
    @NotBlank(message = "账期结束时间不能为空")
    private String billingEndTime;

    /** 匹配的文件相对路径 */
    @NotBlank(message = "匹配文件路径不能为空")
    private String matchFile;

    /** 不匹配的文件相对路径 */
    private String disMatchFile;

    /** 匹配的总数量 */
    @NotNull(message = "匹配的总数量不能为空")
    private Integer matchCount;

    /** 不匹配的总数量 */
    @NotNull(message = "不匹配的总数量不能为空")
    private Integer disMatchCount;
}
