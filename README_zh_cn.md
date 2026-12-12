# Java 完整性检查（Java Integrity Checking）

![PackSquash protection rejected](packsquash-rejected2.svg)

[![English](https://raw.githubusercontent.com/848488489-ff/svg-assets/main/lang/english.svg)](README.md)
[![Chinese](https://raw.githubusercontent.com/848488489-ff/svg-assets/main/lang/zh-cn.svg)](README_zh_cn.md)

一个用于**测试 Java 混淆器**的 Java 命令行与 Swing 图形界面工具。把它与你的真实程序
一起混淆：如果混淆后的副本仍然通过下面所有检查，说明混淆器保持了程序的**可用性**；
运行环境被破坏（混淆出错）则会显示 FAIL。

本工具的版本号来自单一来源（`gradle.properties`，SemVer，当前 **0.1.0**），
产物为 `java-integrity-checking-0.1.0.jar`。

## 它能做什么

- **深度环境检查**（`--env`）——操作系统、架构、JVM 厂商与版本、堆与 GC、内存、
  编码、区域设置、临时目录可写性、可用磁盘、线程数、字体、无头状态、安全管理器、
  类路径与类加载器基础信息。
- **功能自检**（`--selftest`）——用真实断言逐项验证 Java 核心能力（字符串、正则、
  集合、数学、确定性随机、SHA-256/MD5 已知向量、Base64、大数、文件 I/O、序列化、
  ZIP 往返、反射、线程池、异常流程、日期/时间、并行流、Optional），**再加上完整的
  JDK 标准库加载探测**：动态枚举全部标准库类（Java 8 用 rt.jar，9+ 用 jrt 文件系统）
  并逐个加载——类列表从不硬编码。
- **交互式 Swing 图形界面**（`--gui`）——真正的桌面窗口，带语言选择器
  （自动 / English / Chinese，自动跟随系统语言）和运行按钮，可实时运行环境检查与
  功能自检并展示结果。窗口保持打开，关闭即退出。
- **双语输出**——默认英文，`--lang chinese` 切换中文。所有文本来自 Java 资源包
  （`messages_en.properties` / `messages_zh.properties`），不硬编码。
- **机器可读输出**——`--json` 输出结构化报告，便于脚本解析。

## 使用方法

```
java -jar java-integrity-checking.jar [选项]

选项：
  --lang <english|chinese>   输出语言（默认 english）
  --env                      运行深度环境检查
  --selftest                 运行功能自检（含加载 JDK 全部标准库类）
  --gui                      打开交互式 Swing 图形界面
  --all                      运行 env + selftest（默认）
  --json                     机器可读 JSON 输出
  -v, --version              打印版本并退出
  --help                     显示帮助

无选项 = --all
```

退出码：全部通过为 `0`，任一失败为 `1`，参数错误为 `2`。

## 测试混淆器

1. 先记录未混淆构建的基线：

   ```
   java -jar java-integrity-checking.jar --all > before.txt
   ```

2. 用被测混淆器混淆该 jar。
3. 以同样方式运行混淆后的 jar：

   ```
   java -jar obfuscated.jar --all > after.txt
   ```

4. 对比：`after.txt` 中 `RESULT: 通过` 说明混淆器保持了程序可用；任一 FAIL
   （或某项检查消失）说明运行环境已被破坏。

示例输出（英文）：

```
$ java -jar java-integrity-checking.jar --all
Java Integrity Checking
A tool to test a Java obfuscator: verify the program stays usable and check the environment deeply.
language: english

[env] os: OK os.name=Windows 11 os.version=10.0 os.arch=amd64
[env] processors: OK 18
[env] memory: OK total=240MB free=237MB max=3532MB
[env] temp-writable: OK
[env] headless: OK false
[selftest] string-concat: OK (1ms)
[selftest] crypto-sha256: OK (1ms)
[selftest] stdlib-load: OK loaded=19609/19609 (1855ms)

RESULT: PASS (env=20 selftest=20)
```

图形界面会打开一个带语言选择器与运行按钮的窗口，启动时自动运行全部检查并实时展示结果：

```
$ java -jar java-integrity-checking.jar --gui
```

中文输出（仅用户可见文本被本地化；检查名保持英文技术标识）：

```
$ java -jar java-integrity-checking.jar --lang chinese --all
Java 完整性检查
一个用于测试 Java 混淆器的工具：验证程序是否仍然可用、并深度检查环境。
语言: chinese
...
结果: 通过 (env=20 selftest=20)
```

## 构建

需要 JDK 8 或更高版本以及自带的 Gradle wrapper。

- Windows：`gradlew.bat build`
- Linux / macOS：`./gradlew build`

产物：`build/libs/java-integrity-checking-0.1.0.jar`。该 jar 可运行于
Java 8 及以上；以 `--release 8` 编译，仅依赖 JDK。

## 发布（Release）

版本号单一来源为 `gradle.properties`（SemVer）。应用内版本由
`java -jar java-integrity-checking-<version>.jar -v` 显示。

发布流程：

1. 更新 `gradle.properties` 中的 `version`（若本文提及版本号也同步更新）。
2. 构建后 `git tag v<version>` 并 `git push origin v<version>`。
3. 从该 tag 创建 GitHub Release，例如
   `gh release create v<version> --title "v<version>" --notes "<变更>"`。

## 许可证

[Unlicense](LICENSE) —— 本软件已贡献至公有领域。
