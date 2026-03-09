# CLAUDE.md

本文件为 Claude Code (claude.ai/code) 在此代码库中工作时提供指导。

## 项目概述

这是一个使用 `bacnet4j` 库实现 BACnet 协议通信的 Android 应用 (`bacnet4jDemo2`)。该应用提供简单的 UI 与 BACnet 设备交互，支持获取对象列表、读取属性值和写入属性值等操作。

## 构建命令

### 构建项目
```bash
# 构建调试版本 APK
./gradlew assembleDebug

# 构建发布版本 APK
./gradlew assembleRelease

# 清理并构建
./gradlew clean assembleDebug
```

### 运行测试
```bash
# 运行所有单元测试
./gradlew test

# 运行 Android 仪器化测试
./gradlew connectedAndroidTest
```

### 安装到设备
```bash
# 安装调试版本 APK
./gradlew installDebug

# 卸载
./gradlew uninstallDebug
```

## 架构

### BACnet 通信层

项目实现了多层次的 BACnet 通信架构：

**核心组件：**
- **BACnetManager** (`com.example.bacnetdemo.bacne.BACnetManager`)：单例管理器，负责连接池管理。维护活动连接列表，并根据需要创建新连接。

- **BACnetCommunication** (`com.example.bacnetdemo.bacne.BACnetCommunication`)：通信代理，管理连接生命周期并观察连接状态变化。使用观察者模式监控初始化状态。

- **BACnetConnection** (`com.example.bacnetdemo.bacne.BACnetConnection`)：核心连接处理器，实现实际的 BACnet 协议操作。在独立线程中运行，处理重试逻辑（最多 5 次），管理三个队列：
  - `actionContainer`：待处理的读/写操作
  - `resultContainer`：成功完成的操作
  - `errorContainer`：达到最大重试次数后的失败操作

- **BACnetDataObject** (`com.example.bacnetdemo.bacne.BACnetDataObject`)：封装单个 BACnet 操作的信息，包括设备 ID、对象标识符、属性标识符、操作类型（读/写）、值、错误计数和回调监听器。

- **BACnetDataListener** (`com.example.bacnetdemo.bacne.BACnetDataListener`)：异步操作回调接口，包含 `onSuccess()` 和 `onFail()` 方法。

- **Container** (`com.example.bacnetdemo.bacne.Container`)：线程安全的队列包装器，提供 `push()` 和 `pop()` 操作，使用同步访问确保并发安全。

### 设计模式

- **单例模式**：BACnetManager 使用静态内部类持有者模式实现线程安全的懒加载初始化
- **观察者模式**：BACnetConnection 继承 Observable，BACnetCommunication 实现 Observer 用于连接状态监控
- **生产者-消费者模式**：Container 队列管理 UI 和网络线程之间的操作流
- **回调模式**：BACnetDataListener 启用异步操作完成处理

### 使用模式

```kotlin
// 使用本地设备 ID 初始化 BACnet 管理器
BACnetManager.getInstance().init(localDeviceId)

// 从远程设备获取对象列表
val objectList = BACnetManager.getInstance().getObjectList(remoteDeviceId)

// 异步读取属性值
BACnetManager.getInstance().read(remoteDeviceId, objectIdentifier,
    PropertyIdentifier.presentValue, object : BACnetDataListener {
        override fun onSuccess(baCnetDataObject: BACnetDataObject?) { /* 处理成功 */ }
        override fun onFail(message: String?) { /* 处理失败 */ }
    })

// 写入属性值
BACnetManager.getInstance().write(remoteDeviceId, objectIdentifier, presentValue)
```

## 配置

### Maven 仓库
项目使用国内镜像仓库以加快构建速度：
- 阿里云 Maven 仓库
- 华为开源镜像
- JitPack 远程仓库
- Mango Automation 仓库（用于 bacnet4j 库）

### 主要依赖
- `bacnet4j:6.1.0-beta.2` - BACnet 协议实现
- `slf4j-simple:2.0.13` - 简单日志门面
- AndroidX 组件（支持 Compose）
- 核心库脱糖，支持在旧版 Android 上使用 Java 17 特性

### 网络配置
- 默认 BACnet 端口：47808
- 本地设备配置可在 `BACnetConnection.initBACnet()` 中自定义
- 网络绑定和子网配置通过 `IpNetworkBuilder` 处理

## 开发注意事项

### 连接管理
- 连接按设备 ID 在 BACnetManager 中池化
- 失败的连接会自动从连接池中移除
- 每个连接在标记为失败前有 5 次重试机会
- 网络操作在后台线程中运行，具有适当的同步机制

### 错误处理
- BACnet 操作包含自动重试逻辑和错误计数
- 连续失败 5 次的操作会被移动到错误容器
- 连接失败会触发设备重新初始化
- 所有操作都包含成功/失败处理的回调机制

### 线程模型
- BACnetConnection 作为 Runnable 在独立线程中运行
- Container 操作经过同步确保线程安全
- 网络 I/O 操作不会阻塞主 UI 线程
- 连接状态变化通过观察者模式通知

### Android 特定注意事项
- 最低 SDK 24，目标 SDK 35
- 需要网络权限（INTERNET, ACCESS_NETWORK_STATE）
- 支持 BACnet 发现的多播功能（CHANGE_WIFI_MULTICAST_STATE）
- 使用 ComponentActivity 作为 MainActivity 的基类