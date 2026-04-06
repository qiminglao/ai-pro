# 任务清单：核心骨架

## 1. DTO 模型构建 (`chnl-common`)
- [x] 1.1 `ReconFileNotifyDTO` (包含内嵌的 FileItem)
- [x] 1.2 `ReconPaymentNotifyDTO`
- [x] 1.3 `ReconStatusQueryDTO`
- [x] 1.4 `ReconStatusResultDTO`

## 2. 核心 Service 构建
- [x] 2.1 `ReconTaskService` + `ReconTaskServiceImpl` (实现状态机更新 `updateTaskState`)
- [x] 2.2 `ReconAuditService` + `ReconAuditServiceImpl`
- [x] 2.3 `ReconAdminService` + `ReconAdminServiceImpl`

## 3. SPI 扩展定义
- [x] 3.1 `ReconFileParser`
- [x] 3.2 `ReconFileGenerator`
- [x] 3.3 `PolicyQueryStrategy`
- [x] 3.4 `ReconcileStrategy` & `DefaultReconcileStrategy`
- [x] 3.5 `PaymentVerifier` & `DefaultPaymentVerifier`
- [x] 3.6 `WriteOffExecutor` & `NoopWriteOffExecutor`
- [x] 3.7 `AlertNotifier` & `LogAlertNotifier`

## 4. 处理器继承体系
- [x] 4.1 `ChannelRequestAdapter`
- [x] 4.2 `AbstractReconProcessor`
- [x] 4.3 `AbstractInsurerInitProcessor`
- [x] 4.4 `AbstractChannelInitProcessor`

## 5. 路由注册表
- [x] 5.1 `ReconProcessorRegistry`
