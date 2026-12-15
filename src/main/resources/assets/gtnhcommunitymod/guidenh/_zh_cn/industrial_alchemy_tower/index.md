---
navigation:
  title: 工业炼金塔
  parent: /index.md
  position: 80
  icon: gregtech:gt.blockmachines:19064
item_ids:
  - gregtech:gt.blockmachines:19064
---

# 工业炼金塔

工业炼金塔按机主已完成的研究批量处理坩埚配方. 同一种原料可以炼出不同的产物, 在 NEI 中查找目标产物对应的电路编号和源质用量.

<GameScene width="400" height="240" interactive={true} allowLayerSlider={true} showGrid={false}>
  <ImportStructureLib controller="gregtech:gt.blockmachines:19064" />
</GameScene>

## 首次炼金

自动搭建时可启用 `chisel` 信道, 将 NEI 列出的凿子方块自动转换为对应位置所需的样式.

在魔法机械方块处安装输入总线、输出总线、能源仓和注魔供应器. 将注魔供应器接入储存源质的 ME 网络, 把原料送入输入总线, 按 NEI 所示设置编程电路. **无需充能节点即可开机.**

每并行基础耗电 7680 EU/t (IV). 基础耗时从 30 秒起算, 配方每需要 1 点源质就增加 1 秒, 总计最多 60 秒.

## 源质扩散单元与并行

控制器上方平台内的源质扩散单元必须同级. 基础并行等于单元等级的五次方.

| 源质扩散单元 | 新手 | 学徒 | 大师 | 宗师 |
| --- | --- | --- | --- | --- |
| 基础并行 | 1 | 32 | 243 | 1024 |

若实际并行偏低, 先检查供电、原料数量和 ME 网络中的源质余量. 不同源质可由不同的注魔供应器提供, 同一种源质则需由一个供应器供足整批用量.

要缩短每批的耗时, 在塔底安装[充能节点](nodes.md). 风、火、混沌和秩序的读数都会影响炼金速度.

> [!TIP]
> 将魔导源质存储元件放入控制器可免除源质消耗. 若有英雄愿意留下自己的证明, 不妨也试一试...
