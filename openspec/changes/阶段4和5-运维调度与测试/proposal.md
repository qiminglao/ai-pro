# Proposal: Phase 4 & 5 (定时调度、运维管控与单元测试)

## Why
目前系统已经具备了核心骨架（Phase 2）以及实际的渠道同程示例（Phase 3）。为达到上线生产标准，我们需要提供分布式定时任务调度（用以驱动保司发起模式产生账单）、运维干预控制大盘（用以修复异常状态或处理线下业务），以及最重要的代码防腐墙。

## What
本阶段涉及三个模块的开发收尾：
1. **admin-ops**: 根据 `specs/admin-ops/spec.md` 创建供前端面板直接调用的 Controller 和 DTO 文件。整合至底层 `ReconAdminService`。
2. **scheduler**: 接入 `xxl-job-core`，基于 Spring Context 通过 `ReconJobHandler` 处理 `insurerInitReconJob` 调度。
3. **tests**: 针对核心组件（如 `ReconTaskServiceImpl`, `ReconProcessorRegistry`, `TongchengChannelAdapter`）补充 Mockito 单元测试。

## Impact
这些改动完成后，平台即达成了对账流程引擎的最终闭环要求。大模型后续修改可依据 Unit Test 的存活与否判断是否打破了核心校验准则。
