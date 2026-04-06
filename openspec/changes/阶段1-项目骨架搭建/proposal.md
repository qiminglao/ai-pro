# 提案：项目骨架搭建

## 背景

项目当前是空仓库，需要搭建 Maven 多模块项目骨架、数据库表结构和基础持久层代码，为后续业务功能开发奠定基础。

## 目标

1. 初始化 Maven 多模块项目：父 POM + chnl-common + chnl-service
2. 配置 Spring Boot 2.x 核心依赖（PostgreSQL, MyBatis-Plus, Redis, RabbitMQ, Nacos, XXLJob）
3. 编写 PostgreSQL DDL 脚本（7 张表）
4. 生成 MyBatis-Plus Entity + Mapper
5. 编写 application.yml 基础配置

## 影响

- 这是 greenfield 项目，无已有代码影响
- 建立依赖管理和版本锁定的基准
- 后续所有业务代码将基于此骨架开发
