# 提案：枚举重构 - 渠道、场景、模式方法返回枚举类型

## 背景

当前 `AbstractReconProcessor` 及其子类中，`getChannelCode()`、`getReconScene()` 和 `getReconMode()` 方法返回字符串类型。这种设计存在以下问题：

1. **类型不安全**：字符串容易拼写错误，编译期无法发现
2. **可读性差**：字符串没有语义约束，难以理解含义
3. **扩展性弱**：新增渠道或场景时，缺乏统一的枚举定义
4. **维护成本高**：字符串散落在代码各处，修改困难

## 目标

将这三个方法的返回类型从字符串改为枚举，提升代码的类型安全性和可维护性。

1. 创建 `ReconChannelEnum` 枚举类，定义所有支持的渠道
2. `getChannelCode()` → `getReconChannel()` 返回 `ReconChannelEnum`
3. `getReconScene()` 返回 `ReconSceneEnum`
4. `getReconMode()` 返回 `ReconModeEnum`
5. 同步更新所有子类实现
6. 同步更新适配器接口和注册表

## 影响

### 需要修改的文件

**规范文件：**
- `openspec/specs/enums/spec.md` - 添加 `ReconChannelEnum` 定义
- `openspec/specs/processor/spec.md` - 更新 `AbstractReconProcessor` 及子类定义
- `openspec/specs/channel-adapter/spec.md` - 更新 `ChannelRequestAdapter` 接口定义

**代码文件：**
- `chnl-common/src/main/java/com/aipro/chnl/common/enums/ReconChannelEnum.java` - 新建
- `chnl-service/src/main/java/com/aipro/chnl/service/processor/AbstractReconProcessor.java`
- `chnl-service/src/main/java/com/aipro/chnl/service/processor/AbstractInsurerInitProcessor.java`
- `chnl-service/src/main/java/com/aipro/chnl/service/processor/AbstractChannelInitProcessor.java`
- `chnl-service/src/main/java/com/aipro/chnl/service/processor/TongchengNettingProcessor.java`
- `chnl-service/src/main/java/com/aipro/chnl/service/processor/ByteNettingProcessor.java`
- `chnl-service/src/main/java/com/aipro/chnl/service/processor/ReconProcessorRegistry.java`
- `chnl-service/src/main/java/com/aipro/chnl/service/adapter/ChannelRequestAdapter.java`
- `chnl-service/src/main/java/com/aipro/chnl/service/adapter/TongchengChannelAdapter.java`
- `chnl-service/src/main/java/com/aipro/chnl/service/adapter/ByteChannelAdapter.java`

**测试文件：**
- `chnl-service/src/test/java/com/aipro/chnl/service/processor/ReconProcessorRegistryTest.java`

### 兼容性

- **破坏性变更**：这是一个破坏性变更，所有子类和适配器都需要同步更新
- **不影响运行时行为**：枚举的 `getCode()` 方法返回的字符串值保持不变，因此数据库存储和外部接口不受影响
- **提升开发体验**：IDE 提供更好的自动补全和类型检查

## 设计

### ReconChannelEnum 定义

```java
public enum ReconChannelEnum {
    TONGCHENG("tc", "同程"),
    BYTE("byte", "字节");

    private final String code;
    private final String desc;

    public static ReconChannelEnum fromCode(String code) {
        for (ReconChannelEnum e : values()) {
            if (e.code.equals(code)) {
                return e;
            }
        }
        throw new IllegalArgumentException("未知的渠道: " + code);
    }
}
```

### 方法签名变更

```java
// 变更前
public abstract String getChannelCode();
public abstract String getReconScene();
public abstract String getReconMode();

// 变更后
public abstract ReconChannelEnum getReconChannel();
public abstract ReconSceneEnum getReconScene();
public abstract ReconModeEnum getReconMode();
```

### 使用场景

需要使用渠道编码字符串的地方，调用 `getCode()` 方法：

```java
// 在 Registry 中使用
String chlCode = processor.getReconChannel().getCode();
String scene = processor.getReconScene().getCode();

// 在消息中构建
message.setChlCode(getReconChannel().getCode());
message.setReconScene(getReconScene().getCode());
```

## 实施计划

1. ✅ 创建 `ReconChannelEnum` 枚举类
2. ✅ 更新 `openspec/specs/enums/spec.md` 添加枚举定义
3. ✅ 更新 `AbstractReconProcessor` 的方法签名
4. ✅ 更新 `AbstractInsurerInitProcessor` 和 `AbstractChannelInitProcessor`
5. ✅ 更新 `TongchengNettingProcessor` 和 `ByteNettingProcessor`
6. ✅ 更新 `ChannelRequestAdapter` 接口及实现类
7. ✅ 更新 `ReconProcessorRegistry`
8. ✅ 更新测试用例
9. ✅ 更新规范文件 `processor/spec.md` 和 `channel-adapter/spec.md`
