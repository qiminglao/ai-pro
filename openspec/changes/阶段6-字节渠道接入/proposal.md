# 字节渠道接入与渠道发起模式实现

## 1. 背景

目前系统已经实现了"保司发起模式"（如：同程渠道），这适用于保司掌握最终数据且主动推送给对方的场景。
为了支持更多样化的渠道生态，现需接入**字节（Byte）渠道**。该渠道要求采用 **渠道发起模式 (Channel Init)**：即渠道方定期生成账单并主动推送至我方系统，我方系统被动接收并在接收后触发解析和轧差。

## 2. 目标

1. 补充 `AbstractChannelInitProcessor` 骨架细节，实现被动接收文件的生命周期流转。
2. 实现 `byte`（字节）渠道特化的 Adapter 与 Processor。
3. 对外提供字节对账的数据接收回调端点 `ByteReconController`。

## 3. 设计约定

- **渠道标识**: `byte`
- **对账模式**: 渠道发起（Channel Init）
- **数据传递方式**: 字节渠道推送文件下载链接 (File URL)，我方异步拉取并解析
- **路由标识**: 需通过 Adapter 中的 `sceneCode` 字段标识对账场景（premium, surrender, netting 等）

## 4. 依赖模块

所有 DTO 统一在 `chnl-common` 模块中定义。
