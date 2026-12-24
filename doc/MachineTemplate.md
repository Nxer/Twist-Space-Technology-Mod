# 多方块主机模板

复制 [TST_PatternMachineClass.java](TST_PatternMachineClass.java) 到 [common/machine](../src/main/java/com/Nxer/TwistSpaceTechnology/common/machine/)。

1. 全局替换文件名和类内的 `PatternMachineClass`（包括 `MACHINE_ID`）。例如替换为 `TrialSmelter` 后，文件名为 `TST_TrialSmelter.java`，ID 为 `TrialSmelter`。ID 只用英文字母、数字和下划线，忽略大小写后仍需唯一。保留内部类名 `Settings` 和 `Message`。
2. 修改 `#tr name`、模式名、参数和 Tooltip。示例用两套并行与速度参数处理同一张合金炉配方表。按实际机器调整结构、控制器偏移、仓位、贴图、配方表与署名。
3. 在 [GTCMItemList](../src/main/java/com/Nxer/TwistSpaceTechnology/common/GTCMItemList.java) 声明物品，在 [MachineLoader](../src/main/java/com/Nxer/TwistSpaceTechnology/loader/MachineLoader.java) 分配独立的 MetaTileEntity 编号。用 `var cfg = TstConfig.machine(TST_PatternMachineClass.Settings.class)` 取得配置，主机注册和相关配方共用 `cfg.enabled`，注册显示名用 `TSTUtils.tr(cfg.nameKey)`。迁移旧机器时沿用原编号和注册名。
4. 运行 `./gradlew compileJava processResources test`。构建会生成配置注册表和中英文语言文件。首次启动后在 `config/TwistSpaceTechnology/Machines.cfg` 搜索机器名。

## 按需调整

- **单模式**　删除 `passive`、`totalMachineMode()` 和 `getMachineModeName()`，让 `currentMode()` 返回 `settings().normal`。图标返回空数组，同步精简 Tooltip，删除自定义 GUI 或去掉模式图标绑定。
- **按等级解锁模式**　保留原有模式编号和图标顺序。参照[空间缩放仪](../src/main/java/com/Nxer/TwistSpaceTechnology/common/machine/GT_TileEntity_SpaceScaler.java) 实现 `ModeFilter.isMachineModeAvailable`，在 `checkProcessing()` 里复用同一条件。
- **专属参数**　搜索 `maxInputBuses`，可看到同一个值如何用于配置、成型检查和结构页提示。`atLeast(...)` 用于指导自动搭建，数量上限由 `checkMachine()` 里的 `checkHatchMax(...)` 检查。
- **速度倍率**　配置填 `2.0` 时，`TEXT.speed(...)` 显示 `200%`，`getSpeedBonus()` 返回耗时倍率 `0.5`。功耗倍率直接传给 `getEuModifier()`。
- **新增文本**　把 `#tr` 和两行翻译写在 `Message` 枚举项或 `createTooltip()` 中的调用正上方。`.addInfo(1, ...)` 和 `.addStructureInfo(1, ...)` 分别编号，使用正整数字面量。
- **状态显示**　搜索 `INPUT_BUS_COUNT`，可看到 GUI、Waila 和扫描仪共用同一条翻译。扫描仪保留 `Message.枚举项.scan(...)` 直接调用，构建工具据此生成客户端翻译键。

## 物品 NBT 示例

以[熯焱高炉](../src/main/java/com/Nxer/TwistSpaceTechnology/common/machine/TST_SwelegfyrBlastFurnace.java) 为例，升级等级随物品保留，当前炉温在读档时恢复，拆机后不随物品保留。

| 时机 | 方法 | 熯焱的处理 |
| --- | --- | --- |
| 拆机掉落 | `setItemNBT` | 等级大于 1 时用 `setByte("mTier", controllerTier)` 写入物品。 |
| 查看物品 | `addAdditionalTooltipInformation` | 从 `stack.getTagCompound()` 读等级，二级时调用 `MachineTooltip.upgraded()`，在主机里指定金色。 |
| 重新放置 | `initDefaultModes` | 用 `getByte("mTier")` 恢复等级。物品没有 NBT 或缺少该键时按一级处理。 |
| 存档、读档 | `saveNBTData`、`loadNBTData` | 保存和恢复已放置主机的等级、炉温等运行数据。 |

覆盖这些方法时保留对应的 `super` 调用。GT 按主机编号缓存 `createTooltip()` 的结果，同一种控制器的不同物品栈可能有不同的 NBT，所以单件物品的提示放在 `addAdditionalTooltipInformation` 里。
