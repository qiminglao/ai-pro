# 对账处理器继承体系

## Overview

核心骨架基于模板方法模式（Template Method Pattern），定义对账全生命周期的处理流程。每个渠道通过继承对应基类 + 实现 SPI 接口来接入，无需修改已有代码。

## 包结构

```
com.aipro.chnl.service
├── controller
│   ├── channel                          # 各渠道 Controller
│   │   └── TongchengReconController     # 同程渠道
│   └── admin
│       └── ReconAdminController         # 运维接口
├── adapter
│   ├── ChannelRequestAdapter            # 适配器接口
│   └── impl
│       └── TongchengRequestAdapter      # 同程适配器
├── processor
│   ├── AbstractReconProcessor           # 顶层抽象基类
│   ├── AbstractInsurerInitProcessor     # 保司发起基类
│   ├── AbstractChannelInitProcessor     # 渠道发起基类
│   └── impl
│       └── TongchengInsurerProcessor    # 同程渠道处理器
├── strategy
│   ├── parser
│   │   ├── ReconFileParser              # CSV 解析接口
│   │   └── impl
│   │       └── TongchengFileParser
│   ├── generator
│   │   ├── ReconFileGenerator           # CSV 生成接口
│   │   └── impl
│   │       └── TongchengFileGenerator
│   ├── query
│   │   ├── PolicyQueryStrategy          # 投退保清单查询接口
│   │   └── impl
│   │       └── TongchengPolicyQuery
│   ├── reconcile
│   │   ├── ReconcileStrategy            # 保司对账逻辑接口
│   │   └── impl
│   │       └── DefaultReconcileStrategy
│   ├── payment
│   │   ├── PaymentVerifier              # 打款校验接口
│   │   └── impl
│   │       └── DefaultPaymentVerifier   # 默认信任金额
│   ├── writeOff
│   │   ├── WriteOffExecutor             # 核销执行接口
│   │   └── impl
│   │       └── NoopWriteOffExecutor     # 空实现
│   └── alert
│       ├── AlertNotifier                # 告警通知接口
│       └── impl
│           └── LogAlertNotifier         # 日志告警
├── registry
│   └── ReconProcessorRegistry          # 路由注册表
├── service
│   ├── ReconTaskService                # 任务管理
│   ├── ReconAuditService               # 审计日志
│   └── ReconAdminService               # 运维操作
├── sftp
│   └── SftpClient                      # SFTP 封装
├── entity                              # MyBatis-Plus Entity
├── mapper                              # MyBatis-Plus Mapper
└── job                                 # XXLJob 定时任务
    └── ReconTaskCreateJob              # 定时创建对账任务

com.aipro.chnl.common
├── dto                                 # 通用内部 DTO
│   ├── ReconFileNotifyDTO
│   ├── ReconPaymentNotifyDTO
│   ├── ReconStatusQueryDTO
│   ├── ReconStatusResultDTO
│   ├── tc/                             # 同程渠道专用 DTO
│   │   ├── TcConfirmNotifyRequest
│   │   └── TcPaymentNotifyRequest
│   └── bytedance/                      # 字节渠道专用 DTO
│       └── ByteFileNotifyRequest
├── enums                               # 业务枚举
│   ├── ReconSceneEnum
│   ├── ReconStateEnum
│   ├── ReconModeEnum
│   ├── NotifyTypeEnum
│   ├── SubmitStatusEnum
│   ├── ConfirmStatusEnum
│   ├── PaymentStatusEnum
│   ├── WriteOffStatusEnum
│   ├── VerifyStatusEnum
│   ├── PaymentSourceEnum
│   └── AuditActionEnum
├── exception
│   ├── BizException                    # 业务异常
│   └── GlobalExceptionHandler          # @RestControllerAdvice
├── model
│   └── ApiResult                       # 统一响应
└── util
    ├── CsvUtil                         # CSV 工具
    └── ReconNoGenerator                # 对账编号生成器
```

## 继承体系详细设计

### AbstractReconProcessor

