# 任务清单：定时调度、运维管控与单元测试 (Phase 4 & 5)

## 1. 运维控制层与 DTO (`chnl-common`, `chnl-service`)
- [x] 1.1 `ManualWriteOffRequest` / `OfflinePaymentRequest` / `FixStateRequest` 等运维 DTO
- [x] 1.2 `ReconAdminController` 对外暴露 Web API

## 2. 定时调度配置 (`chnl-service`)
- [x] 2.1 `XxlJobConfig` 启用
- [x] 2.2 `ReconJobHandler` (拦截 `insurerInitReconJob` 进行分配)

## 3. 单元测试防腐墙 (`chnl-service`)
- [x] 3.1 `ReconTaskServiceTest` (覆盖状态机更新异常/成功流转)
- [x] 3.2 `ReconProcessorRegistryTest` (覆盖容器路由成功/失败场景)
- [x] 3.3 `TongchengChannelAdapterTest` (覆盖特化模型的结构转化逻辑)
