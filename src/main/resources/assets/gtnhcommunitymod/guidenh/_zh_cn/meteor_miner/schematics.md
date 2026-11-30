---
navigation:
  title: 矿机设计图
  parent: index.md
  position: 10
  icon: TwistSpaceTechnology:MetaItem01:45
item_ids:
  - TwistSpaceTechnology:MetaItem01:45
  - TwistSpaceTechnology:MetaItem01:46
  - TwistSpaceTechnology:MetaItem01:47
---

# 矿机设计图

把与结构等级相同的设计图放入[矿机控制器](index.md). 结构等级决定激光每次开采的范围和可用的时运.

<ItemImage id="TwistSpaceTechnology:MetaItem01:45" scale="2" />
<ItemImage id="TwistSpaceTechnology:MetaItem01:46" scale="2" />
<ItemImage id="TwistSpaceTechnology:MetaItem01:47" scale="2" />

| 设计图 | 每次开采 | 时运 | 每次超频的耗时除数 |
| --- | --- | --- | --- |
| T1 | 一个方块 | 默认无时运 | 4 |
| T2 | 一行 | III | 2 |
| T3 | 一整层 | IV | √2 |

基础周期为 40 tick, 每次超频的功率倍率为 4. 周期向上取整至整 tick, 最短为 1 tick. 与未曾存在之星联动时也使用表中的超频规则.

## 给一级矿机加上时运

在控制器下方安装 **ULV 输入总线**, 将一把镐放入其中. 炽心镐提供时运 I, 约束之镐提供时运 II, 泰拉粉碎者提供时运 III. 二级和三级矿机自带表中的时运.
