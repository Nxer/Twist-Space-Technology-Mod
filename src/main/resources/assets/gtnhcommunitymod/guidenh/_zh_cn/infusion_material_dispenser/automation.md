---
navigation:
  title: 自动化注魔
  parent: index.md
  position: 10
  icon: gregtech:gt.blockmachines:19075
---

# 自动化注魔

[注魔分配器](index.md)会把输入总线里的材料一次摆完. 即使连续制作同一种物品, 每次也只能送入**一份**配方. 材料刚上基座, 总线就空了, 此时注魔才刚开始.

想自己设计接线的话, 不妨先试着解答魔导手册里的两道谜题.

<details>
<summary>接线演示 · 一张样板同时发配物品和源质</summary>

蓝线接主网, 紫线接单独供电的子网. 图中用一对相邻的 ME 接口传递原料, 输出总线 (ME) 直接接回主网.

<GameScene width="400" height="250" interactive={true} allowLayerSlider={true} showGrid={false}>
  <ImportStructure src="gtnhcommunitymod:guidenh/assets/structures/infusion_altar.snbt" />
  <ImportStructure src="gtnhcommunitymod:guidenh/assets/structures/infusion_subnet.snbt" offsetZ={5} />
  <ImportPonder src="gtnhcommunitymod:guidenh/assets/ponder/infusion_subnet_zh_cn.json" />
</GameScene>

**一份原料, 两条去路**

1. 主网接口的输出面朝向子网接口. 从 NEI 将注魔配方导入加工样板, 中央物品会自动排在首格. 保留一份配方的用量, 源质直接写入样板.
2. 在子网的 ME 驱动器内只放 ME 源质存储元件. 将祭坛旁的注魔供应器接入子网, 符文矩阵就能从中吸取源质.
3. 将子网的 ME 存储总线贴在普通输入总线的正面, 把物品送给分配器.

若沿用发配**晶化源质**的旧样板, 可在子网加装源质离散器. 给源质元件留足空间, 以免晶化源质混入注魔材料.

**等成品回来再发下一份**

- 主网接口开启**阻挡模式**, 关闭**智能阻挡模式**. 后者会放行相同样板. 若主网装有样板优化矩阵, 也关闭此接口的**允许样板优化**.
- 子网接口的配置栏留空, 装入**高级阻挡卡**并选择**严格模式**. 只要子网中还有物品或源质, 主网接口就会等待.
- 在主网接口装入**锁定卡**, 将**锁定合成**设为**直到合成产物被返回**. 子网清空后, 接口仍会等样板指定的产物回到主网. 若主网还有别处送入同种产物, 也会计入返回量.

若祭坛退回的是原料, 接口会继续等成品. 暂停发配, 检查配方和机主的研究进度, 清理子网里的余料. 将锁定合成切到"从不"再切回原设置, 然后重试.

</details>
