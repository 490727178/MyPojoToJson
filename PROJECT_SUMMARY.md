# MyPojoToJson 项目总结文档

## 项目概述

MyPojoToJson 是一个 IntelliJ IDEA 插件，用于将 Java POJO 类转换为 JSON 格式并自动复制到系统剪贴板。该插件可以帮助开发者快速生成 JSON 示例数据，特别适用于 API 开发和测试工作。

### 主要功能
- 将 Java POJO 类转换为格式化的 JSON 字符串
- 自动识别类中的字段并生成对应的 JSON 结构
- 支持复杂类型、泛型、继承等 Java 特性
- 自动复制生成的 JSON 到系统剪贴板
- 提供操作成功通知

### 使用方法
1. 在 IntelliJ IDEA 中打开 Java 代码文件
2. 右键单击类名或 Java 类型以打开上下文菜单
3. 点击上下文菜单中的 "MyPojoToJson" 项
4. 相关的 Java bean 的 JSON 字符串将自动复制到系统剪贴板
5. 提示：可以使用快捷键代替，默认为 Alt+X

## 项目结构

```
MyPojoToJson/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── clu/
│       │           └── idea/
│       │               ├── MyPluginException.java
│       │               └── utils/
│       │                   ├── MyPojoToJsonAction.java
│       │                   ├── MyPojoToJsonCore.java
│       │                   └── ProcessingInfo.java
│       └── resources/
│           └── META-INF/
│               └── plugin.xml
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── README.md
└── TestUser.java
```

## 核心组件

### 插件配置 (plugin.xml)

插件的配置文件位于 `src/main/resources/META-INF/plugin.xml`，定义了以下内容：

- 插件 ID、名称、版本和作者信息
- 插件依赖项（平台模块、Java 模块等）
- 插件描述和变更日志
- 动作定义（MyPojoToJsonAction）
- 通知组配置

### 主要类说明

#### MyPojoToJsonAction（动作类）

该类继承自 AnAction，是插件的入口点。主要功能包括：

- 检查当前上下文是否包含有效的 Java 类型
- 触发 POJO 到 JSON 的转换过程
- 在后台线程中执行转换任务
- 将结果复制到剪贴板并显示通知

#### MyPojoToJsonCore（核心处理类）

这是插件的核心类，负责将 Java 类型解析为 JSON 结构。主要功能包括：

- 解析 PSI 类型信息
- 处理各种 Java 类型（基本类型、包装类型、数组、集合、Map 等）
- 处理泛型类型
- 处理继承关系
- 生成默认值
- 格式化输出 JSON

#### ProcessingInfo（处理信息类）

用于跟踪转换过程中的状态信息：

- 防止无限递归（循环引用）
- 控制处理深度
- 跟踪处理进度
- 存储中间结果

## 技术细节

### 依赖项

项目使用以下主要依赖项：

- **Gson**：用于 JSON 序列化和反序列化
- **Guava**：提供实用工具类，如 LineReader
- **IntelliJ Platform API**：用于访问 PSI（Program Structure Interface）和 IDE 功能

### 支持的类型

插件可以处理多种 Java 类型：

- 基本类型和包装类型（int, Integer, boolean, Boolean 等）
- 字符串类型
- 日期和时间类型（Date, LocalDateTime, LocalDate 等）
- 集合类型（List, Set 等）
- Map 类型
- 数组类型
- 枚举类型
- 自定义 POJO 类
- 泛型类型
- 继承关系

### 特殊处理

- **循环引用检测**：防止无限递归
- **深度控制**：限制处理深度为 10 层
- **默认值生成**：为不同类型生成合理的默认值
- **JavaDoc 注释**：提取字段的 JavaDoc 注释并在 JSON 中添加注释
- **Android 支持**：支持 Android 应用程序类

## 构建和部署

### 开发环境要求

- IntelliJ IDEA（推荐 2024.1 或更高版本）
- Java 17 JDK
- IntelliJ Platform Plugin SDK

### 构建配置

项目使用 Gradle Kotlin DSL 构建系统：

- **Gradle 版本**：使用 IntelliJ Platform Gradle 插件 1.17.4
- **Java 版本**：Java 17
- **IntelliJ 平台版本**：2024.1
- **兼容性范围**：支持到 2025.3

### 构建步骤

1. 在 IntelliJ IDEA 中打开项目
2. 配置正确的 IntelliJ Platform Plugin SDK
3. 执行 Gradle 任务 `buildPlugin` 构建插件
4. 生成的插件位于 `build/libs/` 目录下

## 扩展和定制

### 添加新类型支持

可以通过修改 `MyPojoToJsonCore.normalTypeNameValues` 静态初始化块来添加对新类型的默认值支持。

### 自定义默认值

修改 `getDefaultValue()` 和 `getPrimitiveTypeDefaultValue()` 方法可以自定义不同类型生成的默认值。

## 故障排除

### 常见问题

1. **插件未出现在上下文菜单中**：
   - 确保在 Java 文件中右键点击
   - 检查是否选中了有效的类或类型

2. **转换结果不正确**：
   - 检查类的访问权限（私有字段可能无法正确处理）
   - 确保类具有适当的 getter/setter 方法

3. **插件无法加载**：
   - 检查 IntelliJ IDEA 版本兼容性
   - 确保插件正确安装

### 日志查看

插件在转换过程中会输出日志信息，可以通过 IntelliJ IDEA 的日志查看器查看详细信息。

## 版本历史

- **1.0.8**：修复与 IntelliJ IDEA 2025.2+ 的兼容性（扩展 until-build 到 253.*）
- **1.0.3**：迁移到 Gradle 构建系统，更新到现代 IntelliJ Platform API（2022.1+）
- **1.0.2**：修复与较新 IntelliJ 版本的兼容性问题
- **1.0.1**：修复兼容性问题
- **1.0.0**：初始版本

## 总结

MyPojoToJson 是一个实用的 IntelliJ IDEA 插件，可以显著提高开发者在处理 JSON 数据时的工作效率。通过自动将 Java POJO 类转换为 JSON 格式，开发者可以快速生成测试数据和 API 示例，而无需手动编写 JSON 结构。插件具有良好的扩展性，可以根据需要添加对新类型的支持。