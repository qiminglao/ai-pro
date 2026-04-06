package com.aipro.chnl.common.dto;

import lombok.Data;

import java.util.List;

/**
 * 状态查询响应通用模型
 */
@Data
public class ReconStatusResultDTO {

    /** 对账编号 */
    private String reconNo;

    /** 当前状态：submit/confirm等 */
    private String reconState;

    /** 文件列表 */
    private List<FileInfo> files;

    @Data
    public static class FileInfo {
        private String batchId;
        private String fileName;
        private String filePath;
        private Integer recordCount;
        private Integer submitStatus;
    }
}