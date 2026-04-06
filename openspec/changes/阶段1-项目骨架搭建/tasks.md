# 任务清单：项目骨架搭建

## 1. Maven 多模块初始化
- [x] 1.1 创建父 POM（依赖管理 + 版本锁定）
- [x] 1.2 创建 chnl-common 子模块
- [x] 1.3 创建 chnl-service 子模块

## 2. 依赖配置
- [x] 2.1 Spring Boot 2.x + Spring Cloud 依赖
- [x] 2.2 PostgreSQL + MyBatis-Plus 依赖
- [x] 2.3 Redis + RabbitMQ 依赖
- [x] 2.4 Nacos + XXLJob 依赖
- [x] 2.5 Lombok + Test 依赖（JUnit4 + Mockito + PowerMock）

## 3. 数据库
- [x] 3.1 编写 DDL 脚本（7 张表：recon_task, recon_submit, recon_submit_detail, recon_confirm, recon_confirm_detail, recon_payment, recon_audit_log）
- [x] 3.2 创建索引（recon_no, batch_id, recon_date 等高频查询字段）

## 4. 持久层代码
- [x] 4.1 生成 Entity 类（含 Lombok @Data）
- [x] 4.2 生成 Mapper 接口（继承 BaseMapper）
- [x] 4.3 MyBatis-Plus 配置（分页插件、审计字段自动填充）

## 5. 配置文件
- [x] 5.1 application.yml（数据源、MyBatis-Plus、Redis、RabbitMQ）
- [x] 5.2 application-dev.yml（开发环境配置）
- [x] 5.3 Nacos 配置中心接入
- [x] 5.4 启动类 Application.java

## 6. 验证
- [x] 6.1 `mvn clean compile` 编译通过
- [x] 6.2 `mvn test` 运行通过
