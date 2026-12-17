# 拾光 StudyTracker

拾光是两名计算机专业本科生共同完成的 Java 桌面课程项目。它把学习任务、重要日期和专注记录放在一个本地应用里。开发过程中练习了 Swing 界面、事件处理、模块分工、文件读写和 Maven 打包。

## 交付文件

- **拾光 StudyTracker - Windows便携版.zip** 用于 Windows x64。完整解压后双击 `StudyTracker.exe`。
- **拾光 StudyTracker - 最终源码.zip** 用于在 IDEA 中查看、运行源码或用 Maven 构建。

两份压缩包均从空存档开始。已经使用过拾光时，请保留原来的 `data` 目录。

## 可以做什么

| 功能 | 说明 |
| --- | --- |
| 学习任务 | 在每日和月历视图中管理任务，支持改期、完成状态、进度统计及逾期查询。点击月历中的日期或任务可进入当天列表。 |
| 重要倒计时 | 在月历中查看所有事件，点击日期打开详情。卡片支持进行中、已结束和全部筛选。 |
| 专注计时 | 番茄钟默认 25 分钟，可自行设置 1–1440 分钟。支持自由正计时，两种模式均可暂停、继续和结束。结束时不足 30 秒不记录，达到 30 秒后按分钟向上取整。 |
| 学习统计 | 按所选日期查看单日、该周或该月的总时长、专注次数和平均时长。饼图显示类别分布，堆叠柱状图按类别显示截至所选日期的最近七天趋势。 |

## 设置番茄钟时长

1. 进入 **计时器**，选择 **番茄钟**。
2. 在 **时长（分钟）** 中输入 1 到 1440 的整数，也可点上下箭头。输入合法数字后，大号倒计时会立即更新。
3. 点 **开始专注**。计时及暂停期间无法修改时长，手动结束或自然到点后可再次编辑。
4. 空值、零、负数、小数、非数字和超出范围的输入会在点击开始时提示。切换到自由计时后仍从零开始，时长输入框停用。

时长设置只在本次应用运行期间有效。重新启动时番茄钟默认为 25 分钟，已经保存的学习记录仍会恢复。

## 技术栈

