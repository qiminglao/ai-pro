package com.aipro.chnl.service.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 对账提交实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("recon_submit")
public class ReconSubmitEntity extends BaseEntity {

    /** 对账编号 */
    private String reconNo;

    /** 提交批次号 */
    private String batchId;

    /** SFTP 文件路径 */
    private String fileUrl;

    /** 文件名 */
    private String fileName;

    /** 总记录数 */
    private Integer totalCount;

    /** 提交状态: 0=待处理 1=解析成功 2=解析失败 */
    private Integer submitStatus;
}
