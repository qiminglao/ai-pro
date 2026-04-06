# Proposal: 核心骨架（Core Framework）实施

## Why

阶段 1 已经搭建好了数据库操作基础。现在需要实现整个系统的中枢神经。我们需要落实 OpenSpec 中定义的基于模板方法模式的系统能力，它是渠道扩展的"发动机"。

## What

本阶段实施：
1. **API DTOs** (`ReconFileNotifyDTO` 等)
2. **基础 Service 服务层** (`ReconTaskService` 提供核心状态机变更能力并记录审计日志)
3. **SPI 协议定义** (`ReconFileParser`, `ReconcileStrategy` 等) 以及一些基础默认实现（例如 `LogAlertNotifier`）
4. **AbstractReconProcessor 及子类** (保司与保代两个抽象派生类)，完成核心阶段的骨架方法拼装。
5. **ReconProcessorRegistry** (基于 Spring `ApplicationContext` 的工厂路由机制)

## Impact

- 高度抽象了整个业务流程，之后新增渠道（第三阶段及以后）只需要填塞具体实现。
- 引入了状态机及 SPI 规范机制，强制约束了业务流转和设计规范。
