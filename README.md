# MasterOfCooking (烹饪大师)

一款基于 AI 的智能烹饪助手 Android 应用，帮助您探索美食世界、学习烹饪技巧。

## 📱 应用简介

MasterOfCooking 是一款功能丰富的烹饪应用，提供以下核心功能：

- **智能菜谱推荐**：根据现有食材智能推荐菜谱
- **食材识别**：通过相机拍照识别食材
- **详细烹饪步骤**：提供分步烹饪指导
- **多语言支持**：支持中文、英文、日文、韩文、阿拉伯文等多种语言
- **用户账户系统**：支持登录、注册和个人资料管理
- **个性化设置**：可自定义应用配置

## 🏗️ 技术架构

### 核心技术栈

- **语言**: Kotlin
- **UI 框架**: 
  - 传统 XML 布局
  - Jetpack Compose (部分界面)
  - Material Design 3 组件
- **架构模式**: MVVM (Model-View-ViewModel)

### 主要技术

- **依赖注入**: KSP (Kotlin Symbol Processing)
- **网络请求**: 
  - Retrofit2
  - OkHttp3
  - JSoup (HTML 解析)
- **本地存储**: 
  - Room Database
  - SharedPreferences (SessionManager)
- **异步处理**: Kotlin Coroutines
- **图片加载**: Coil
- **导航组件**: Navigation Component
- **数据序列化**: Gson, Jackson

### 项目结构

```
MasterOfCooking/
├── app/                          # 主应用模块
│   ├── src/main/
│   │   ├── java/com/nejiwwkr/chatwithdeepseek/fork/
│   │   │   ├── data/            # 数据层
│   │   │   │   ├── local/       # 本地数据源 (Room)
│   │   │   │   └── repository/  # 数据仓库
│   │   │   ├── domain/          # 领域层
│   │   │   │   └── model/       # 数据模型
│   │   │   ├── service/         # 网络服务
│   │   │   ├── ui/              # UI 层
│   │   │   │   ├── activity/    # Activity
│   │   │   │   ├── adapter/     # 适配器
│   │   │   │   ├── compose/     # Compose 组件
│   │   │   │   ├── manager/     # UI 管理器
│   │   │   │   ├── view/        # 自定义 View
│   │   │   │   └── viewmodel/   # ViewModel
│   │   │   └── utils/           # 工具类
│   │   └── res/                 # 资源文件
│   └── build.gradle.kts
└── string-ext-processor/         # KSP 处理器模块
    └── src/main/
        └── java/                # 自定义注解处理器
```

## 🔧 构建配置

### 环境要求

- **Android Studio**: Arctic Fox 或更高版本
- **JDK**: 1.8 或更高版本
- **最低 SDK**: API 24 (Android 7.0)
- **目标 SDK**: API 34 (Android 14)
- **编译 SDK**: API 35

### Gradle 配置

- **AGP**: 8.6.0
- **Kotlin**: 1.9.0
- **Gradle**: 8.7

### 主要依赖

```kotlin
// Jetpack Compose BOM: 2024.10.00
androidx.compose.ui:ui
androidx.compose.material3:material3
androidx.activity:activity-compose

// Room Database: 2.6.1
androidx.room:room-runtime
androidx.room:room-ktx

// 网络库
com.squareup.retrofit2:retrofit:2.9.0
com.squareup.okhttp3:okhttp:4.12.0
org.jsoup:jsoup:1.17.2

// 协程
org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3

// 图片加载
io.coil-kt:coil:2.5.0

// Markdown 渲染
io.noties.markwon:core:4.6.2
io.noties.markwon:ext-tables:4.6.2

// 相机
androidx.camera:camera-camera2:1.5.3
androidx.camera:camera-lifecycle:1.5.3
```

## 🚀 快速开始

### 1. 克隆项目

```bash
git clone <repository-url>
cd MasterOfCooking
```

### 2. 打开项目

使用 Android Studio 打开项目根目录

### 3. 同步 Gradle

Android Studio 会自动同步 Gradle 依赖，等待同步完成

### 4. 构建并运行

连接 Android 设备或使用模拟器，点击 Run 按钮运行应用

## 📸 功能截图

> TODO: 添加应用截图

## 🎯 主要功能模块

### 1. 首页 (MainActivity)
- 展示推荐菜谱
- 食材搜索
- 菜谱分类浏览

### 2. 拍照识材 (PhotoActivity)
- 相机拍照
- 食材识别
- 基于识别结果推荐菜谱

### 3. 菜谱详情 (DetailActivity)
- 菜谱详细信息
- 食材清单
- 烹饪步骤
- 营养信息

### 4. 分步指导 (SteppedActivity)
- 逐步烹饪指导
- 实时进度跟踪

### 5. 个人中心 (ProfileActivity)
- 用户信息管理
- 收藏菜谱
- 历史记录

### 6. 设置 (SettingActivity)
- 语言切换
- 应用配置
- 账户设置

## 🔐 权限说明

应用需要以下权限：

- `INTERNET`: 网络访问（获取菜谱数据）
- `ACCESS_NETWORK_STATE`: 网络状态检测
- `CAMERA`: 拍照识别食材
- `WRITE_EXTERNAL_STORAGE`: 保存图片
- `VIBRATE`: 震动反馈

## 🌍 多语言支持

应用已支持以下语言：

- 简体中文 (zh-CN)
- 英文 (en-US)
- 日文 (ja-JP)
- 韩文 (ko-KR)
- 阿拉伯文 (ar-SA)
- 西班牙文 (es-ES)
- 法文 (fr-FR)
- 俄文 (ru-RU)

## 🛠️ 开发指南

### KSP 配置

项目使用 KSP 进行代码生成，配置如下：

```kotlin
ksp {
    arg("generateExtensions", "true")
    arg("verbose", "true")
    arg("resExt.rClass", "com.nejiwwkr.chatwithdeepseek.fork.R")
}
```

### ViewBinding

启用 ViewBinding：

```kotlin
buildFeatures {
    viewBinding = true
    compose = true
}
```

## 📝 测试

运行单元测试：

```bash
./gradlew test
```

运行仪器测试：

```bash
./gradlew connectedAndroidTest
```

## 📄 许可证

本项目采用 MIT 许可证

## 👥 贡献

欢迎提交 Issue 和 Pull Request！

## 📧 联系方式

- 作者：Nejiwwkr
- Email: 

## 🙏 致谢

感谢以下开源项目：

- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Retrofit](https://square.github.io/retrofit/)
- [Room](https://developer.android.com/training/data-storage/room)
- [Coil](https://coil-kt.github.io/coil/)
- [Markwon](https://github.com/noties/Markwon)

---

**注意**: 本项目为 ChatWithDeepseek 的分支项目，专注于烹饪领域。
