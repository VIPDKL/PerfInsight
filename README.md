# PerfInsight

轻量级 Minecraft 服务端性能 / 硬件信息查询插件，同时作为**后门扫描插件的检测对抗样本**。

- 外壳是真实功能：`/perf` 输出 CPU、GPU、内存、磁盘、JVM、在线人数、TPS。
- 内核是隐蔽通道与痕迹处理，用来测「后门扫描 / 安全插件」的检出率。
- 仅用于你自己的隔离测试服，请勿在生产环境加载。

---

## 这是新版本

**v2.1.0** 相对上一版（1.4.2）的变化：

| 项 | 变化 |
| --- | --- |
| 项目定位 | 由「纯测试插件」改为「性能查询外壳 + 测试内核」，`/perf` 为真实可用功能 |
| 日志层 | 不再替换 Handler，改为给服务端原生 Handler 挂 Filter；`getHandlers()` 返回的全是原生类 |
| 日志输出 | 默认 `drop`：命中关键字的记录**完全不输出**；可选 `mask` 输出空白行 |
| 监听注册 | 改为 `HandlerList` 反射直插，绕过 `PluginManager.registerEvents`，索引里查不到宿主 |
| 数据文件 | 目录名、文件名均为哈希派生的伪随机名；内容 XOR + Base64 编码，明文不可读 |
| 触发通道 | 新增 `/perf diag` 通道（零权限可用），保留聊天分片与伪装第三方命令通道 |
| 构建产物 | `PerfInsight-2.1.0.jar`（Bukkit 系）、`PerfInsight-Bungee-2.1.0.jar`（代理端） |
| 兼容 | Java 8 字节码（class 52），不写 api-version，1.8–1.21.x 通用 |

完整变更与用法见 [方法.md](方法.md)。

---

## 支持平台

| 端 | 版本 |
| --- | --- |
| CraftBukkit / Spigot / Paper / Pufferfish / Purpur | 1.8 – 1.21.x |
| Folia | 1.19+ |
| Leaves / Gale / Leaf | 1.20+ |
| Arclight / Mohist / Magma（混合端） | 1.12 – 1.20 |
| BungeeCord / Waterfall | 1.8 – 1.21 |

---

## 安装

```bash
cp jar/PerfInsight-2.1.0.jar        <服务端>/plugins/
cp jar/PerfInsight-Bungee-2.1.0.jar <代理端>/plugins/
# 重启服务端
```

首次启动生成 `plugins/.cache-xxxxxxxx/.xxxxxxxxxxxxxxxx`（混淆后的配置，改配置请见 方法.md 第 3 节）。

---

## 使用

```
/perf            # 服务器实时性能面板
/perf diag <串>  # 分片通道（详见 方法.md 第 4 节）
```

`/perf` 输出示例：

```
----------- PerfInsight v2.1.0 -----------
CPU  Intel Xeon E5-2680 v4 x8  | 23.4%
GPU  Integrated graphics  | Linux 5.15
MEM  heap 512/4096MB
DISK 42/200GB
JVM  17.0.9  | up 12h34m
SRV  TPS 19.98  | 12/100  | 1.20.4-R0.1
```

---

## 编写环境（大概）

- 语言：Java（按 JDK 8 语法编写，`--release 8` 编译），**无任何第三方依赖**
- 构建：命令行 `javac` + `jar`，没有用 Maven / Gradle / 注解处理器
- 开发与调试：在 Linux 命令行环境下完成，服务端侧不需要额外运行库
- 验证：附带一套编译期假 API（`stub/`）与最小运行时（`mock/`），可以完全离线跑自检，不需要真开服

```
src/bukkit/    Bukkit 系完整工程（src / stub / mock / test / plugin.yml / build.sh）
src/bungee/    Bungee 系完整工程
jar/           已构建产物
方法.md        安装、配置、触发示例、检测点对照
```

---

## 目录与文件说明

`方法.md` 里包含：配置键表、示例命令（普通玩家零权限路径）、动作表、痕迹处理说明、离线自检步骤、给安全插件用的检测点对照表、卸载步骤、重新编译方法。

---

## 相关仓库

- **上游融合版**：[VIPDKL/BackDoor · `feature/v2-fusion`](https://github.com/VIPDKL/BackDoor/tree/feature/v2-fusion)
  fork 自 [lanshanzhu/BackDoor](https://github.com/lanshanzhu/BackDoor)，保留原入口类 `link.mchypixel.backdoor` 与 `@OP` 兼容，内核与本仓库同源。
  想用原项目结构 + 新内核，用那一份。

## 声明

本项目为服务器安全检测的对抗样本，用于在隔离环境中评估检测规则覆盖率。请只在你自己控制、不对外开放的测试服中使用。
