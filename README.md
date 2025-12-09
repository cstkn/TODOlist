# TODO List - Android 待办事项应用

一个功能完整、界面遵循 Material Design 的 Android 待办事项管理应用。它帮助您高效地记录、跟踪并提醒所有任务。

## ✨ 功能特性

- **任务管理**：创建、编辑、完成和删除待办事项。
- **智能排序**：**未完成任务置顶**并按截止时间排序，**已完成任务自动移至底部**，界面清晰。
- **及时提醒**：为未来的任务设置系统通知，准时提醒。
- **数据持久化**：本地 SQLite 数据库存储，关闭应用数据不丢失。
- **现代界面**：采用 Material Design 设计，支持亮色主题，交互流畅。

## 📸 应用截图
（请在此处添加应用截图，例如：）
> `screenshots/main_activity.png` - 主界面列表
> `screenshots/add_edit_activity.png` - 添加/编辑界面
> `screenshots/notification.png` - 通知提醒

## 🛠 技术架构

### 系统架构图
```mermaid
graph TD
    subgraph UI层
        A[MainActivity] -->|启动| B[AddEditTodoActivity];
    end
    subgraph 数据层
        C[TodoDatabaseHelper SQLite];
        D[TodoItem 数据模型];
    end
    subgraph 逻辑层
        E[TodoAdapter 列表适配器];
        F[TodoNotificationReceiver 广播接收器];
    end
    
    A -- 绑定与交互 --> E;
    E -- 增删改查 --> C;
    C -- 存储/读取 --> D;
    B -- 保存/加载数据 --> C;
    C -- 设置/取消提醒 --> F;
    F -- 触发 --> G[系统通知服务];
```

### 关键技术栈
- **语言**：Java
- **最小 SDK**：API 28 (Android 9.0)
- **架构**：标准 Android 组件（Activity, SQLiteOpenHelper）
- **数据库**：SQLite（单例`TodoDatabaseHelper`管理）
- **UI 组件**：RecyclerView, CardView, Material Design 组件
- **通知**：AlarmManager, BroadcastReceiver, NotificationCompat

### 核心类说明
| 类名 | 职责 |
| :--- | :--- |
| `MainActivity` | 主界面，展示任务列表和处理用户交互 |
| `AddEditTodoActivity` | 新增和编辑任务的界面 |
| `TodoItem` | 数据模型，定义任务属性 |
| `TodoDatabaseHelper` | 数据库管理类（单例），处理所有数据操作 |
| `TodoAdapter` | 管理RecyclerView的列表适配器 |
| `TodoNotificationReceiver` | 接收提醒广播并触发系统通知 |

## 📁 项目结构
```
Todolist/
├── app/src/main/java/com/example/todolist/
│   ├── MainActivity.java          # 主界面
│   ├── AddEditTodoActivity.java   # 编辑界面
│   ├── TodoItem.java              # 数据模型
│   ├── TodoDatabaseHelper.java    # 数据库管理
│   ├── TodoAdapter.java           # 列表适配器
│   ├── TodoNotificationReceiver.java # 广播接收器
│   └── NotificationUtils.java     # 通知工具类
├── app/src/main/res/layout/
│   ├── activity_main.xml          # 主界面布局
│   ├── activity_add_edit_todo.xml # 编辑界面布局
│   └── item_todo.xml              # 列表项布局
└── app/src/main/AndroidManifest.xml # 应用配置
```

## 🚀 快速开始

### 环境要求
- **Android Studio**：Electric Eel 或更高版本（或与项目 Gradle 插件兼容的版本）
- **Android SDK**：API 28 (Android 9.0) 或更高
- **Gradle**：版本 6.7.1 或更高

### 编译与运行
1.  **克隆项目**
    ```bash
    git clone https://github.com/your-username/todo-list-android.git
    ```
2.  **用 Android Studio 打开项目**
    - 启动 Android Studio，选择 "Open an existing project"
    - 导航到项目文件夹，选择 `build.gradle` 文件
3.  **同步与构建**
    - 等待 Gradle 自动同步完成
    - 如果提示，请接受相关的 SDK 许可协议
4.  **运行到设备**
    - **连接真机**：开启“开发者选项”和“USB调试”，通过USB连接电脑
    - **使用模拟器**：在 Android Studio 中创建并启动一个 API 28+ 的虚拟设备（AVD）
    - 点击工具栏的 **▶ Run 'app'** 按钮，选择设备后应用将自动安装并启动

## 📖 使用指南

### 管理待办事项
1.  **新增任务**：点击右下角 <kbd>+</kbd> 按钮，填写标题、描述和截止时间后保存。
2.  **编辑任务**：**长按**列表中的任务项，选择“编辑”。
3.  **标记完成**：点击任务项左侧的复选框。完成的任务会自动移至列表底部并带有删除线样式。
4.  **删除任务**：**长按**任务项，选择“删除”。

### 通知提醒
- 为**截止时间在未来**的任务保存时，系统会自动设置提醒。
- 到达截止时间后，您将在通知栏收到提醒，点击可快速打开应用。
- 当任务被标记为完成或删除时，其对应提醒将自动取消。

## 🔧 常见问题排查

| 问题 | 可能原因与解决方案 |
| :--- | :--- |
| **项目同步失败** | 检查 Gradle 和 Android Gradle 插件版本兼容性，或尝试 `File` → `Invalidate Caches / Restart...`。 |
| **无法启动模拟器** | 确认电脑 BIOS 中已开启 CPU 虚拟化支持（VT-x/AMD-V），或尝试在 AVD 设置中将 `Graphics` 改为 `Software`。 |
| **找不到 AVD Manager** | 点击工具栏的绿色安卓机器人图标，或通过 `View` → `Tool Windows` → `Device Manager` 进入。 |
| **通知不触发** | 确认系统通知权限已开启，且为应用设置了正确的通知渠道。 |

## 📄 开源协议
本项目采用 [MIT License](LICENSE)。

## 🤝 贡献
欢迎提交 Issue 和 Pull Request 来帮助改进这个项目。

---
**开始组织您的任务，保持高效与专注！**
