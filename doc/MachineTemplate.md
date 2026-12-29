# 多方块主机模板

复制 [TST_PatternMachineClass.java](TST_PatternMachineClass.java) 到 [common/machine](../src/main/java/com/Nxer/TwistSpaceTechnology/common/machine/)，替换文件名和类内的 `PatternMachineClass`（保留内部类名 `Settings` 和 `Message`）。

- `MACHINE_ID` 仅允许 `[A-Za-z0-9_]+` 且忽略大小写全局唯一，同时作为配置分组、注册名（`Name<ID>`）和 `#tr` 相对键前缀（`tst.machine.<ID>.*`）。
- 修改后运行 `./gradlew compileJava processResources test`，自动生成配置注册表、消息键与双语 `.lang` 并执行校验。

## 注册约定

### 多方块主机

1. 在 [GTCMItemList](../src/main/java/com/Nxer/TwistSpaceTechnology/common/GTCMItemList.java) 加入枚举项，在 [MachineLoader.loadMachines()](../src/main/java/com/Nxer/TwistSpaceTechnology/loader/MachineLoader.java) 用未占用的 MetaTileEntity ID 注册：`GTCMItemList.PatternMachineClass.set(new TST_PatternMachineClass(19998));`。
2. 构造器用 `super(id, settings().text)`，放置构造器用 `super(name, settings().text)`。
3. **主机与专属仓室始终注册，伴生加工配方始终加载**；仅在添加主机与专属仓室的合成配方时判断 `TstConfig.isCraftingEnabled(MyMachine.class)`。

### 仓室与模块化组件

- 常规构造器采用 `(id, tier)`，在 `MachineLoader` 传入 `VoltageIndex` 常量；无法从等级推导的变体（如 `RackVariant`、`OverclockType`）由第三参传入，并在 `newMetaEntity` 保留变体与原注册名。
- 命名键：单一型号用 `#tr name`；按电压分级用 `TEXT.tierName(VN[tier])`（`#tr tier.uhv.name`）；按序号分级用 `TEXT.tierName(number)`（`#tr tier.1.name`）。
- 父类固定了注册等级时，用 `placementTier` 保存放置等级并覆写 `getTierForStructure()`。
- 有 `Settings` 的仓室复用 `settings().text`，其余声明 `private static final MachineText TEXT = new MachineText(MACHINE_ID);`。在 `getDescription()` / `getCustomTooltip()` 中用裸 `#tr` + `TEXT.info(n)` **实时取译文**（勿在构造器或静态字段缓存本地化文本）；GUI 键用 `#tr gui.*` + `TEXT.key("gui.*")`。

## Config 注册

主机 `Settings` 只放本体及伴生部件的合成开关和运行、结构参数。产线扩展、单步捷径等可选配方在 `config/recipe/RecipeConfig.java` 声明，统一写入 `Recipes.cfg`，诊断开关见 `DebugConfig`（`General.cfg` 的 `debug` 分组）。

构建期 AST 扫描自动注册所有 `public static final class Settings`（须提供 `public Settings(ConfigReader reader)`），无需手填注册表。通过 `TstConfig.machine(Settings.class)` 读取——**只在构造器或运行时方法里调用 `settings()`，不要放在 `static final` 字段初始化**（类加载可能早于配置读取）。

| `Settings` 基类 | 配置文件 | 系统级合成总开关 |
| --- | --- | --- |
| `MachineSettings` | `Machines.cfg` | 无 |
| `ModularMachineSettings` | `ModularMachines.cfg` | `modularizedmachinestuffs.EnableModularizedMachineSystem` |
| `DysonSphereMachineSettings` | `DysonSphere.cfg` | `dsp.enabled` |
| `ThaumcraftMachineSettings` | `Thaumcraft.cfg` | 无（神秘时代相关机器） |

- **单机合成开关**：`super(reader, MACHINE_ID)` 默认 `Crafting.ENABLED`（`enabled=true`）；传 `Crafting.DISABLED` 默认 `false`；传 `Crafting.ALWAYS` 省略单机开关，但仍受所属系统总开关和 `isCraftingEnabled` 覆写约束。
- **标准参数（写入 `Processing`，自动供父类与 Tooltip 联动）**：
  - `parallel(fallback, max)`、`speed(multiplier)`（耗时倍率 `1 / multiplier`）、`power(multiplier)`、`decimalPower(multiplier)`（共用 `euMultiplier`，返回十进制 `double` 避免配方取整误差）、`perfectOverclock(bool)`（自动联动 `cfg.tooltip()`）。
  - `mode(ConfigText, parallel, speed)` 按模式图标及 `#tr mode.0` 顺序声明，优先于整机并行/速度（越界回退模式 0）；单模式直接把样板里的 `mode(...)` 换为 `parallel(...)` / `speed(...)` 并删去 `getMachineModeIcons()` 即可。按等级解锁模式时，在 `ModeFilter.isMachineModeAvailable` 与 `checkProcessing()` 复用同一条件。
