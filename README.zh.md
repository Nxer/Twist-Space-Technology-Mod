[English](README.md)

<h1 align="center">扭曲空间科技</h1>
<p align="center"><strong><em>GTNH社区mod</em></strong></p>

源自GTNH普通玩家的游戏内容。

每个人都可以在这儿集中实现好的想法。

平衡性太糟糕当然不行。

[![Discord](https://img.shields.io/badge/Discord-green?logo=discord)](https://discord.gg/aJS5q2Yspt)

> [!NOTE]
> 这是一个非官方mod，讨论此mod时请注意场合。
> **GTNH新手群严禁私货内容讨论。**

## 下载与版本需求
| GTNH  | TST               | Download                                                                                                                                                       | Maintenance |
|-------|-------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------|:-----------:|
| 2.9.2 | 0.8.5+            | [![Latest](https://img.shields.io/github/v/release/Nxer/Twist-Space-Technology-Mod)](https://github.com/Nxer/Twist-Space-Technology-Mod/releases/latest)       |     ✔️      |
| 2.8.4 | 0.7.16            | [![Latest](https://img.shields.io/badge/release-v0.7.16-orange)](https://github.com/Nxer/Twist-Space-Technology-Mod/releases/0.7.16)                           |     ❌️      |
| 2.7.4 | 0.6.23            | [![0.6.23](https://img.shields.io/badge/release-v0.6.23-orange)](https://github.com/Nxer/Twist-Space-Technology-Mod/releases/0.6.23)                           |     ❌      |
| 2.7.0 | 0.6.7             | [![0.6.7](https://img.shields.io/badge/release-v0.6.7-orange)](https://github.com/Nxer/Twist-Space-Technology-Mod/releases/0.6.7)                              |     ❌      |
| 2.6.1 | 0.5.11            | [![0.5.11](https://img.shields.io/badge/release-v0.5.11-orange)](https://github.com/Nxer/Twist-Space-Technology-Mod/releases/tag/0.4.30-GTNH2.6.0-final)       |      ❌      |
| 2.6.0 | 0.4.30            | [![0.4.30](https://img.shields.io/badge/release-v0.4.30_2.6.0-orange)](https://github.com/Nxer/Twist-Space-Technology-Mod/releases/tag/0.4.30-GTNH2.6.0-final) |      ❌      |
| 2.5.1 | 0.4.30            | [![0.4.30](https://img.shields.io/badge/release-v0.4.30_2.5.1-orange)](https://github.com/Nxer/Twist-Space-Technology-Mod/releases/tag/0.4.30-GTNH2.5.1-final) |      ❌      |
| 2.4.0 | 0.3.7<sup>*</sup> | [![0.3.7](https://img.shields.io/badge/release-v0.3.7-orange)](https://github.com/Nxer/Twist-Space-Technology-Mod/releases/tag/0.3.7-TheLast2.4.0Fitted)       |      ❌      |

* \* 2.4.0 额外要求
  - 需要升级`GTNH-Lanthanides`mod 至 0.11.0+ 版本或专门适配版本
  - 需要升级`GregTech`mod 至 5.09.44.03+ 版本

## 任务书

在 GTNH 2.9.3 中，BetterQuesting 会从 TST 的 JAR 加载由 [Aditya 和贡献者](https://github.com/AdityaVG13/Twist-Stuff) 维护的 TST 章节，无需手动复制文件。已有同一章节的存档会在首次加载时更新到内置版本，此后仅在任务书版本变化时更新。

构建时会拉取 [gradle/questbook.version](gradle/questbook.version) 指定的提交。需要更新时，先运行 `./gradlew updateQuestbook`，核对上游改动，再单独运行 `./gradlew build`。

## Mod更新
更新时请重置 GT 语言文件 `GregTech.lang` 和 `config/TwistSpaceTechnology/` 下的配置文件。

### 修改配置

| `config/TwistSpaceTechnology/` 下的文件 | 用途 |
| --- | --- |
| `Machines.cfg` | 机器共用设置与普通主机参数 |
| `ModularMachines.cfg` | 模块化机器与控制器 |
| `DysonSphere.cfg` | 戴森球系统与主机 |
| `Thaumcraft.cfg` | 神秘时代机器、研究与配方 |
| `Recipes.cfg` | 可选产线与简化配方 |
| `General.cfg` | 通用设置、兼容性、音效与调试 |
| `Config.cfg` | 自动重置开关（默认关闭） |

关闭主机的 `enabled` 只会禁用主机及专属仓室的合成，已有机器仍可运行。

开启 `Auto_Reset_Config_Files` 后，每次启动都会重置其余 TST 配置文件，直到手动关闭该开关。
