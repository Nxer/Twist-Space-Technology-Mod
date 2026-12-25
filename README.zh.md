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

## Mod更新
更新时请重置 GT 语言文件 `GregTech.lang` 和 `config/TwistSpaceTechnology/` 下的配置文件。

### 修改配置

**调参前先检查 `Config.cfg`**。`Auto_Reset_Config_Files` 默认为 `false`。设为 `true` 后，每次启动带 `test` 或 `dirty` 标记的构建都会重置其余配置，包括各台机器的参数。开关本身保留，直到手动关闭。正式版不会触发重置。

| `config/TwistSpaceTechnology/` 下的文件 | 用途 |
| --- | --- |
| `Machines.cfg` | 共用设置、模块化控制器、主机合成开关和参数。瓶中混沌在 `bottledchaos` 分组 |
| `Thaumcraft.cfg` | 神秘时代机器、研究与配方 |
| `Systems.cfg` | 战斗系统、空间站 |
| `DysonSphere.cfg` | 戴森球系统合成总开关 `dsp.enabled`，以及发射、接收、增幅和人造恒星参数 |
| `General.cfg` | 版本、兼容性、配方、本地声音和调试 |
| `Config.cfg` | 独立保存的自动重置开关 |

主机的 `enabled` 控制主机及专属仓室的合成。关闭后，已有机器仍可运行。模块化机器和模块的合成总开关是 `Machines.cfg` 中的 `EnableModularizedMachineSystem`。