- **原值与自定义字段（不写入 `Processing`）**：带自定义键名的 `parallel(key, fallback, max)`、`speedValue(...)`、`perfectOverclockValue(...)` 以及 `MachineDefaults` / `ConfigSection` 上的其余类型化方法（`bool`、`integer`、`ticks`、`seconds`、`decimal`、`floating`、`positiveMultiplier`、`probability`、`enumValue`、`stringList`、`intArray` 等，由 IDE 补全）均只返回原值供自定义公式使用。
- **排版与校验规约**：字段声明顺序即写入顺序，共用参数放在首个 `mode` / `section` / `tierSection` 之前；说明统一用 `English | 中文`；`ticks`/`seconds` 仅附单位说明不自动换算；`intArray` 长度不少于默认值；`sharedWith(otherId)` 在标题并列两机名（共享参数需显式读取同一份 `Settings`）。

### 抽象父类共用参数（`MachineDefaults`）

无 `MACHINE_ID` / `Message` 的抽象父类可声明 `public static final class Settings extends MachineDefaults`，自动注册到 `Machines.cfg` 且不生成合成开关：

```java
public static final class Settings extends MachineDefaults {

    public Settings(ConfigReader reader) {
        super(reader, "PatternFurnaces", "Furnaces | 熔炉");
        power(1.33F);
    }
}
```

- **继承规则**：父类先于子类递归继承；子机声明优先，缺省沿继承链取最近的 `MachineDefaults`。通过 `cfg.processing` 读取继承后的有效参数，自定义字段在所属父类用 `TstConfig.machine(Settings.class)` 读取。
- **子机手填覆盖**：父类声明的 `I:parallel`、`D:speedMultiplier`、`D:euMultiplier`、`B:perfectOverclock` 只写在父类分组，玩家在子机分组手填同名键即可单独覆盖，删行恢复继承（并行沿用父类上限；`mode(...)` 子机不继承整机并行与速度）。
- **共享分组**：多个父类共用同一分组（如 `general`）时，仅由其中一个传入非空 heading，其字段自动排在最前。

## Tooltip 与相对本地化键

结构顺序：`addMachineType()` → `addControllerInfo()` → 副标题 → `addInfo(textSpace)` → 机制与数值 → 尾注 → `beginStructureBlock(SHAPE)`（传 `transpose` 前形状）→ 结构说明与仓位 → `toolTipFinisher()`。

- **入口统一**：有 `Settings` 的主机一律用 `cfg.tooltip()`；仅无独立配置的主机用 `TEXT.tooltip()`。
- **尾注联动**：整机 `perfectOverclock(...)` 为真时收尾自动补 `GT5U.MBTT.PerfectOC`；显式调用 `addPerfectOCInfo()` / `addPerfectOCInfo(boolean)` 优先（含 `false`）。条件无损改用 `perfectOverclockValue(...)` 并在正文写明解锁条件。支持凿子信道加 `addChiselChannelInfo()`；尾注按调用顺序共用一条分割线，紧邻手写分割线会自动复用。
- **GT5U 5.09.54.277 易错点**（其余官方辅助方法直接从 `cfg.tooltip().` 补全）：
  - `addStaticSpeedInfo(float)` 在本版会直接把实参格式化为百分比（传耗时倍率 `0.5f` 会显示 `50% Speed`）；需显示 `200%` 请用 `MachineText.percent(cfg.speedMultiplier)` 或 `cfg.text.speed(...)`。
  - `addStaticEuEffInfo` / `addStaticSteamEffInfo` 直接传倍率（`0.8f` → `80%`，`1.33f` → `133%`）。
  - `addMultiAmpHatchInfo()` 已废弃，改用 `addSupportMultiAmp()` / `addSupportLaser()` / `addSupportAny()`。
  - 动态副标题用 `addAnimatedSubtitle(staticText, supplier)`，不要用匿名子类绕过 `cfg.tooltip()`。
- **裸 `#tr` 与 `Message`**：
  - 在调用上方写裸 `#tr` + 双语译文；`addInfo(n, ...)` 与 `addStructureInfo(n, ...)` 各自从 `1` 编号且必须用正整数字面量；多参数用 `%1$s` / `%2$s` 显式定位以便中英文调换语序。
  - 数值格式化：`MachineText.percent(2f)` → `200%`，`MachineText.durationReduction(2f)` → `50%`；`cfg.text.speed(cfg.normal, cfg.passive)` 速度相同时自动折叠为单项。
  - GUI / Waila / 扫描仪共用 `Message` 枚举；扫描仪须保留直接调用 `Message.XXX.scan(...)`，构建任务据此生成 `.scan` 键。

## 常见扩展

- **一类多机**：外层类共享 `MACHINE_ID`、`Settings` 和 `Message`，各档子类分别注册 ID 与注册名；用 `#tr tier.2.name` 搭配 `tierSection(2)` 分组，带键名方法按档读取。
- **物品与方块 NBT**：GT 按主机 ID 缓存 `createTooltip()`，单件物品的动态提示放 `addAdditionalTooltipInformation`；物品形态状态走 `setItemNBT` / `initDefaultModes`，放置后状态走 `saveNBTData` / `loadNBTData`（覆写时保留 `super`）。
