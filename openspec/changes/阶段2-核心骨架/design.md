# 设计：核心骨架实施

## 状态机的事务保证

`ReconTaskService.updateTaskState` 的实现必须保证：
1. 更新 `recon_task.recon_state` 和记录 `recon_audit_log` 必须在同一个 Spring `@Transactional` 下。
2. 校验通过 `synchronized` （针对单机）或利用数据库行锁来防止超卖。目前在阶段二中只做基础验证映射：
   `Map<ReconStateEnum, List<ReconStateEnum>> validTransitions = new HashMap<>();`
   如果在库里面读到的 state 到目标 targetState 不在 list 中，则直接 throw `BizException(1005)`。

## DTO 定义约束

- chnl-common 中定义所有 DTO，需要引用 `@Valid`，所以依赖了 `javax.validation:validation-api`。
- 枚举需要转换处理。统一将参数定义为 `String` 类型，然后以 `@Pattern(regexp="submit|confirm")` 为主。

## Processor 与 Registry 加载

利用 Spring 特性：
```java
@Autowired
public ReconProcessorRegistry(List<AbstractReconProcessor> processors) { ... }
```
容器启动时，将所有具体 processor 的 Bean 扫包并注册进 Map。具体 Processor 类上加 `@Component` 注解。
