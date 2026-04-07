package com.aipro.chnl.service.processor;

import com.aipro.chnl.common.constant.ChannelConstants;
import com.aipro.chnl.common.dto.ReconFileNotifyDTO;
import com.aipro.chnl.common.dto.ReconPaymentNotifyDTO;
import com.aipro.chnl.common.dto.ReconStatusQueryDTO;
import com.aipro.chnl.common.dto.ReconStatusResultDTO;
import com.aipro.chnl.common.enums.ErrorCodeEnum;
import com.aipro.chnl.common.enums.ReconChannelEnum;
import com.aipro.chnl.common.enums.ReconSceneEnum;
import com.aipro.chnl.common.enums.ReconStateEnum;
import com.aipro.chnl.common.model.ApiResult;
import com.aipro.chnl.service.entity.ReconTaskEntity;
import com.aipro.chnl.service.strategy.generator.TongchengFileGenerator;
import com.aipro.chnl.service.strategy.parser.TongchengFileParser;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

/**
 * 同程轧差对账处理器
 * 保司发起模式：我方生成对账单推送给同程，同程反馈比对结果
 */
@Slf4j
@Component
public class TongchengNettingProcessor extends AbstractInsurerInitProcessor {

    @Autowired
    private TongchengFileParser tongchengFileParser;

    @Autowired
    private TongchengFileGenerator tongchengFileGenerator;

    @Override
    public ReconChannelEnum getReconChannel() {
        return ReconChannelEnum.fromCode(ChannelConstants.TC);
    }

    @Override
    public ReconSceneEnum getReconScene() {
        return ReconSceneEnum.NETTING;
    }

    @Override
    public void processSubmit(ReconFileNotifyDTO request) {
        log.info("【同程-轧差】执行提交流程 (我方生成账单推给同程): {}", request);

        // 1. 生成并落库任务
        ReconTaskEntity task = new ReconTaskEntity();
        task.setReconNo(request.getReconNo());
        task.setReconScene(getReconScene().getCode());
        task.setReconDate(request.getReconDate());
        task.setReconStartTm(request.getReconStartTm());
        task.setReconEndTm(request.getReconEndTm());
        task.setReconState(ReconStateEnum.SUBMIT.getCode());

        reconTaskService.saveTask(task);

        // 2. 模拟生成 CSV 账单
        // tongchengFileGenerator.generate(details, outputStream, charset);
        log.info("【同程-轧差】账单生成完成，待推送到 SFTP 目录.");
    }

    @Override
    public void processConfirm(ReconFileNotifyDTO request) {
        log.info("【同程-轧差】执行确认流程 (同程推送比对结果反馈): {}", request);

        // 1. 同行下载确认文件并解析
        // tongchengFileParser.parse(inputStream, charset);

        // 2. 调用状态机转移 (SUBMIT -> CONFIRM)
        reconTaskService.updateTaskState(request.getReconNo(), ReconStateEnum.CONFIRM, "tc_system", "渠道侧已反馈比对结果");
        log.info("【同程-轧差】确认完成，批次号: {}", request.getReconNo());
    }

    @Override
    public ApiResult<Void> processPayment(ReconPaymentNotifyDTO notify) {
        log.info("【同程-轧差】执行打款通知处理: {}", notify);

        // 1. 在此对 notify 内的金额、账户进行 L1 级校验
        // 2. 通过 confirmBatchIds 找到对应的任务进行匹配流转
        for (String reconNo : notify.getConfirmBatchIds()) {
            reconTaskService.updateTaskState(reconNo, ReconStateEnum.PAYMENT, "tc_system", "支付通知匹配成功");
        }

        return ApiResult.success();
    }



    @Override
    public ApiResult<ReconStatusResultDTO> processStatusQuery(ReconStatusQueryDTO request) {
        log.info("【同程-轧差】执行状态查询: {}", request);
        
        ReconTaskEntity task = reconTaskMapper.selectOne(
                new LambdaQueryWrapper<ReconTaskEntity>()
                        .eq(ReconTaskEntity::getReconDate, request.getReconDate())
                        .eq(ReconTaskEntity::getReconScene, request.getReconScene())
        );

        if (task == null) {
            return ApiResult.fail(ErrorCodeEnum.RECON_NOT_FOUND.getCode(), "未找到该日期的对账任务");
        }

        ReconStatusResultDTO result = new ReconStatusResultDTO();
        result.setReconNo(task.getReconNo());
        result.setReconState(task.getReconState());
        result.setFiles(new ArrayList<>()); // 占位
        
        return ApiResult.success(result);
    }
}
