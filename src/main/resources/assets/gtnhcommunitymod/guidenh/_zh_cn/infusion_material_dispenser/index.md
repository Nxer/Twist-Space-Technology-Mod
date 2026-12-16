---
navigation:
  title: 注魔分配器
  parent: /index.md
  position: 65
  icon: gregtech:gt.blockmachines:19075
item_ids:
  - gregtech:gt.blockmachines:19075
---

# 注魔分配器

分配器按**机主的研究进度**操作神秘时代的注魔祭坛. 注魔仍由**符文矩阵**完成, 源质供应和祭坛稳定性也和手动注魔时一样重要.

## 祭坛与基座

将控制器紧贴在已激活的符文矩阵上方. 从中央基座沿四个水平方向各数 4 格, 就是蓝图中的四个魔法机械方块位. 其中两处分别换成输入总线和输出总线.

分配器以符文矩阵为中心, 沿 X 和 Z 轴各向两侧扫描 12 格, 从下方 5 格扫到上方 10 格. 除中央一列外, 每列只认最下方的奥术基座. **每件材料各占一个基座**, 同种材料也不例外.

<details>
<summary>首次注魔演示 · 制作源质离散器</summary>

<GameScene width="400" height="250" interactive={true} allowLayerSlider={true} showGrid={false}>
  <ImportStructure src="gtnhcommunitymod:guidenh/assets/structures/infusion_altar.snbt" />
  <ImportPonder src="gtnhcommunitymod:guidenh/assets/ponder/infusion_altar_zh_cn.json" />
</GameScene>

1. 确认机主已完成源质离散器的研究, 为祭坛备好机械、人类、魔力和灵魂源质各 32 点.
2. 停用分配器, 清空所有基座. 使用一个普通输入总线, 在首格放入 **ME 二合一接口**, 后面依次放入僵尸之脑、炼金构材和 IV 电路各一个.
3. 启用分配器. 接口会落在中央基座上, 另三件材料分占三个外围基座. 注魔完成后, 从输出总线收取源质离散器.

图中的输出总线 (ME) 需要接入主网. 若想手动收取成品, 可以换成普通输出总线.

</details>

## 原料怎么又回来了?

如果整份原料从输出总线退回, 先核对中央物品和配方, 再检查机主是否完成了相应研究. 分配器每次注魔都会重新检查研究进度. 增减基座后, 可用螺丝刀右键控制器重新扫描.

准备好让 ME 网络接手了吗? 试试[自动化注魔](automation.md).
