# 多方块主机模板

复制 [TST_PatternMachineClass.java](TST_PatternMachineClass.java) 到 [common/machine](../src/main/java/com/Nxer/TwistSpaceTechnology/common/machine/)，全局替换文件名和类内的 `PatternMachineClass`。保留内部类名 `Settings` 和 `Message`。

示例熔炉的 `MACHINE_ID` 同时用于配置分组、注册名和 `#tr` 相对键。ID 只用英文字母、数字和下划线，忽略大小写后仍需唯一。修改 `#tr name`、结构、控制器偏移、仓位、贴图、配方表和署名。

运行 `./gradlew compileJava processResources test` 生成并检查配置注册表和语言文件。首次启动后在 `config/TwistSpaceTechnology/` 下对应的配置文件中搜索机器名。

## 主机注册

在 [GTCMItemList](../src/main/java/com/Nxer/TwistSpaceTechnology/common/GTCMItemList.java) 枚举中加入 `PatternMachineClass,`，在 [MachineLoader.loadMachines()](../src/main/java/com/Nxer/TwistSpaceTechnology/loader/MachineLoader.java) 中注册。示例编号请换成未占用的 MetaTileEntity ID。

```java
GTCMItemList.PatternMachineClass.set(new TST_PatternMachineClass(19998));
```

`super(id, settings().text)` 生成注册名并读取 `#tr name`，放置时用 `super(name, settings().text)`。主机和专属仓室始终注册。仅在添加它们的合成配方时判断开关，运行配方照常加载。

```java
if (TstConfig.isCraftingEnabled(TST_PatternMachineClass.class)) {
    // Add the controller and dedicated hatch crafting recipes here.
}
```

## 仓室与模块化组件注册

- 常规构造器用 `(id, tier)`，在 `MachineLoader` 传入 `VoltageIndex` 的等级常量。单一型号用 `#tr name`，按电压分级用 `TEXT.tierName(VN[tier])` 对应 `#tr tier.uhv.name`，按序号分级用 `TEXT.tierName(number)` 对应 `#tr tier.1.name`。
- 能从等级确定的变体由类内推导。其余用第三参显式传入 `RackVariant`、`OverclockType` 等枚举。`newMetaEntity` 要保留变体和原注册名。
- 父类固定了注册等级时，用 `placementTier` 保存放置等级。`getTierForStructure()` 单独决定结构判定等级。
- 有独立配置的仓室复用 `settings().text`。无独立配置的仓室声明 `private static final MachineText TEXT = new MachineText(MACHINE_ID);`。在 `getDescription()` 或 `getCustomTooltip()` 里用裸 `#tr` 和 `TEXT.info(n)` 取当前译文。GUI 用 `#tr gui.parallel` 和 `TEXT.key("gui.parallel")`。

## Config 注册速查

构建时扫描主机里的 `public static final class Settings`。保留 `public Settings(ConfigReader reader)`、`super(reader, MACHINE_ID)` 和 `settings()`，由 `TstConfig.machine(Settings.class)` 获取已加载的配置。无需手填配置注册表。字段按 Java 初始化顺序写入文件，共用参数放在第一个模式或分级小标题之前。

| Settings 直接继承 | 配置文件 | 合成总开关 |
| --- | --- | --- |
| `MachineSettings` | `Machines.cfg` | 无 |
| `ModularMachineSettings` | `ModularMachines.cfg` | `modularizedmachinestuffs.EnableModularizedMachineSystem` |
| `DysonSphereMachineSettings` | `DysonSphere.cfg` | `dsp.enabled` |
| `ThaumcraftMachineSettings` | `Thaumcraft.cfg` | 无，适用于 `Style.INFUSION` |

`super(reader, MACHINE_ID, Crafting.DISABLED)` 可指定单机开关。省略第三参即 `Crafting.ENABLED`。二者都生成 `enabled`，默认值分别为 `false` 和 `true`。`Crafting.ALWAYS` 省去单机开关，所属系统的合成总开关和其他依赖仍生效。

### 父类共用参数

抽象父类可直接声明 `Settings extends MachineDefaults`。构建时自动注册到 `Machines.cfg`，省去 `MACHINE_ID`、机器名和合成开关。

```java
public static final class Settings extends MachineDefaults {

    public Settings(ConfigReader reader) {
        super(reader, "PatternFurnaces", "Furnaces | 熔炉");
        power(1.33F);
    }
}
```

标准并行、速度、功耗和无损超频优先使用子机声明，缺省时从最近的父类继承。共用功耗只生成一条 `D:euMultiplier`。玩家可以在子机分组手动添加同名项单独覆盖，删除后恢复继承。自定义字段在所属父类用 `TstConfig.machine(Settings.class)` 读取。

### 直接交给父类的参数

标准方法同时返回配置值并写入 `Processing`。需要显示数值时用字段接收，如 `public final float euMultiplier = power(0.8f);`。只供父类使用时可在构造器中直接调用。每个键只声明一次，父子类均未声明的参数沿用主机原值。

