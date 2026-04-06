package com.aipro.chnl.common.dto;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 文件通知（提交通知/确认通知）通用模型
 */
@Data
public class ReconFileNotifyDTO {

    @NotBlank(message = "渠道编码不能为空")
    private String chlCode;

    @NotBlank(message = "通知类型不能为空")
    @Pattern(regexp = "submit|confirm", message = "通知类型只能是submit或confirm")
    private String notifyType;

    @NotBlank(message = "对账场景不能为空")
    @Pattern(regexp = "premium|surrender|netting|claim", message = "未知的对账场景")
    private String reconScene;

    @NotBlank(message = "对账日期不能为空")
    @Pattern(regexp = "\\d{8}", message = "对账日期格式必须为yyyyMMdd")
    private String reconDate;

    @NotNull(message = "账期开始时间不能为空")
    private LocalDateTime reconStartTm;

    @NotNull(message = "账期结束时间不能为空")
    private LocalDateTime reconEndTm;

    /** 保代发起时由保代传入，保司发起时为null */
    private String reconNo;

    @NotEmpty(message = "文件列表不能为空")
    @Valid
    private List<FileItem> files;

    @Data
    public static class FileItem {

        @NotBlank(message = "文件名不能为空")
        private String fileName;

        @NotBlank(message = "文件路径不能为空")
        private String filePath;

        @NotBlank(message = "文件类型不能为空")
        @Pattern(regexp = "submit|match|dismatch", message = "未知的文件类型")
        private String fileType;

        @NotNull(message = "记录数不能为空")
        private Integer recordCount;
    }
}
