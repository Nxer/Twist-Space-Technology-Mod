---
navigation:
  title: 工业注魔矩阵
  parent: /index.md
  position: 85
  icon: gregtech:gt.blockmachines:19047
item_ids:
  - gregtech:gt.blockmachines:19047
---

# 工业注魔矩阵

工业注魔矩阵按机主已完成的研究批量注魔. 在 NEI 中查看支持的配方和每次注魔所需的源质.

<GameScene width="400" height="240" interactive={true} allowLayerSlider={true} showGrid={false}>
  <ImportStructureLib controller="gregtech:gt.blockmachines:19047" />
</GameScene>

## 首次注魔

在魔法机械方块处安装输入总线、输出总线、能源仓和注魔供应器. 将注魔供应器接入储存源质的 ME 网络, 把中心材料和周围基座的材料送入输入总线. **无需充能节点即可开机.**

## 源质扩散单元与并行

全机使用同一级别的源质扩散单元. 更换整套单元即可提高基础并行.

| 源质扩散单元 | 新手 | 学徒 | 大师 | 宗师 |
| --- | --- | --- | --- | --- |
| 基础并行 | 32 | 64 | 128 | 256 |

若实际并行偏低, 先检查供电和电源控制面板的并行上限, 再检查源质. 不同源质可以分别供给, 同一种源质必须由一个注魔供应器供足整批用量.

例如, 每次注魔需要 10 点火源质, 两个供应器分别能提供 80 点和 50 点火源质. 其他条件满足时, 这批最多完成 **8 次**注魔.

要加快单次注魔, 在矩阵外围的高级节点稳定器和节点换能器之间安装[充能节点](nodes.md).

> [!TIP]
> 将魔导源质存储元件放入控制器可免除源质消耗. 不过, 若放入的是某位英雄的证明, 或许会发生一点不可思议的变化...
