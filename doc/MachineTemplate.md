# 多方块主机模板

复制 [TST_PatternMachineClass.java](TST_PatternMachineClass.java) 到 [common/machine](../src/main/java/com/Nxer/TwistSpaceTechnology/common/machine/)。

1. 全局替换文件名和类内的 `PatternMachineClass`（包括 `MACHINE_ID`）。例如替换为 `TrialSmelter` 后，文件名为 `TST_TrialSmelter.java`，ID 为 `TrialSmelter`。ID 只用英文字母、数字和下划线，忽略大小写后仍需唯一。保留内部类名 `Settings` 和 `Message`。
2. 修改 `#tr name`、模式名、参数和 Tooltip。示例用两套并行与速度参数处理同一张合金炉配方表。按实际机器调整结构、控制器偏移、仓位、贴图、配方表与署名。
3. 按[主机注册](#主机注册)示例注册控制器。主机和专属仓室始终注册，合成配方单独判断开关。
4. 运行 `./gradlew compileJava processResources test`。构建会生成配置注册表和中英文语言文件。首次启动后在 `config/TwistSpaceTechnology/Machines.cfg` 搜索机器名。

## 主机注册

在 [GTCMItemList](../src/main/java/com/Nxer/TwistSpaceTechnology/common/GTCMItemList.java) 枚举中加入 `TrialSmelter,`，然后在 [MachineLoader.loadMachines()](../src/main/java/com/Nxer/TwistSpaceTechnology/loader/MachineLoader.java) 中注册主机。

```java
GTCMItemList.TrialSmelter.set(new TST_TrialSmelter(19998)); // 示例编号，请换成未占用的 MetaTileEntity ID
```

`super(id, TEXT)` 生成注册名并读取 `#tr name`，放置时用 `super(name, TEXT)` 沿用注册名和文本。`MachineSettings` 默认生成 `enabled=true`，默认关闭时传入 `Crafting.DISABLED`。有额外依赖时在 `Settings` 内重写 `isCraftingEnabled(MachineConfig machines)`，参见[奇异物质聚合器](../src/main/java/com/Nxer/TwistSpaceTechnology/system/DysonSphereProgram/machines/TST_StrangeMatterAggregator.java)。迁移旧机器时沿用原编号和注册名。

在合成配方文件中静态导入 `TstConfig.isCraftingEnabled`。机器的运行配方正常加载。

```java
if (isCraftingEnabled(TST_TrialSmelter.class)) {
    // Add the controller and dedicated hatch crafting recipes here.
}
```

## 按需调整

- **单模式**　删除 `passive`、`tMachineModeIcons` 和 `getMachineModeIcons()`，让 `currentMode()` 返回 `settings().normal`。同步精简 Tooltip，删除自定义 GUI 或去掉模式图标绑定。
- **多模式**　图标按模式编号排列，父类根据图标数量判断模式数，默认读取 `mode.0`、`mode.1` 等名称。动态名称可重写 `getMachineModeName()`。
- **按等级解锁模式**　保留原有模式编号和图标顺序。参照[空间缩放仪](../src/main/java/com/Nxer/TwistSpaceTechnology/common/machine/GT_TileEntity_SpaceScaler.java) 实现 `ModeFilter.isMachineModeAvailable`，在 `checkProcessing()` 里复用同一条件。
- **专属参数**　搜索 `maxInputBuses`，可看到同一个值如何用于配置、成型检查和结构页提示。`atLeast(...)` 用于指导自动搭建，数量上限由 `checkMachine()` 里的 `checkHatchMax(...)` 检查。
- **速度倍率**　配置填 `2.0` 时，`TEXT.speed(...)` 显示 `200%`，`getSpeedBonus()` 返回耗时倍率 `0.5`。功耗倍率直接传给 `getEuModifier()`。
- **新增文本**　把 `#tr` 和两行翻译写在 `Message` 枚举项或 `createTooltip()` 中的调用正上方。`.addInfo(1, ...)` 和 `.addStructureInfo(1, ...)` 分别编号，使用正整数字面量。
- **状态显示**　搜索 `INPUT_BUS_COUNT`，可看到 GUI、Waila 和扫描仪共用同一条翻译。扫描仪保留 `Message.枚举项.scan(...)` 直接调用，构建工具据此生成客户端翻译键。

## 一个主机类，多台机器

[太空蜂箱](../src/main/java/com/Nxer/TwistSpaceTechnology/common/machine/TST_SpaceApiary.java) 的 MK-I 至 MK-IV 各有独立的主机编号和注册名。四个子类共用外层类的 `MACHINE_ID`、`Settings` 和 `Message`，在 `Machines.cfg` 里只生成一个 `spaceapiary` 分组。

以 MK-II 为例，`Settings` 里声明 `public final Tier mk2 = tier(2, 4096, 25);`，子类的 `apiaryTier()` 返回 `settings().mk2`。

| 内容 | 写法 |
| --- | --- |
| 系列名称与共用参数 | `#tr name` 提供分组标题。四级共用 `enabled`，处理时间等写在 `Settings` 里。 |
| 分级名称 | `mk2` 上方的 `#tr tier.2.name` 声明 MK-II 的名称。`tierSection(2)` 用它作小标题，返回的语言键存入 `mk2.nameKey`，由 MK-II 子类的构造方法读取。 |
| 分级参数 | 蜂箱的 `tier(...)` 按等级生成 `tier2Parallel` 和 `tier2Dna`，默认值分别为 `4096` 和 `25`。 |
| 共用文本 | GUI 共用 `Message.PROGRESS.tr()`。外层类的 `createTooltip()` 取 `var tier = apiaryTier();`，用 `tt.addInfo(10, tier.parallel)` 显示各级并行上限。 |
| 专属文本 | 按 `tier.number` 选择副标题。MK-II 的 `case 2 -> tt.addInfo(3);` 上方写 `#tr`，生成 `tooltip.info.03`。 |

## 物品 NBT 示例

以[熯焱高炉](../src/main/java/com/Nxer/TwistSpaceTechnology/common/machine/TST_SwelegfyrBlastFurnace.java) 为例，升级等级随物品保留，当前炉温在读档时恢复，拆机后不随物品保留。

| 时机 | 方法 | 熯焱的处理 |
| --- | --- | --- |
| 拆机掉落 | `setItemNBT` | 等级大于 1 时用 `setByte("mTier", controllerTier)` 写入物品。 |
| 查看物品 | `addAdditionalTooltipInformation` | 从 `stack.getTagCompound()` 读等级，二级时调用 `MachineTooltip.upgraded()`，在主机里指定金色。 |
| 重新放置 | `initDefaultModes` | 用 `getByte("mTier")` 恢复等级。物品没有 NBT 或缺少该键时按一级处理。 |
| 存档、读档 | `saveNBTData`、`loadNBTData` | 保存和恢复已放置主机的等级、炉温等运行数据。 |

覆盖这些方法时保留对应的 `super` 调用。GT 按主机编号缓存 `createTooltip()` 的结果，同一种控制器的不同物品栈可能有不同的 NBT，所以单件物品的提示放在 `addAdditionalTooltipInformation` 里。