```java
@Slf4j
public abstract class AbstractReconProcessor {

    @Autowired
    protected ReconTaskService reconTaskService;

    @Autowired
    protected ReconTaskMapper reconTaskMapper;

    @Autowired
    protected ReconWriteOffProducer reconWriteOffProducer;

    /**
     * 获取支持的渠道
     */
    public abstract ReconChannelEnum getReconChannel();

    /**
     * 获取对账场景
     */
    public abstract ReconSceneEnum getReconScene();

    /**
     * 获取对账模式（保司发起 / 渠道发起）
     */
    public abstract ReconModeEnum getReconMode();

    /**
     * 执行提交流程 (对应 submit 阶段)
     * 对于保司发起：保司主动生成账单推给保代
     * 对于渠道发起：接收渠道传来的账单并落库解析
     */
    public abstract void processSubmit(ReconFileNotifyDTO request);

    /**
     * 执行确认流程 (对应 confirm 阶段)
     * 对于保司发起：接收渠道的确认结果，解析落库
     * 对于渠道发起：保司主动比对并生成结果文件，推给渠道或落库
     */
    public abstract void processConfirm(ReconFileNotifyDTO request);

    /**
     * 处理支付流程 (对应 payment 阶段)
     */
    public abstract ApiResult<Void> processPayment(ReconPaymentNotifyDTO notify);

    /**
     * 处理核销流程 (对应 writeOff 阶段)
     * 默认实现：向 MQ 投递异步消息
     */
    public void processWriteOff(String reconNo) {
        log.info("【对账处理器】发起异步核销: reconNo={}", reconNo);
        ReconWriteOffMessage message =
            ReconWriteOffMessage.builder()
                .reconNo(reconNo)
                .chlCode(getReconChannel().getCode())
                .reconScene(getReconScene().getCode())
                .operator("system")
                .remark("系统触发核销逻辑")
                .build();
        reconWriteOffProducer.sendWriteOffMessage(message);
    }

    /**
     * 处理状态查询流程
     */
    public abstract ApiResult<ReconStatusResultDTO> processStatusQuery(ReconStatusQueryDTO request);
}
```

### AbstractInsurerInitProcessor（保司发起）

```java
@Slf4j
public abstract class AbstractInsurerInitProcessor extends AbstractReconProcessor {

    @Override
    public ReconModeEnum getReconMode() {
        return ReconModeEnum.INSURER_INIT;
    }

    // 后续在第三阶段完善具体的生命周期调度骨架：
    // 如 processSubmit 中如何生成账单并推送给渠道的通用逻辑。

    /**
     * 查询投退保清单 — 每个渠道必须覆写
     * 一个渠道可能对应多个 chl_code，查询逻辑在此方法中指定
     */
    protected abstract List<ReconSubmitDetailEntity> queryPolicyList(
        String reconDate, LocalDateTime startTm, LocalDateTime endTm);

    /** 获取当前渠道的文件解析器 */
    protected abstract ReconFileParser getFileParser();

    /** 获取当前渠道的文件生成器 */
    protected abstract ReconFileGenerator getFileGenerator();
}
```

### AbstractChannelInitProcessor（渠道发起）

```java
@Slf4j
public abstract class AbstractChannelInitProcessor extends AbstractReconProcessor {

    @Override
    public ReconModeEnum getReconMode() {
        return ReconModeEnum.CHANNEL_INIT;
    }

    // 后续完善具体的生命周期调度骨架：
    // 如 processSubmit 中如何接收并解析渠道文件。
}
```
        // 渠道发起模式：接收的是渠道方的提交通知 (notifyType=submit)
        // 1. 校验 notifyType == "submit"
        // 2. 创建 recon_task (reconNo 从 dto 获取)
        // 3. 通过 SFTP 或 HTTP 下载提交文件
        // 4. 调用 getFileParser().parse() 解析
        // 5. 写入 recon_submit + recon_submit_detail
        // 6. 调用 doReconcile() 进行比对
        // 7. 生成确认文件并上传 SFTP
        // 8. 写入 recon_confirm + recon_confirm_detail
    }

    /**
     * 保司对账逻辑 — 可覆写
     * 默认实现：逐条对比 submit_detail 与保司内部数据
     */
    protected abstract void doReconcile(String reconNo, String batchId);

    protected abstract ReconFileParser getFileParser();
    protected abstract ReconFileGenerator getFileGenerator();
}
```

## SPI 扩展接口定义

### ReconFileParser

```java
public interface ReconFileParser {

    /**
     * 解析 CSV 文件内容为标准明细模型列表
     * @param inputStream 文件输入流
     * @param charset 编码（默认 UTF-8）
     * @return 解析后的明细列表
     * @throws BizException 解析失败时抛出
     */
    List<ReconSubmitDetailEntity> parse(InputStream inputStream, Charset charset);

    /** 该解析器支持的分隔符，默认逗号 */
    default char delimiter() { return ','; }

    /** 文件是否有表头行，默认 true */
    default boolean hasHeader() { return true; }

