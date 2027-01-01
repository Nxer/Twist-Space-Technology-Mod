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

## Questbook

On GTNH 2.9.3, BetterQuesting loads the TST chapter maintained by [Aditya and contributors](https://github.com/AdityaVG13/Twist-Stuff) from the TST JAR. No files need to be copied. Worlds with a manually installed copy of the chapter switch to the bundled version on first load. Subsequent loads update the chapter only when its revision changes.

Builds use the commit in [gradle/questbook.version](gradle/questbook.version). To update the chapter, run `./gradlew updateQuestbook`, review the upstream changes, then run `./gradlew build` separately.

## Update this mod
While updating this mod, you need to:
* Reset the GT lang file `GregTech.lang`.
* Reset the config file `TwistSpaceTechnology.cfg`.

### Most parameters can be modified directly in the configuration file.
