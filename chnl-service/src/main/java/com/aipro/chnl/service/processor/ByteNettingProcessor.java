package com.aipro.chnl.service.processor;

import com.aipro.chnl.common.constant.ChannelConstants;
import com.aipro.chnl.common.dto.ReconFileNotifyDTO;
import com.aipro.chnl.common.dto.ReconPaymentNotifyDTO;
import com.aipro.chnl.common.dto.ReconStatusResultDTO;
import com.aipro.chnl.common.enums.ErrorCodeEnum;
import com.aipro.chnl.common.enums.ReconChannelEnum;
import com.aipro.chnl.common.enums.ReconSceneEnum;
import com.aipro.chnl.common.enums.ReconStateEnum;
import com.aipro.chnl.common.exception.BizException;
import com.aipro.chnl.common.model.ApiResult;
import com.aipro.chnl.service.entity.ReconTaskEntity;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 字节跳动轧差对账处理器
 * 渠道发起模式：字节侧推送文件链接，我方拉取解析并执行轧差
 */
@Slf4j
@Component
public class ByteNettingProcessor extends AbstractChannelInitProcessor {

    @Override
    public ReconChannelEnum getReconChannel() {
        return ReconChannelEnum.fromCode(ChannelConstants.BYTE);
    }

    @Override
    public ReconSceneEnum getReconScene() {
        return ReconSceneEnum.NETTING;
    }

    @Override
    public void processSubmit(ReconFileNotifyDTO request) {
        log.info("【字节跳动-轧差】开始处理渠道发起的提交通知: {}", request);

        // 1. 业务逻辑下沉：解析并校验 batchNo (yyyyMMdd)
        String batchNo = request.getReconDate();
        if (batchNo == null || batchNo.length() != 8) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID.getCode(), "批次号格式需为yyyyMMdd: " + batchNo);
        }

        // 2. 推导账期
        LocalDateTime start;
        try {
            start = LocalDateTime.parse(batchNo + "000000", DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        } catch (Exception e) {
            throw new BizException(ErrorCodeEnum.PARAM_INVALID.getCode(), "无效的对账日期格式: " + batchNo);
        }
        LocalDateTime end = start.plusDays(1).minusSeconds(1);

        // 3. 初始创建对账任务
        ReconTaskEntity task = new ReconTaskEntity();
        task.setReconNo(request.getReconNo());
        task.setReconScene(getReconScene().getCode());
        task.setReconDate(batchNo);
        task.setReconStartTm(start);
        task.setReconEndTm(end);
        task.setReconState(ReconStateEnum.SUBMIT.getCode());

        reconTaskService.saveTask(task);

        // 4. 异步触发流程 (Mock)
        log.info("【字节跳动-轧差】任务已持久化，开始异步拉取文件: {}", request.getFiles().get(0).getFilePath());
        // TODO: 调用异步下载与解析服务
    }

    @Override
    public void processConfirm(ReconFileNotifyDTO request) {
        log.info("【字节跳动-轧差】执行确认流程 (保司主动比对生成结果并推送): {}", request);
        // 渠道发起模式下，Submit 后系统异步执行比对，完成后会自动流转到 Confirm 或完成状态
    }

    @Override
    public ApiResult<Void> processPayment(ReconPaymentNotifyDTO notify) {
        log.info("【字节跳动-轧差】执行打款流程: {}", notify);
        // TODO: 真正的支付到账匹配逻辑
        return ApiResult.success();
    }



    @Override
    public ApiResult<ReconStatusResultDTO> processStatusQuery(com.aipro.chnl.common.dto.ReconStatusQueryDTO request) {
        log.info("【字节跳动-轧差】执行状态查询: {}", request);
        
        ReconTaskEntity task = reconTaskMapper.selectOne(
                new LambdaQueryWrapper<ReconTaskEntity>()
                        .eq(ReconTaskEntity::getReconNo, ChannelConstants.BYTE.toUpperCase() + "-" + request.getReconDate())
                        .eq(ReconTaskEntity::getReconScene, request.getReconScene())
        );

        if (task == null) {
            return ApiResult.fail(ErrorCodeEnum.RECON_NOT_FOUND.getCode(), "未找到对应的对账任务");
        }

        ReconStatusResultDTO result = new ReconStatusResultDTO();
        result.setReconNo(task.getReconNo());
        result.setReconState(task.getReconState());
        
        // 此处不再 mock 文件列表，后续应从 recon_confirm/submit 表中聚合
        result.setFiles(new ArrayList<>());
        
        return ApiResult.success(result);
    }
}
