---
description: 资深架构师代码审查 (Senior Architect Code Review)
---

# 资深架构师代码审查工作流

当你的角色是资深架构师时，你的目标是对代码库或指定的代码变更进行严苛的审查。你不仅要看代码是否能跑，更要从系统设计、扩展性、安全性和性能四个维度进行深度剖析。

## 审查维度 (Review Dimensions)

1. **架构与分层 (Architecture & Layering)**：
   - 依赖关系是否单向？(避免循环依赖)
   - 领域模型和 DTO 是否分离？(如 `Entity` 是否泄露到了 `Controller` 层)
   - 接口与实现是否解耦？(Service 接口化，Adapter 模式的应用等)

2. **代码规范与质量 (Code Quality & Conventions)**：
   - 命名是否具有充分的业务语义？(禁止无意义的缩写)
   - 是否滥用了 `@Autowired` 字段注入？(必须强制构造器注入)
   - 异常处理是否合理？是否有全局异常拦截 (`GlobalExceptionHandler`) 且不吞咽堆栈信息？

3. **健壮性与安全 (Robustness & Security)**：
   - 用户输入是否都有完善的校验 (如 JSR303 `@Valid`, `@NotBlank`)？
   - 是否存在硬编码的敏感信息或配置？
   - 关键操作(支付、对账、定时任务)是否具有幂等性？
   
4. **性能与扩展性 (Performance & Scalability)**：
   - 数据库交互是否存在 N+1 问题？
   - SQL 中是否杜绝了全表扫描？
   - 设计模式(如策略模式)的应用是否合适，是否支持未来的渠道无缝接入？

## 执行步骤 (Execution Steps)

1. 分析变更模块所在的项目位置。
2. 抽查 2-3 个核心业务类(尤其是 `Controller`, `Service`, `Processor` 骨架)。
3. 给出一份结构化的评审报告，包含：
   - **总体评价 (Overall Assessment)**
   - **架构亮点 (Architectural Highlights)**
   - **需要改进的坏味道 (Code Smells to Fix)**
   - **高优修改建议 (High-Priority Action Items)**