| 在 `Settings` 中声明 | 父类使用的值 |
| --- | --- |
| `parallel(64, 65536)` | 固定并行上限，默认 64，范围 1 至 65536 |
| `speed(2f)` | 返回速度倍率 2，传给处理逻辑的耗时倍率为 `1f / 2f` |
| `power(0.8f)` | 功耗倍率 0.8，直接作用于 EU/t |
| `decimalPower(0.8f)` | 与 `power` 共用 `euMultiplier`，另返回十进制转成的 `double`，适合配方功耗取整 |
| `perfectOverclock(true)` | 整机无损超频开关，同时联动 `cfg.tooltip()` |
| `mode(NORMAL, 64, 2f)` | 声明该模式的并行和速度，优先于整机并行和速度。越界时取模式 0 |

示例熔炉的两个模式共用合金炉配方表和功耗倍率。`mode(...)`、模式图标和 `#tr mode.0` 等名称按相同顺序排列，从 0 开始。按等级解锁时，在 `ModeFilter.isMachineModeAvailable` 和 `checkProcessing()` 中复用同一条件。

单模式可直接把示例的 `Settings` 换成下面这段。删掉模式图标和 `getMachineModeIcons()`，将 `getGui()` 的返回值改为 `new Gui(this)`。Tooltip 保留输入总线提示，改用 `.addStaticParallelInfo(cfg.parallel)`、`.addInfo(2, MachineText.percent(cfg.speedMultiplier))` 和 `.addStaticEuEffInfo(cfg.euMultiplier)`，同步替换对应的 `#tr`。记得导入 `com.Nxer.TwistSpaceTechnology.util.text.MachineText`。

```java
public static final class Settings extends MachineSettings {

    public Settings(ConfigReader reader) {
        super(reader, MACHINE_ID);
    }

    public final int parallel = parallel(64, 65536);
    public final float speedMultiplier = speed(2f);
    public final float euMultiplier = power(0.8f);
    public final boolean perfectOverclock = perfectOverclock(false);
    public final int maxInputBuses = integer("maxInputBuses", 4, 1, 23, "Input bus limit | 输入总线上限");
}
```

### 自定义公式和分组

以下方法只提供原值或调整配置排版。主机自行计算实际效果，Tooltip 也应描述相同条件。

| 方法 | 用法 |
| --- | --- |
| `parallel("tier2Parallel", 128, 65536)` | 自选键名，读取某档并行上限 |
| `speedValue(2f)`、`perfectOverclockValue(false)` | 读取速度倍率、无损开关，供结构或模式参与判断 |
| `parallelPerRing(8, 256)`、`parallelPerPiece(8, 256)` | 每环或每段的并行数 |
| `perfectOverclockPieces(4, 16)` | 解锁无损超频所需的段数 |
| `speedPerCoilTier(2f)`、`speedPerVoltageTier(2f)` | 每级线圈或电压的速度倍率，叠加方式由主机决定 |
| `tierSection(2)` | 以 `#tr tier.2.name` 设小标题并返回名称键 |
| `sharedWith(otherId)` | 在标题并列两台机器的名称。共享参数需显式读取同一份 `Settings` |

### ConfigSection 字段

通常按 `键名, 默认值, [最小值, 最大值,] 说明` 传参。范围包含两端，说明沿用 `English | 中文` 的格式。

| 方法 | 类型与约束 |
| --- | --- |
| `bool`、`enumValue` | 布尔值、枚举值。枚举常量名区分大小写 |
| `integer`、`longValue` | 有上下限的 `int`、`long` |
| `ticks`、`seconds` | 有上下限的整数，说明中附单位，读取时不换算 |
| `decimal`、`floating` | 有限的 `double`、`float`，可选上下限 |
| `positiveMultiplier`、`probability` | 正倍率 `float`、0 至 1 的概率 `double` |
| `stringList`、`intArray` | 用 `String[]`、`int[]` 作默认值，返回只读列表。整数列表需指定元素范围，长度至少为默认长度 |
| `section("Limits | 限制")` | 给下一个字段加小标题，仍在当前分组内 |

## Tooltip 与官方键速查

普通页按 `addMachineType()` → `addControllerInfo()` → 副标题 → `addInfo(textSpace)` → 机制和数值 → 尾注排列。接着用 `beginStructureBlock(SHAPE)` 开始结构页，传入 `transpose` 前的形状。结构提示和仓位写完后调用一次 `toolTipFinisher()`。

- `var cfg = settings();` 后从 `cfg.tooltip()` 开始。整机 `perfectOverclock(...)` 为真时，收尾自动补 GT 的 `GT5U.MBTT.PerfectOC`。已手动调用 `addPerfectOCInfo()` 或 `addPerfectOCInfo(boolean)` 时以手动选择为准，包括显式传 `false`。
- 结构、线圈或模式参与判断时用 `perfectOverclockValue(...)`。它不会自动加尾注。只在整机无条件开启时调用 `tt.addPerfectOCInfo()`，否则在正文写明解锁条件。
- 支持凿子信道时加 `addChiselChannelInfo()`。两种尾注按调用顺序共用一条分割线，紧邻的手写分割线会复用，无尾注时无需占位。GT 自己的 Shift 提示保留原样。
- 没有 `Settings` 时用 `TEXT.tooltip()`，只处理文本和显式尾注。

