# 设计：项目骨架搭建

## Maven 模块依赖关系

```
chnl-service → chnl-common
```

- `chnl-common`：通用模块，包含枚举、异常、DTO、工具类、统一响应。依赖 Lombok、validation-api、jackson-annotations
- `chnl-service`：业务实现模块，依赖 chnl-common，包含所有运行时依赖（Spring Boot、MyBatis-Plus、Redis 等）

## 版本锁定策略

在父 POM 的 `<dependencyManagement>` 中统一管理版本，子模块不声明 version。

核心版本基准：
- Spring Boot: 2.7.x（2.x 最后一个大版本）
- Spring Cloud: 2021.x
- MyBatis-Plus: 3.5.x
- Nacos: 2.x
- PostgreSQL Driver: 42.x

## Entity 公共字段处理

使用 MyBatis-Plus 的 `MetaObjectHandler` 自动填充 `create_tm` 和 `update_tm`。

`is_deleted` 使用 MyBatis-Plus 逻辑删除注解 `@TableLogic`。

## PostgreSQL ARRAY 类型处理

`recon_payment.confirm_batch_ids` 字段类型为 `varchar[]`，需自定义 MyBatis TypeHandler 处理 Java `List<String>` ↔ PostgreSQL `varchar[]` 的转换。