- JDK 8、Java Swing、Maven。IntelliJ IDEA 用于开发和调试。
- [FlatLaf 3.6.2](https://central.sonatype.com/artifact/com.formdev/flatlaf/3.6.2) 提供 Swing 主题。
- [JCalendar 1.4](https://toedter.com/jcalendar/) 提供可弹出日历的日期输入组件。
- [JFreeChart 1.5.4](https://github.com/jfree/jfreechart/tree/v1.5.4) 提供饼图和柱状图。

## 目录结构

```text
StudyTracker-Source/
├── pom.xml
├── .gitignore
├── README.md
├── launcher/windows/StudyTrackerLauncher.cs
├── docs/
│   └── 第三方许可.md
└── src/
    ├── main/
    │   ├── java/
    │   │   ├── model/
    │   │   ├── service/
    │   │   ├── storage/
    │   │   └── ui/
    │   └── resources/META-INF/StudyTracker/
    └── test/java/test/
        ├── IntegrationTest.java
        └── TaskServiceTest.java
```

## 模块和核心类

| 位置 | 职责 |
| --- | --- |
| `ui.Main`、`MainFrame` | 程序入口和主窗口。入口加载数据、组装四个服务，并挂接自动保存和窗口关闭保存。主窗口管理四个页面和导航切换。 |
| `TaskPanel`、`CountdownPanel`、`TimerPanel`、`StatisticesPanel` | 分别负责任务、倒计时、计时和统计界面。任务及倒计时复用 MonthCalendar，日期选择共用 `DatePicker`。 |
| `AppData` | 保存任务、倒计时和学习记录三个集合。四个服务使用其中的数据，计时和统计共用学习记录集合。 |
| `StudyTask`、`CountdownItem`、`StudyRecord` | 分别表示任务及其完成状态、倒计时和目标日期、已经结束的专注及其时长。 |
| `TaskService`、`CountdownService` | 处理新增、更新、删除、输入校验和编号。倒计时服务还负责计算目标日期与今天相差的天数。 |
| `TimerMode`、`FreeMode`、`PomodoroMode`、`TimerService` | 计时模型负责运行、暂停和结束。服务管理当前计时器，决定结束时是否生成记录以及记录多少分钟。 |
| `StatisticsService` | 按日期范围和学习类别汇总 `StudyRecord`，供统计面板显示。 |
| `DataManager` | 将 `AppData` 保存为本地存档。保存时先写同目录的临时文件，写入完成后再原子替换旧文件。 |
| `IntegrationTest` | 带 `main` 方法的隔离检查，覆盖保存重读、保存失败及损坏存档。测试使用独立临时目录。 |

## 在 IntelliJ IDEA 中运行

1. 解压源码包，在 IDEA 中选择 **File → Open**，打开包含 `pom.xml` 的目录并导入为 Maven 项目。首次导入需要让 Maven 下载未缓存的依赖。
2. 在 **Project Structure** 将 **Project SDK** 和语言级别设为 Java 8。可使用 Corretto 8 或已有的 JDK 8。
3. 打开 `src/main/java/ui/Main.java`，运行 `ui.Main`。在运行配置中，把 **Working directory** 设为源码项目根目录（`$PROJECT_DIR$`）。
4. 如需检查持久化回归，直接运行 `src/test/java/test/IntegrationTest.java` 中的 `main`。

## 数据保存与备份

数据文件是 **工作目录下的 `data/study_data.dat`**。双击 Windows 启动器时，工作目录是启动器所在的文件夹。在 IDEA 中运行时，以运行配置中的工作目录为准。第一次保存时应用会创建 `data` 目录。

应用每 30 秒自动保存，并在关闭主窗口时再保存一次。若启动时无法读取存档，应用会报告错误并保留原文件。若关闭时保存失败，窗口会继续保留，便于处理后重试。

备份时先正常关闭软件，再将 `data/study_data.dat` 复制到单独的备份位置并标注日期。恢复时先保留一份当前文件，在应用关闭的情况下把备份放入对应工作目录的 `data` 文件夹，文件名保持为 `study_data.dat`。初次拿到交付版时从空数据开始。

## 用 Maven 打包

在包含 `pom.xml` 的目录打开命令行，用 `mvn -v` 检查 Maven 使用的 Java 版本，再执行：

```powershell
mvn verify
java -cp "target/classes;target/test-classes" test.TaskServiceTest
java -cp "target/classes;target/test-classes" test.IntegrationTest
```

- `target/studytracker-1.0-SNAPSHOT-all.jar` 包含三项运行依赖，入口为 `ui.Main`。
- `target/StudyTracker.jar` 是应用本身的普通 JAR，用于配合独立依赖运行。它也随 Windows 运行版放在 `relink` 目录中。
- 试跑时，将带 `-all` 后缀的 JAR 复制到空目录。在该目录执行 `java -jar studytracker-1.0-SNAPSHOT-all.jar`，以便使用独立存档。
- `mvn verify` 执行 Maven 测试阶段。两个回归类使用独立的 `main` 方法，需用上面的两条 `java -cp` 命令执行。

Windows x64 运行版已随附 Corretto 8。双击 `StudyTracker.exe`，启动器会调用同目录下的 `jre/bin/javaw.exe`，保存异常到 `logs/StudyTracker.log`。Windows 启动器使用系统自带的 [.NET Framework 4.x](https://learn.microsoft.com/dotnet/framework/install/on-windows-and-server)，启动器源文件位于 `launcher/windows/StudyTrackerLauncher.cs`。如需重新编译启动器，在包含该目录的项目根目录运行：

```powershell
& "$env:windir\Microsoft.NET\Framework64\v4.0.30319\csc.exe" /nologo /target:winexe /platform:x64 /optimize+ /reference:System.Windows.Forms.dll /win32icon:src/main/resources/icons/studytracker.ico /out:StudyTracker.exe launcher/windows/StudyTrackerLauncher.cs
```

将生成的 EXE 与运行 JAR 和 `jre` 目录放在一起。Maven 仍单独构建 Java 应用。界面沿用 [FlatLaf 的 HiDPI 缩放](https://www.formdev.com/flatlaf/properties-files/)，并为自绘卡片、图表和输入控件使用相同的尺寸换算。修改 Windows 显示缩放后，可关闭应用并重新打开。

## 软件图标

「拾取时光」图标基于用户提供的 SVG。矢量源文件、多尺寸 PNG 和十档 Windows ICO 放在 `src/main/resources/icons/`。便携目录中的 `StudyTracker.ico` 可用于快捷方式。Windows 启动器编译时嵌入 ICO，Swing 从 JAR 中读取 PNG。

## 常见运行问题

| 现象 | 处理 |
| --- | --- |
| IDEA 无法解析 JCalendar、FlatLaf 或 JFreeChart | 打开 Maven 工具窗口重新加载 `pom.xml`，确认依赖下载完成，再检查 Project SDK。 |
| `java` 命令找不到或版本不符 | 用 `java -version` 和 `mvn -v` 分别检查命令行 Java 和 Maven 的 Java。使用 Windows x64 运行包时，优先使用随包的 `StudyTracker.exe`。 |
| JAR 提示找不到主清单属性或第三方类 | 使用带 `-all` 后缀的 Maven 产物。Windows 运行包把这个 JAR 命名为 `StudyTracker.jar`。 |
| 运行后看不到之前的记录 | 检查启动位置和 `data/study_data.dat`。切换 IDEA、命令行或运行包时，工作目录可能不同。 |
| 启动器打不开或提示缺少运行文件 | 检查 EXE、JAR 与 `jre` 是否处于同一目录。启动异常可查看 `logs/StudyTracker.log`。 |
| 提示读取或保存失败 | 检查目录是否可写，以及文件是否被占用或损坏。保留原文件和备份，再核对文件路径。 |

[第三方许可](docs/第三方许可.md)

## 回归检查

两项检查均通过各自的 `main` 入口运行。`TaskServiceTest` 依次输出 `2 1 1 1 1 1 4`，用于核对当天任务、完成数、待办数和相邻日期。`IntegrationTest` 使用独立临时目录，检查存档保存、重读、写入失败时保留原文件及损坏存档保护，通过时输出 `Isolated integration check passed.`。