    /** 表头列名列表（用于校验文件格式） */
    List<String> expectedHeaders();
}
```

### ReconFileGenerator

```java
public interface ReconFileGenerator {

    /**
     * 将标准明细列表生成为 CSV 文件内容
     * @param details 明细数据
     * @param outputStream 输出流
     * @param charset 编码（默认 UTF-8）
     */
    void generate(List<?> details, OutputStream outputStream, Charset charset);

    default char delimiter() { return ','; }

    /** CSV 表头列名列表 */
    List<String> headers();
}
```

### PolicyQueryStrategy

```java
public interface PolicyQueryStrategy {

    /**
     * 查询指定账期内的投退保清单
     * @param chlCodes 渠道编码列表（一个逻辑渠道可能包含多个编码）
     * @param startTm 账期开始(含)
     * @param endTm 账期结束(不含)
     * @return 投退保明细列表
     */
    List<ReconSubmitDetailEntity> query(List<String> chlCodes,
                                         LocalDateTime startTm,
                                         LocalDateTime endTm);
}
```

### ReconcileStrategy

```java
public interface ReconcileStrategy {

    /**
     * 对比保代提交数据与保司内部数据
     * @param submitDetails 保代提交的明细列表
     * @return 确认结果列表（含 confirm_status）
     */
    List<ReconConfirmDetailEntity> reconcile(List<ReconSubmitDetailEntity> submitDetails);
}
```

### PaymentVerifier

```java
public interface PaymentVerifier {

    /**
     * 校验打款金额
     * @param payAmount 保代声称的打款金额
     * @param confirmBatchIds 关联的确认批次号
     * @return true=校验通过, false=校验不通过
     */
    boolean verify(BigDecimal payAmount, List<String> confirmBatchIds);
}
```

### WriteOffExecutor

```java
public interface WriteOffExecutor {

    /**
     * 执行核销
     * @param reconNo 对账编号
     * @param confirmBatchId 确认批次号
     */
    void execute(String reconNo, String confirmBatchId);
}
```

### AlertNotifier

```java
public interface AlertNotifier {

    /**
     * 发送告警通知
     * @param reconNo 对账编号
     * @param batchId 批次号
     * @param message 告警内容
     */
    void notify(String reconNo, String batchId, String message);
}
```

## 路由注册表

```java
@Component
public class ReconProcessorRegistry {

    private final Map<String, AbstractReconProcessor> processorMap;

    /**
     * 构造时自动扫描所有 AbstractReconProcessor 的 Spring Bean，
     * 根据每个 Processor 的 supportedChlCodes() 返回值建立映射。
     */
    @Autowired
    public ReconProcessorRegistry(List<AbstractReconProcessor> processors) {
        this.processorMap = new HashMap<>();
        for (AbstractReconProcessor processor : processors) {
            for (String chlCode : processor.supportedChlCodes()) {
                processorMap.put(chlCode, processor);
            }
        }
    }

    /**
     * 根据渠道编码获取对应 Processor
     * @throws BizException(1002) 如果渠道编码不存在
     */
    public AbstractReconProcessor getProcessor(String chlCode) {
        AbstractReconProcessor processor = processorMap.get(chlCode);
        if (processor == null) {
            throw new BizException("1002", "渠道编码不存在: " + chlCode);
        }
        return processor;
    }
}
```

## CSV 文件规范

| 属性 | 规范 |
|------|------|
| 编码 | UTF-8（无 BOM） |
| 分隔符 | 默认逗号，可通过 `ReconFileParser.delimiter()` 自定义 |
| 表头 | 固定表头行，通过 `ReconFileParser.expectedHeaders()` 定义 |
| 空文件 | 当天无投退保数据时，仍上传仅有表头行的文件 |
| 换行符 | `\n`（Unix 风格） |
| 引号 | 字段内容含分隔符或换行符时使用双引号包裹 |

## SFTP 配置

每个渠道的 SFTP 连接信息独立配置（可代码配置或数据库配置）：

```java
@Data
public class SftpConfig {
    private String host;
    private int port;           // 默认 22
    private String username;
    private String password;    // 加密存储
    private String basePath;    // SFTP 基础路径
}
```

`SftpClient` 提供以下方法：

```java
public class SftpClient {
    /** 上传文件 */
    void upload(SftpConfig config, String remotePath, InputStream inputStream);

    /** 下载文件 */
    InputStream download(SftpConfig config, String remotePath);

    /** 检查文件是否存在 */
    boolean exists(SftpConfig config, String remotePath);
}
```
