---
navigation:
  title: 穿云尖塔
  parent: /index.md
  position: 70
  icon: gregtech:gt.blockmachines:19071
item_ids:
  - gregtech:gt.blockmachines:19071
---

# 穿云尖塔

穿云尖塔用源质合成复合要素. 在 NEI 中查看目标要素的穿云尖塔配方, 即可找到合成它所需的两种原料.

<GameScene width="400" height="240" interactive={true} allowLayerSlider={true} showGrid={false}>
  <ImportStructureLib controller="gregtech:gt.blockmachines:19071" />
</GameScene>

## 首次合成

只搭建塔身即可开机. 自动搭建时可启用 `chisel` 信道, 将 NEI 列出的凿子方块转换为所需样式.

1. 在化学惰性机械方块处安装普通能源仓、注魔供应器和源质输出仓. 整机基础耗电 1920 EU/t (EV), 不随并行数增加.
2. 将注魔供应器接入存有风和火的 ME 网络. 可以用[初源解离机](../primordial_disjunctus/index.md)供应原始源质.
3. 切换到**被动模式**, 在控制器左侧的**源质选择**中只选光明 (Lux).

未加装塔环且未超频时, 尖塔每 2 秒消耗风和火各 1 点, 向源质输出仓送出 1 点光明.

## 选择模式

| 模式 | 适合的用途 | 供料方式 |
| --- | --- | --- |
| 被动模式 | 持续生产选定的多种要素 | 注魔供应器提供原始源质 |
| 晶化源质模式 | 按物品样板加工 | 输入总线提供两种晶化源质 |
| 源质模式 | 用已有源质直接合成, 享受无损超频 | 一个注魔供应器提供两种源质 |

只有被动模式使用**源质选择**. 另两种模式会自行配对, 需要[分开投送不同配方的原料](automation.md).

加装[塔环](rings.md)可以提高三种模式的并行数.
