# 任务清单：同程渠道特化实现 (Phase 3)

## 1. 定制 API 请求模型 (`chnl-common`)
- [x] 1.1 `TcConfirmNotifyRequest`
- [x] 1.2 `TcPaymentNotifyRequest`

## 2. API 与 Adapter 构建 (`chnl-service`)
- [x] 2.1 `TongchengChannelAdapter` (适配通用请求)
- [x] 2.2 `TongchengReconController` (暴露 `/v1/tc` 回调接口)

## 3. 专属 Processor 及策略 (`chnl-service`)
- [x] 3.1 `TongchengFileParser` (解析同程格式 CSV 的骨架)
- [x] 3.2 `TongchengFileGenerator` (生成同程格式 CSV 的骨架)
- [x] 3.3 `TongchengNettingProcessor` (继承并填充通用保司发起架构)
