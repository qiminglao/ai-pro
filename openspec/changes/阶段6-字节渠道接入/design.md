# 字节渠道特化设计 (Byte Channel Design)

## 1. 核心流程 (Channel Init)

当针对渠道方发起模式，完整交互时序如下：

1. **[字节系统]** 每天产生对账明细，调用我方 `ByteReconController` 暴露的 `/v1/byte/recon/notify` 端点，推送批次号、场景代码和文件下载链接。
2. **[ByteChannelAdapter]** 实现 `ChannelRequestAdapter`。将 `ByteFileNotifyRequest` 映射为标准的 `ReconFileNotifyDTO`，并路由给 Registry。
3. **[ReconProcessorRegistry]** 根据渠道代码 `byte` 和场景代码定位到 `ByteNettingProcessor`。
4. **[ByteNettingProcessor]**
   - 记录 `submit` 环节。
   - 异步拉取 `fileUrl` 中的账单数据。
   - 执行轧差比对，生成结果。

## 2. API 模型定义

位于 `chnl-common/src/main/java/com/aipro/chnl/common/dto/bytedance/`：
- `ByteFileNotifyRequest`：
  - `batchNo` (String) - 批次号/对账日期标识 (yyyyMMdd)
  - `sceneCode` (String) - 对账场景 (premium/surrender/netting)
  - `fileUrl` (String) - 字节侧提供的账单数据下载链接

## 3. 接口规范

- `POST /v1/byte/recon/notify`: 接收提交通知。返回 `ApiResult<Void>`。
- `GET /v1/byte/recon/status`: 进度状态查询。返回 `ApiResult<ReconStatusResultDTO>`。

## 4. 交互时序

```mermaid
sequenceDiagram
    participant Byte as 字节系统
    participant C as ByteReconController
    participant A as ByteChannelAdapter
    participant P as ByteNettingProcessor
    
    Byte->>C: POST /v1/byte/recon/notify (batchNo, fileUrl...)
    C->>A: convertToNotifyDTO(request)
    A-->>C: ReconFileNotifyDTO
    C->>A: handleFileNotify(dto)
    A->>P: processSubmit(dto)
    P-->>C: 成功回执
    C-->>Byte: ApiResult.success()
```

### 4.1 状态查询
```mermaid
sequenceDiagram
    participant Byte as 字节系统
    participant C as ByteReconController
    participant A as ByteChannelAdapter
    participant P as ByteNettingProcessor
    
    Byte->>C: GET /v1/byte/recon/status?chlCode=byte...
    C->>A: handleStatusQuery(queryDTO)
    A->>P: processStatusQuery(queryDTO)
    P-->>C: ReconStatusResultDTO
    C-->>Byte: ApiResult.success(data)
```
