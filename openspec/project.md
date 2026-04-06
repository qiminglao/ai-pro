# 项目上下文

## 概述

渠道对账结算系统（Channel Reconciliation & Settlement System），用于保险机构（保司）与中介渠道之间因代收保费产生的定期批量对账结算。

## 技术栈（精确版本）

| 技术 | 版本 | 用途 |
|------|------|------|
| Java | 1.8 | 运行时，不使用 Java 9+ 语法 |
| Spring Boot | 2.7.x | 核心框架 |
| Spring Cloud | 2021.0.x | 微服务 |
| Maven | 3.x | 构建工具 |
| PostgreSQL | 13+ | 主数据库 |
| MyBatis-Plus | 3.5.x | ORM |
| Redis | 6+ | 缓存 |
| RabbitMQ | 3.x | 消息队列（预留） |
| Nacos | 2.x | 服务发现 + 配置中心 |
| XXLJob | 2.4.x | 分布式任务调度 |
| JSch | 0.1.55 | SFTP 客户端 |
| Lombok | 1.18.x | 样板代码简化 |
| JUnit | 4.x | 单元测试 |
| Mockito | 3.x | Mock 框架 |
| PowerMock | 2.x | 静态方法 Mock |

## 模块结构

```
aipro/
├── pom.xml              # 父 POM（dependencyManagement 统一版本，子模块不声明 version）
├── chnl-common/         # 通用模块（枚举、异常、DTO、工具类、统一响应）
│   └── pom.xml          # 依赖：lombok, spring-webmvc(provided), validation-api, jackson-annotations
└── chnl-service/        # 业务实现
    └── pom.xml          # 依赖：chnl-common, spring-boot-starter-web, mybatis-plus, postgresql, redis, nacos, xxl-job, jsch
```

模块依赖关系（单向）：`chnl-service → chnl-common`

## GroupId / ArtifactId

| 模块 | groupId | artifactId |
|------|---------|------------|
| 父 POM | com.aipro | aipro |
| 通用模块 | com.aipro | chnl-common |
| 服务模块 | com.aipro | chnl-service |

## 基础包名

- `com.aipro.chnl.common` — chnl-common 模块（枚举、异常、DTO、模型）
- `com.aipro.chnl.service` — chnl-service 模块（业务逻辑）

## 架构模式

| 模式 | 用途 | 关键类 |
|------|------|--------|
| Template Method | 对账生命周期骨架 | AbstractReconProcessor |
| Strategy | 渠道差异化逻辑隔离 | ReconFileParser, PolicyQueryStrategy |
| Adapter | 渠道报文格式转换 | ChannelRequestAdapter |
| Factory + Registry | 渠道路由 | ReconProcessorRegistry |

## 编码规范

### 命名规范

| 类型 | 规范 | 示例 |
|------|------|------|
| Controller | `Xxx + ReconController` | `TongchengReconController` |
| Service 接口 | `Xxx + Service` | `ReconTaskService` |
| Service 实现 | `Xxx + ServiceImpl` | `ReconTaskServiceImpl` |
| Entity | `Xxx + Entity` | `ReconTaskEntity` |
| Mapper | `Xxx + Mapper` | `ReconTaskMapper` |
| DTO | `Xxx + DTO` / `Xxx + Request` | `ReconFileNotifyDTO` |
| Enum | `Xxx + Enum` | `ReconSceneEnum` |
| 测试类 | `Xxx + Test` | `ReconTaskServiceTest` |

### 代码风格

- Lombok：@Data, @Builder, @Slf4j, @AllArgsConstructor, @NoArgsConstructor
- Controller：@RestController + @RequestMapping
- Service：接口与实现分离
- 依赖注入：构造器注入（@AllArgsConstructor 或显式构造器），禁止 @Autowired 字段注入
- 文件编码：UTF-8
- 禁止硬编码敏感信息（密码、Token）
- 禁止 SQL 拼接，必须参数化查询
- 用户输入：@Valid + @NotBlank / @NotNull / @Pattern 校验

### Entity 公共字段

所有 Entity 继承 `BaseEntity`：

```java
@Data
public abstract class BaseEntity {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTm;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTm;

    @TableLogic
    private Integer isDeleted;
}
```

> 例外：`ReconAuditLogEntity` 不继承 `BaseEntity`，因为审计日志无 `update_tm` 和 `is_deleted`。

## 测试

- 框架：JUnit 4 + Mockito + PowerMock
- 核心业务逻辑覆盖率 ≥ 80%
- Controller 层：@SpringBootTest + MockMvc
- 测试类命名：`XxxServiceTest` / `XxxControllerTest`
- `mvn test` 一键执行全部测试

## Git 约定

- Branch: `feature/xxx`, `bugfix/xxx`, `hotfix/xxx`
- Commit: Conventional Commits
  - `feat:` 新功能
  - `fix:` 修复 bug
  - `docs:` 文档更新
  - `refactor:` 代码重构
  - `test:` 测试相关