### GT5U 5.09.54.277 常用方法

`tier` 传 `gregtech.api.util.tooltip.TooltipTier`，如 `TooltipTier.VOLTAGE` 或 `TooltipTier.COIL`。官方方法自带文本和颜色，无需另写 `#tr`。

| 方法 | 显示内容 |
| --- | --- |
| `addStaticParallelInfo(n)`、`addDynamicParallelInfo(n, tier)` | 固定并行、每级增加的并行 |
| `addVoltageParallelInfo(n)`、`addDynamicMultiplicativeParallelInfo(n, tier)` | 每电压等级增加的并行、每级并行倍率 |
| `addStaticSpeedInfo(float)` | GT 注释约定传 `ProcessingLogic` 的耗时倍率 `1f / speedMultiplier`，注意下方版本差异 |
| `addDynamicSpeedBonusInfo(x, tier)`、`addDynamicSpeedInfo(x, tier)` | 每级速度加成、按等级给出的速度 |
| `addStaticEuEffInfo(float)`、`addDynamicEuEffInfo(x, tier)` | 前者直接传 `euMultiplier`，后者传每级功耗减免 |
| `addBulkMachineInfo(n, speed, eu)` | 每电压等级并行、速度、功耗三行 |
| `addStaticSteamEffInfo(x)`、`addSteamBulkMachineInfo(n, speed, steam)` | 蒸汽消耗，或固定并行、速度、蒸汽消耗三行 |
| `addSupportMultiAmp()`、`addSupportLaser()`、`addSupportAny()` | 支持多安、激光或两者。`addMultiAmpHatchInfo()` 已废弃 |
| `addGlassEnergyLimitInfo()`、`addNoTierSkips()`、`addMaxTierSkips(n)`、`addUnlimitedTierSkips()` | 普通页的玻璃与能源等级限制、跳级规则 |
| `addEnergyHatchGlassTier()`、`addMinGlassForLaser(t)`、`addTierNote(text)` | 结构页的玻璃等级提示，`t` 为最低电压等级编号 |
| `addPerfectOCInfo()` | 普通页无损超频尾注 |

**速度与功耗**　这版 GT 实际将 `addStaticSpeedInfo` 的实参直接格式化为百分比。速度 2 倍时，处理逻辑用 `0.5f`，传入该值会显示 `50% Speed`。要明确显示 `200%`，用 `MachineText.percent(cfg.speedMultiplier)` 或示例的 `cfg.text.speed(...)`。功耗 80% 直接用 `addStaticEuEffInfo(0.8f)`。

### 相对键与数值

在调用上方写裸 `#tr` 和两行翻译。`addInfo(1, ...)` 和 `addStructureInfo(1, ...)` 各自从 1 编号，使用正整数字面量。多参数用 `%1$s`、`%2$s` 指定位置，翻译可调换顺序，Java 传参顺序保持一致。

```java
// #tr
// # Smelts %1$s items in %2$s seconds.
// #zh_CN 每 %2$s 秒熔炼 %1$s 个物品.
tt.addInfo(4, items, seconds);
```

- `MachineText.percent(2f)` 得到 `200%`，`MachineText.durationReduction(2f)` 按 `1 - 1 / 速度倍率` 得到 `50%`。
- `cfg.text.speed(cfg.normal, cfg.passive)` 在速度相同时只显示一次，不同时按模式顺序列出百分比和模式名。
- GUI、Waila 和扫描仪共用 `Message.INPUT_BUS_COUNT`。扫描仪保留 `Message.INPUT_BUS_COUNT.scan(...)` 的直接调用，构建工具据此生成客户端翻译键。

## 示例熔炉的可选扩展

**一类多机**　如果要做 MK-I 和 MK-II，两台主机分别注册编号和注册名，在外层类共用 `MACHINE_ID`、`Settings` 和 `Message`。`#tr name` 提供系列名。以 MK-II 为例，`#tr tier.2.name` 声明分级名称，`tierSection(2)` 用它作配置小标题并返回名称键。带键名的 `parallel("tier2Parallel", 128, 65536)` 只读取该级参数，由子类选择对应值，供运行和 Tooltip 共用。

**物品 NBT**　如果熔炉升级后要随物品保留等级，在 `setItemNBT` 写入等级，在 `initDefaultModes` 恢复。单件物品的等级提示放在 `addAdditionalTooltipInformation`，GT 会按主机编号缓存 `createTooltip()`。已放置主机的状态用 `saveNBTData` 和 `loadNBTData` 保存、恢复。覆盖时保留对应的 `super` 调用。
