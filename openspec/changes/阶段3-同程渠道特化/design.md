# 设计：同程渠道特化实现 (Phase 3)

## 1. 架构定位
同程是对账架构中的实际"Channel"验证案例。为了保证整体核心领域逻辑（`Phase 2`）的纯粹性，所有的同程渠道定制代码均隔离在 `adapter` 和独立 `processor` 之下。

## 2. 核心模块与职责

### 2.1 API 契约特化 (`chnl-common`)
同程渠道在 HTTP 回调时拥有独特的报文体，这要求我们不能强迫渠道适应我们通用的 `ReconFileNotifyRequest`。
- `TcConfirmNotifyRequest`: 包含字段如 `billingDate`, `billingStartTime`, `billingEndTime`, `matchFile`, `matchCount` 等。
- `TcPaymentNotifyRequest`: 包含字段如 `payTime`, `serialNumber`, `payAmount` 等。

### 2.2 门面控制及适配 (`chnl-service`)
- `TongchengReconController`: 
  - `POST /v1/tc/recon/confirm`: 接收确认文件通知。
  - `POST /v1/tc/recon/payment`: 接收支付通知。
  - `GET /v1/tc/recon/status`: 进度状态查询。
- `TongchengChannelAdapter`: 实现 `ChannelRequestAdapter`。拦截来自 Controller 的同程实体模型对象，转换为 `ReconFileNotifyDTO` 标准传输给内部系统完成分发。

### 2.3 `Processor` 组件与策略 (`chnl-service`)
- `TongchengNettingProcessor`
  - 继承 `AbstractInsurerInitProcessor`（保司发起模式）。
- `TongchengFileParser` / `TongchengFileGenerator`: 实现 CSV 解析与生成。

## 3. 请求交互时序

```mermaid
sequenceDiagram
    participant Tc as 同程系统
    participant C as TongchengReconController
    participant A as TongchengChannelAdapter
    participant R as ReconProcessorRegistry
    participant P as TongchengNettingProcessor
    
    Tc->>C: POST /v1/tc/recon/xxx (入参特化)
    C->>A: convertToNotifyDTO(TcReq)
    A-->>C: 返回标准 DTO
    C->>A: handleXxxNotify(dto)
    A->>R: getProcessor(chl, scene)
    R-->>A: 返回 TongchengNettingProcessor
    A->>P: processXxx(dto)
    P-->>Tc: (异步或同步返回结果)
    C-->>Tc: ApiResult.success()
```

### 3.1 状态查询时序
```mermaid
sequenceDiagram
    participant Tc as 同程系统
    participant C as TongchengReconController
    participant A as TongchengChannelAdapter
    participant P as TongchengNettingProcessor
    
    Tc->>C: GET /v1/tc/recon/status?chlCode=tc...
    C->>A: handleStatusQuery(queryDTO)
    A->>P: processStatusQuery(queryDTO)
    P-->>C: ReconStatusResultDTO
    C-->>Tc: ApiResult.success(data)
```
