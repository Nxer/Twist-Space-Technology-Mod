[简体中文](README.zh.md)

<h1 align="center">Twist Space Technology</h1>
<p align="center"><strong><em>GTNH Community Mod</em></strong></p>

Custom GTNH Expansion Mod from normal GTNH players.

Everyone can bring their ideas to life here.

Of course, the game still needs to remain GTNH-style balanced.

[![Discord](https://img.shields.io/badge/Discord-green?logo=discord)](https://discord.gg/aJS5q2Yspt)

> [!NOTE]
> This is an unofficial mod. Please avoid discussing this mod in official GTNH forums.

## Downloads & Requirements
| GTNH  | TST               | Download                                                                                                                                                       | Maintenance |
|-------|-------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------|:-----------:|
| 2.9.2 | 0.8.5+            | [![Latest](https://img.shields.io/github/v/release/Nxer/Twist-Space-Technology-Mod)](https://github.com/Nxer/Twist-Space-Technology-Mod/releases/latest)       |     ✔️      |
| 2.8.4 | 0.7.16            | [![0.7.16](https://img.shields.io/badge/release-v0.7.16-orange)](https://github.com/Nxer/Twist-Space-Technology-Mod/releases/0.7.16)                           |     ❌️      |
| 2.7.4 | 0.6.23            | [![0.6.23](https://img.shields.io/badge/release-v0.6.23-orange)](https://github.com/Nxer/Twist-Space-Technology-Mod/releases/0.6.23)                           |     ❌      |
| 2.7.0 | 0.6.7             | [![0.6.7](https://img.shields.io/badge/release-v0.6.7-orange)](https://github.com/Nxer/Twist-Space-Technology-Mod/releases/0.6.7)                              |     ❌      |
| 2.6.1 | 0.5.11            | [![0.5.11](https://img.shields.io/badge/release-v0.5.11-orange)](https://github.com/Nxer/Twist-Space-Technology-Mod/releases/tag/0.4.30-GTNH2.6.0-final)       |      ❌      |
| 2.6.0 | 0.4.30            | [![0.4.30](https://img.shields.io/badge/release-v0.4.30_2.6.0-orange)](https://github.com/Nxer/Twist-Space-Technology-Mod/releases/tag/0.4.30-GTNH2.6.0-final) |      ❌      |
| 2.5.1 | 0.4.30            | [![0.4.30](https://img.shields.io/badge/release-v0.4.30_2.5.1-orange)](https://github.com/Nxer/Twist-Space-Technology-Mod/releases/tag/0.4.30-GTNH2.5.1-final) |      ❌      |
| 2.4.0 | 0.3.7<sup>*</sup> | [![0.3.7](https://img.shields.io/badge/release-v0.3.7-orange)](https://github.com/Nxer/Twist-Space-Technology-Mod/releases/tag/0.3.7-TheLast2.4.0Fitted)       |      ❌      |

* \* Additional requirements for 2.4.0:
  - `GTNH-Lanthanides` mod need version 0.11.0+
  - `GregTech` mod need version 5.09.44.03+

## Update this mod
When updating TST, reset `GregTech.lang` and the configuration files under `config/TwistSpaceTechnology/`.

### Configuration

**Check `Config.cfg` before tuning machines.** `Auto_Reset_Config_Files` defaults to `false`. When enabled, every startup of a `test` or `dirty` build resets the other settings, including per-machine values. The switch stays on until you turn it off. Release builds skip this reset.

| File under `config/TwistSpaceTechnology/` | Settings |
| --- | --- |
| `Machines.cfg` | Shared defaults, modular controllers, machine crafting switches and settings, including Bottled Chaos (`bottledchaos`) |
| `Thaumcraft.cfg` | Thaumcraft machines, research and recipes |
| `Systems.cfg` | Combat stats and space station |
| `DysonSphere.cfg` | Dyson Sphere crafting switch (`dsp.enabled`), launch, receivers, boosts and artificial star |
| `General.cfg` | Version, compatibility, recipes, local audio and diagnostics |
| `Config.cfg` | Persistent automatic reset switch |

Each machine’s `enabled` switch controls crafting of the controller and its dedicated hatches. Existing machines keep working. `EnableModularizedMachineSystem` in `Machines.cfg` controls crafting of modular machines and modules.
