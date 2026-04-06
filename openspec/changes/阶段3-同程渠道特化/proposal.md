# Proposal: Phase 3 (同程渠道特化实现)

## Background
在完成基础脚手架（Phase 1）与核心领域模型及通用对账引擎（Phase 2）后，我们需要基于真实的渠道场景进行特化实现验证。同程（Tongcheng）渠道是典型的“保司发起+扎差模式”的对账渠道，其账单交互形式、通知回调、文件格式等均具有代表性。

## Objective
本阶段的核心目标是：
1. 分析并落实同程渠道特有的对接协议（API 请求结构和对账文件解析）。
2. 使用在 Phase 2 中提供的 `AbstractReconProcessor` 和策略接口，组装完成 `TongchengNettingProcessor`。
3. 对外暴露特化的回调与处理 API （`/v1/tc/*`）以供渠道进行支付/确认等回调。

## Scope
1. **API 模型特化**：`TcConfirmNotifyRequest`（同程确认通知）、`TcPaymentNotifyRequest`（同程支付通知）。
2. **Adapter 层特化**：使用 `TongchengChannelAdapter` 将通道专属数据翻译为通用 `ReconFileNotifyRequest`。
3. **Controller 层补充**：提供供同程独立访问的回调接口入口。
4. **引擎策略特化**：编写并注册 `TongchengNettingProcessor` (继承基础框架)，以及对应的文件解析与生成策略 (`TongchengFileParser`, `TongchengFileGenerator`)。

## Non-Goals
- 暂不在这一阶段接入真实的外部网络通信或 SFTP 下拉逻辑（仅在本地验证解析与流转）。
- 暂不在这一阶段实现定时任务的自动拉取能力（在 Phase 4/5 规划中完成）。
