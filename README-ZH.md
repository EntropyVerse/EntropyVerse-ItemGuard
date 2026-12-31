# EntropyVerse ItemGuard

[English](README.md) · **0.1.0** · **Minecraft 1.21.11** · Fabric · Java 21

轻量级客户端 Fabric 防误食 Mod，保护 BiliCraft 圣诞道具“烫金苹果”，避免因跨服插件差异而意外消耗。
新安装默认开启保护，独立运行于客户端，无需服务器安装 Mod。

## 下载与安装

从 GitHub Releases 下载 [v0.1.0](https://github.com/EntropyVerse/EntropyVerse-ItemGuard/releases/tag/v0.1.0)。
需要 Minecraft **1.21.11**、Java **21**、Fabric Loader **0.18.4+**，以及 Fabric API **0.141.6+1.21.11** 或适配同版游戏的兼容后续构建。
将 `EntropyVerse-ItemGuard-0.1.0.jar` 放入实例 `mods/`，移除旧版 ItemGuard JAR。Release 附带 SHA-256 校验文件。

## 使用

| 本地客户端指令 | 作用 |
|---|---|
| `/itemguard on` | 开启保护 |
| `/itemguard off` | 关闭保护；关闭后特殊苹果可能在工厂服被消耗 |

开关保存在本地。新安装默认开启，升级保留已保存的设置。

在 BiliCraft，稳定识别为 **HY** 时允许使用特殊苹果，**FC** 中阻止，切服中或身份无法确认时暂时阻止。
覆盖主手、副手及持续使用；普通物品、其他服务器及单人不受影响。
默认范围为 `bilicraft.com` 及其子域，直接 IP 或自定义别名不在此范围内。

安全提示只代表客户端当前判断为 HY，不代表服务端已经返还物品。Mod 不恢复已消耗物品、不撤回历史请求，
不移动背包、不提供额外效果。

## 隐私与源码审查

所有判断均在本地完成，不进行遥测或联网统计，不上传玩家数据。
本仓库提供最终版完整运行源码、资源和构建文件，供玩家审查。

安装 JDK 21 后执行 `./gradlew build`，Windows 使用 `gradlew.bat build`。
首次构建需要下载公开依赖；产物位于 `build/libs/EntropyVerse-ItemGuard-0.1.0.jar`。

作者：**EntropyVerse**。采用 [MIT 许可证](LICENSE)。
本项目为非官方第三方 Mod，与 BiliCraft、Mojang、Fabric、Lunar Client 均无官方隶属关系。
