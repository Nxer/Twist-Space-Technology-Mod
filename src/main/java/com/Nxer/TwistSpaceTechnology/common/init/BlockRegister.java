package com.Nxer.TwistSpaceTechnology.common.init;

import static com.Nxer.TwistSpaceTechnology.TwistSpaceTechnology.RESOURCE_ROOT_ID;
import static com.Nxer.TwistSpaceTechnology.common.init.TstBlocks.BlockArcaneHole;
import static com.Nxer.TwistSpaceTechnology.common.init.TstBlocks.BlockEyeOfWoodRender;
import static com.Nxer.TwistSpaceTechnology.common.init.TstBlocks.BlockLargeSolarBoilerRender;
import static com.Nxer.TwistSpaceTechnology.common.init.TstBlocks.BlockStar;
import static com.Nxer.TwistSpaceTechnology.common.init.TstBlocks.MetaBlock01;
import static com.Nxer.TwistSpaceTechnology.common.init.TstBlocks.MetaBlockCasing01;
import static com.Nxer.TwistSpaceTechnology.common.init.TstBlocks.MetaBlockCasing02;
import static com.Nxer.TwistSpaceTechnology.common.init.TstBlocks.MetaBlockGlass01;
import static com.Nxer.TwistSpaceTechnology.common.init.TstBlocks.MetaBlockGlow01;
import static com.Nxer.TwistSpaceTechnology.common.init.TstBlocks.NuclearReactorBlock;
import static com.Nxer.TwistSpaceTechnology.common.init.TstBlocks.PhotonControllerUpgrade;
import static com.Nxer.TwistSpaceTechnology.common.init.TstBlocks.SpaceStationAntiGravityBlock;
import static com.Nxer.TwistSpaceTechnology.common.init.TstBlocks.SpaceStationStructureBlock;

import com.Nxer.TwistSpaceTechnology.common.GTCMItemList;
import com.Nxer.TwistSpaceTechnology.common.block.BlockBallLightningRender;
import com.Nxer.TwistSpaceTechnology.common.block.BlockPowerChair;
import com.Nxer.TwistSpaceTechnology.common.entity.TileEntityLaserBeacon;
import com.Nxer.TwistSpaceTechnology.common.item.blockItem.TstMetaBlockItem;
import com.Nxer.TwistSpaceTechnology.common.material.MaterialsTST;
import com.Nxer.TwistSpaceTechnology.common.tile.BallLightningRenderTile;
import com.Nxer.TwistSpaceTechnology.common.tile.TileArcaneHole;
import com.Nxer.TwistSpaceTechnology.common.tile.TileEyeOfWoodRender;
import com.Nxer.TwistSpaceTechnology.common.tile.TileLargeSolarBoilerRender;
import com.Nxer.TwistSpaceTechnology.common.tile.TileMiracleTopRender;
import com.Nxer.TwistSpaceTechnology.common.tile.TilePowerChair;
import com.Nxer.TwistSpaceTechnology.common.tile.TileStar;
import com.Nxer.TwistSpaceTechnology.common.tile.TileStarContainment;
import com.Nxer.TwistSpaceTechnology.config.Config;
import com.Nxer.TwistSpaceTechnology.util.TSTUtils;

import cpw.mods.fml.common.registry.GameRegistry;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.IIconContainer;
import gregtech.common.blocks.BlockMetal;

// spotless:off
public class BlockRegister {

    public static void registryBlocks() {

        GameRegistry.registerBlock(MetaBlock01, TstMetaBlockItem.class, MetaBlock01.unlocalizedName);

        GameRegistry.registerBlock(TstBlocks.CondensedStarCore, TstMetaBlockItem.class, TstBlocks.CondensedStarCore.unlocalizedName);
        GameRegistry.registerTileEntity(TileStarContainment.class, "TSTStarContainment");
        GameRegistry.registerBlock(BlockBallLightningRender.INSTANCE, null, "BallLightningRender");
        GameRegistry.registerTileEntity(BallLightningRenderTile.class, "TSTBallLightningRender");

        GameRegistry
            .registerBlock(TstBlocks.MetaBlockCasing01, TstMetaBlockItem.class, MetaBlockCasing01.unlocalizedName);

        GameRegistry.registerBlock(MetaBlockCasing02, TstMetaBlockItem.class, MetaBlockCasing02.unlocalizedName);

        GameRegistry.registerBlock(MetaBlockGlass01, TstMetaBlockItem.class, MetaBlockGlass01.unlocalizedName);

        GameRegistry.registerBlock(MetaBlockGlow01, TstMetaBlockItem.class, MetaBlockGlow01.unlocalizedName);

        GameRegistry
            .registerBlock(PhotonControllerUpgrade, TstMetaBlockItem.class, PhotonControllerUpgrade.unlocalizedName);

        GameRegistry.registerBlock(
            TstBlocks.SpaceTimeOscillator,
            TstMetaBlockItem.class,
            TstBlocks.SpaceTimeOscillator.unlocalizedName);
        GameRegistry.registerBlock(
            TstBlocks.SpaceTimeConstraintor,
            TstMetaBlockItem.class,
            TstBlocks.SpaceTimeConstraintor.unlocalizedName);
        GameRegistry.registerBlock(
            TstBlocks.SpaceTimeMerger,
            TstMetaBlockItem.class,
            TstBlocks.SpaceTimeMerger.unlocalizedName);
        GameRegistry.registerBlock(
            TstBlocks.StabilisationFieldGenerator,
            TstMetaBlockItem.class,
            TstBlocks.StabilisationFieldGenerator.unlocalizedName);
        GameRegistry.registerBlock(
            TstBlocks.EnergySustainmentMatrix,
            TstMetaBlockItem.class,
            TstBlocks.EnergySustainmentMatrix.unlocalizedName);
        GameRegistry.registerBlock(
            TstBlocks.BottledChaosCapacity,
            TstMetaBlockItem.class,
            TstBlocks.BottledChaosCapacity.unlocalizedName);

        if (Config.activateMegaSpaceStation) {
            GameRegistry.registerBlock(
                SpaceStationStructureBlock,
                TstMetaBlockItem.class,
                SpaceStationStructureBlock.unlocalizedName);
            GameRegistry.registerBlock(
                SpaceStationAntiGravityBlock,
                TstMetaBlockItem.class,
                SpaceStationAntiGravityBlock.unlocalizedName);
            GameRegistry
                .registerBlock(NuclearReactorBlock, TstMetaBlockItem.class, NuclearReactorBlock.unlocalizedName);
        }

        GameRegistry.registerBlock(BlockArcaneHole, "BlockArcaneHole");

        GameRegistry
            .registerBlock(TstBlocks.BlockPowerChair, BlockPowerChair.ItemBlockPowerChair.class, "BlockPowerChair");
        GameRegistry.registerBlock(BlockStar, BlockStar.unlocalizedName);
        GameRegistry.registerTileEntity(TileStar.class, "StarRender");
        GameRegistry.registerBlock(BlockEyeOfWoodRender, BlockEyeOfWoodRender.unlocalizedName);
        GameRegistry.registerTileEntity(TileEyeOfWoodRender.class, "EyeOfWoodRender");
        GameRegistry.registerTileEntity(TilePowerChair.class, "TilePowerChair");
        GameRegistry.registerTileEntity(TileArcaneHole.class, "TileArcaneHole");
        GameRegistry.registerTileEntity(TileEntityLaserBeacon.class, "MeteorMinerRenderer");
        GameRegistry.registerBlock(BlockLargeSolarBoilerRender, BlockLargeSolarBoilerRender.unlocalizedName);
        GameRegistry.registerTileEntity(TileLargeSolarBoilerRender.class, "TileLargeSolarBoilerRender");
        GameRegistry.registerBlock(TstBlocks.BlockMiracleTopRender, "BlockMiracleTopRender");
        GameRegistry.registerTileEntity(TileMiracleTopRender.class, "TileMiracleTopRender");
        GameRegistry.registerBlock(TstBlocks.TimeBendingSpeedRune, "TimeBendingSpeedRune");
    }

    public static void registryBlockContainers() {

        // #tr tile.tst.condensed_star_core.0.name
        // # Condensed Star Core
        // #zh_CN 凝缩星核
        GTCMItemList.CondensedStarCore.set(TstBlocks.CondensedStarCore.registerVariant(0));

        // #tr tile.tst.MetaBlock01.0.name
        // # Test Block
        // #zh_CN 测试方块
        GTCMItemList.TestMetaBlock01_0.set(MetaBlock01.registerVariant(0));

        // #tr tile.tst.MetaBlockCasing01.0.name
        // # Test Casing
        // #zh_CN Test Casing
        GTCMItemList.TestCasing.set(MetaBlockCasing01.registerVariant(0));

        // #tr tile.tst.MetaBlockCasing01.1.name
        // # High Power Radiation Proof Casing
        // #zh_CN 高能防辐射机械方块
        GTCMItemList.HighPowerRadiationProofCasing.set(
            MetaBlockCasing01.registerVariantWithTooltips(
                1,
                // #tr tile.tst.MetaBlockCasing01.1.tooltip.01
                // # Constrained the overflowing energy
                // #zh_CN {\GREEN}约束住了外溢的能量{\GRAY}.
                new String[] { TSTUtils.tr("tile.tst.MetaBlockCasing01.1.tooltip.01"),
                    // #tr tile.tst.MetaBlockCasing01.1.tooltip.02
                    // # The power levels are still rising!!!
                    // #zh_CN {\BOLD}{\AQUA}能量仍在上升!!!
                    TSTUtils.tr("tile.tst.MetaBlockCasing01.1.tooltip.02") }));

        // #tr tile.tst.MetaBlockCasing01.2.name
        // # Advanced High Power Coil Block
        // #zh_CN 进阶高能线圈
        GTCMItemList.AdvancedHighPowerCoilBlock.set(
            MetaBlockCasing01.registerVariantWithTooltips(
                2,
                // #tr tile.tst.MetaBlockCasing01.2.tooltip.01
                // # Constrained the overflowing energy
                // #zh_CN {\BLUE}电流涌动于其中.
                new String[] { TSTUtils.tr("tile.tst.MetaBlockCasing01.2.tooltip.01"),
                    // #tr tile.tst.MetaBlockCasing01.2.tooltip.02
                    // # The power levels are still rising!!!
                    // #zh_CN {\AQUA}目中闪烁雷霆.
                    TSTUtils.tr("tile.tst.MetaBlockCasing01.2.tooltip.02") }));

        // #tr tile.tst.MetaBlockCasing01.3.name
        // # Parallelism Casing Mark 0
        // #zh_CN 初等处理阵列并行机械方块

        // #tr tile.tst.MetaBlockCasing01.3.tooltip.01
        // # Well, look, it's multiprocessing!
        // #zh_CN 哦, 你看, 这个东西可以多线程

        // #tr tile.tst.MetaBlockCasing01.3.tooltip.02
        // # 2 in 1
        // #zh_CN 使用该方块组成附加结构后每个小机器提供2并行
        GTCMItemList.ParallelismCasing0.set(
            MetaBlockCasing01.registerVariantWithTooltips(
                3,
                new String[] { TSTUtils.tr("tile.tst.MetaBlockCasing01.3.tooltip.01"),
                    TSTUtils.tr("tile.tst.MetaBlockCasing01.3.tooltip.02") }));

        // #tr tile.tst.MetaBlockCasing01.4.name
        // # Parallelism Casing Mark 1
        // #zh_CN 进阶处理阵列并行机械方块

        // #tr tile.tst.MetaBlockCasing01.4.tooltip.01
        // # More processors!
        // #zh_CN 更多的处理器!

        // #tr tile.tst.MetaBlockCasing01.4.tooltip.02
        // # 4 in 1
        // #zh_CN 使用该方块组成附加结构后每个小机器提供4并行
        GTCMItemList.ParallelismCasing1.set(
            MetaBlockCasing01.registerVariantWithTooltips(
                4,
                new String[] { TSTUtils.tr("tile.tst.MetaBlockCasing01.4.tooltip.01"),
                    TSTUtils.tr("tile.tst.MetaBlockCasing01.4.tooltip.02") }));

        // #tr tile.tst.MetaBlockCasing01.5.name
        // # Parallelism Casing Mark 2
        // #zh_CN 高能处理阵列并行机械方块

        // #tr tile.tst.MetaBlockCasing01.5.tooltip.01
        // # C10K!
        // #zh_CN C10K!

        // #tr tile.tst.MetaBlockCasing01.5.tooltip.02
        // # 8 in 1
        // #zh_CN 使用该方块组成附加结构后每个小机器提供8并行
        GTCMItemList.ParallelismCasing2.set(
            MetaBlockCasing01.registerVariantWithTooltips(
                5,
                new String[] { TSTUtils.tr("tile.tst.MetaBlockCasing01.5.tooltip.01"),
                    TSTUtils.tr("tile.tst.MetaBlockCasing01.5.tooltip.02") }));

        // #tr tile.tst.MetaBlockCasing01.6.name
        // # Parallelism Casing Mark 3
        // #zh_CN 超能处理阵列并行机械方块

        // #tr tile.tst.MetaBlockCasing01.6.tooltip.01
        // # The whole base relies on you!
        // #zh_CN 整个基地都靠你了! 前方狗屎警告.

        // #tr tile.tst.MetaBlockCasing01.6.tooltip.02
        // # 1024 in 1
        // #zh_CN 使用该方块组成附加结构后每个小机器提供1024并行
        GTCMItemList.ParallelismCasing3.set(
            MetaBlockCasing01.registerVariantWithTooltips(
                6,
                new String[] { TSTUtils.tr("tile.tst.MetaBlockCasing01.6.tooltip.01"),
                    TSTUtils.tr("tile.tst.MetaBlockCasing01.6.tooltip.02") }));

        // #tr tile.tst.MetaBlockCasing01.7.name
        // # Parallelism Casing Mark 4
        // #zh_CN 寰宇处理阵列并行机械方块

        // #tr tile.tst.MetaBlockCasing01.7.tooltip.01
        // # Power of MAX.
        // #zh_CN MAX之力, 宇宙的尽头不过如此.

        // #tr tile.tst.MetaBlockCasing01.7.tooltip.02
        // # 2048 in 1
        // #zh_CN 一台能顶2048台撒! 肥料就用金坷垃!
        GTCMItemList.ParallelismCasing4.set(
            MetaBlockCasing01.registerVariantWithTooltips(
                7,
                new String[] { TSTUtils.tr("tile.tst.MetaBlockCasing01.7.tooltip.01"),
                    TSTUtils.tr("tile.tst.MetaBlockCasing01.7.tooltip.02") }));

        // #tr tile.tst.MetaBlockCasing01.8.name
        // # Anti-Magnetic Casing
        // #zh_CN 抗磁机械方块
        GTCMItemList.AntiMagneticCasing.set(MetaBlockCasing01.registerVariant(8));

        // #tr tile.tst.MetaBlockCasing01.9.name
        // # Reinforced Stone Brick Casing
        // #zh_CN 强化石砖机械方块

        // #tr tile.tst.MetaBlockCasing01.9.tooltip
        // # Just a stone?
        // #zh_CN 只是块石头?
        GTCMItemList.ReinforcedStoneBrickCasing.set(
            MetaBlockCasing01
                .registerVariantWithTooltips(9, new String[] { TSTUtils.tr("tile.tst.MetaBlockCasing01.9.tooltip") }));

        // #tr tile.tst.MetaBlockCasing01.10.name
        // # Composite Farm Casing
        // #zh_CN 复合农场机械方块

        // #tr tile.tst.MetaBlockCasing01.10.tooltip
        // # A force stronger than four combined.
        // #zh_CN 一个更比四个强
        GTCMItemList.CompositeFarmCasing.set(
            MetaBlockCasing01
                .registerVariantWithTooltips(10, new String[] { TSTUtils.tr("tile.tst.MetaBlockCasing01.10.tooltip") }));

        // #tr tile.tst.MetaBlockCasing01.11.name
        // # Dense Particle Constraint Casing
        // #zh_CN 致密粒子约束机械方块
        GTCMItemList.DenseCyclotronOuterCasing.set(MetaBlockCasing01.registerVariant(11));

        // #tr tile.tst.MetaBlockCasing01.12.name
        // # Compact Particle Acceleration Coil
        // #zh_CN 压缩粒子加速线圈
        GTCMItemList.CompactCyclotronCoil.set(MetaBlockCasing01.registerVariant(12));

        // #tr tile.tst.MetaBlockCasing01.13.name
        // # Aseptic Greenhouse Casing
        // #zh_CN 无菌温室机械方块

        // #tr tile.tst.MetaBlockCasing01.13.tooltip
        // # Absolutely Clean!
        // #zh_CN 一尘不染!
        GTCMItemList.AsepticGreenhouseCasing.set(
            MetaBlockCasing01
                .registerVariantWithTooltips(13, new String[] { TSTUtils.tr("tile.tst.MetaBlockCasing01.13.tooltip") }));

        // #tr tile.tst.MetaBlockCasing01.14.name
        // # Load-Bearing Concrete Casing
        // #zh_CN 承重混凝土机械方块
        GTCMItemList.LoadBearingConcreteCasing.set(MetaBlockCasing01.registerVariant(14));

        // #tr tile.tst.MetaBlockCasing01.15.name
        // # Swelegfyr Casing
        // #zh_CN 熯焱机械方块

        // #tr tile.tst.MetaBlockCasing01.15.tooltip
        // # {\GOLD}Withstands the inferno!
        // #zh_CN {\GOLD}御火而生!
        GTCMItemList.SwelegfyrCasing.set(
            MetaBlockCasing01.registerVariantWithTooltips(15, new String[] { TSTUtils.tr("tile.tst.MetaBlockCasing01.15.tooltip") }));

        // #tr tile.tst.MetaBlockCasing02.0.name
        // # Gore Casing
        // #zh_CN 凝血机械方块
        GTCMItemList.BloodyCasing1.set(MetaBlockCasing02.registerVariant(0));

        // #tr tile.tst.MetaBlockCasing02.1.name
        // # Ichor Draconic Block
        // #zh_CN 血腥龙块
        GTCMItemList.BloodyCasing2.set(MetaBlockCasing02.registerVariant(1));

        // #tr tile.tst.MetaBlockCasing02.2.name
        // # Iridium-Reinforced Neutronium Casing
        // #zh_CN 铱强化中子机械方块
        GTCMItemList.ReinforcedIridiumAlloyCasing.set(MetaBlockCasing02.registerVariant(2));

        // #tr tile.tst.MetaBlockCasing02.3.name
        // # Borophene-Based Nanowire Composite Thermal Conductive Casing
        // #zh_CN 硼烯基纳米线复合导热外壳
        GTCMItemList.BoropheneBasedNanowireCompositeThermalConductiveCasing.set(MetaBlockCasing02.registerVariant(3));

        // #tr tile.tst.MetaBlockCasing02.4.name
        // # Neutronium Pipe Casing
        // #zh_CN 中子管道方块
        GTCMItemList.NeutroniumPipeCasing.set(MetaBlockCasing02.registerVariant(4));

        // #tr tile.tst.MetaBlockCasing02.5.name
        // # Mechanically Enhanced Obsidian
        // #zh_CN 机械强化黑曜石
        GTCMItemList.MechanicallyEnhancedObsidian.set(MetaBlockCasing02.registerVariant(5));

        // #tr tile.tst.MetaBlockCasing02.6.name
        // # Environmental Isolation Casing
        // #zh_CN 环境隔离机械方块

        // #tr tile.tst.MetaBlockCasing02.6.tooltip
        // # Isolates external influences to maintain stable internal conditions.
        // #zh_CN 隔绝外界影响, 维持稳定的内部环境.
        GTCMItemList.EnvironmentalIsolationCasing.set(
            MetaBlockCasing02
                .registerVariantWithTooltips(6, new String[] { TSTUtils.tr("tile.tst.MetaBlockCasing02.6.tooltip") }));

        // #tr tile.tst.MetaBlockCasing02.7.name
        // # Cryogenic Cooling Casing
        // #zh_CN 低温冷却机械方块
        GTCMItemList.CryogenicCoolingCasing.set(MetaBlockCasing02.registerVariant(7));

        // #tr tile.tst.MetaBlockCasing02.8.name
        // # Neutronium Load-Bearing Casing
        // #zh_CN 中子承载机械方块
        GTCMItemList.NeutroniumSupportCasing.set(MetaBlockCasing02.registerVariant(8));

        // #tr tile.tst.MetaBlockCasing02.9.name
        // # Astral Alloy Band
        // #zh_CN 星域合金箍
        GTCMItemList.AstralAlloyBand.set(MetaBlockCasing02.registerVariantWithTopTexture(9));

        // #tr tile.tst.MetaBlockGlass01.0.name
        // # Energy Conduction Glass
        // #zh_CN 能量传导玻璃
        GTCMItemList.EnergyFluxContainmentGlass.set(MetaBlockGlass01.registerVariant(0));

        // #tr tile.tst.MetaBlockGlow01.0.name
        // # Ichorium Inlaid Arcane Stone
        // #zh_CN 灵宝镶嵌奥术石
        GTCMItemList.IchoriumInlaidStone.set(MetaBlockGlow01.registerVariantWithGlow(0));

        // region Miracle Top second form

        // #tr tile.tst.MetaBlockGlow01.1.name
        // # Gravity Constrictor
        // #zh_CN 引力约束器
        GTCMItemList.GravityConstrictor.set(MetaBlockGlow01.registerVariantWithGlow(1));

        // #tr tile.tst.MetaBlockGlow01.2.name
        // # Force Field Boundary Constrictor
        // #zh_CN 力场边界约束器
        GTCMItemList.ForceFieldBoundaryConstrictor.set(MetaBlockGlow01.registerVariantWithGlow(2));

        // #tr tile.tst.MetaBlockGlow01.3.name
        // # Gravity Beam
        // #zh_CN 引力束
        GTCMItemList.GravityBeam.set(MetaBlockGlow01.registerVariantWithGlow(3));

        // #tr tile.tst.MetaBlockGlow01.4.name
        // # Gravity Singularity
        // #zh_CN 引力奇点
        GTCMItemList.GravitySingularity.set(MetaBlockGlow01.registerVariantWithGlow(4));

        // #tr tile.tst.MetaBlockGlass01.1.name
        // # Gravity Iris
        // #zh_CN 引力虹膜
        GTCMItemList.GravityIris.set(MetaBlockGlass01.registerVariant(1));

        // endregion

        // region SpaceTimeOscillator

        // #tr tile.tst.space_time_oscillator.0.name
        // # SpaceTime Oscillator T1
        // #zh_CN 时空振荡器T1
        GTCMItemList.SpaceTimeOscillatorT1.set(TstBlocks.SpaceTimeOscillator.registerVariant(0));

        // #tr tile.tst.space_time_oscillator.1.name
        // # SpaceTime Oscillator T2
        // #zh_CN 时空振荡器T2
        GTCMItemList.SpaceTimeOscillatorT2.set(TstBlocks.SpaceTimeOscillator.registerVariant(1));

        // #tr tile.tst.space_time_oscillator.2.name
        // # SpaceTime Oscillator T3
        // #zh_CN 时空振荡器T3
        GTCMItemList.SpaceTimeOscillatorT3.set(TstBlocks.SpaceTimeOscillator.registerVariant(2));

        // endregion

        // region SpaceTimeConstraintor

        // #tr tile.tst.space_time_constraintor.0.name
        // # SpaceTime Constraintor T1
        // #zh_CN 时空约束器T1
        GTCMItemList.SpaceTimeConstraintorT1.set(TstBlocks.SpaceTimeConstraintor.registerVariant(0));

        // #tr tile.tst.space_time_constraintor.1.name
        // # SpaceTime Constraintor T2
        // #zh_CN 时空约束器T2
        GTCMItemList.SpaceTimeConstraintorT2.set(TstBlocks.SpaceTimeConstraintor.registerVariant(1));

        // #tr tile.tst.space_time_constraintor.2.name
        // # SpaceTime Constraintor T3
        // #zh_CN 时空约束器T3
        GTCMItemList.SpaceTimeConstraintorT3.set(TstBlocks.SpaceTimeConstraintor.registerVariant(2));

        // endregion

        // region SpaceTimeMerger

        // #tr tile.tst.space_time_merger.0.name
        // # SpaceTime Merger T1
        // #zh_CN 时空归并器T1
        GTCMItemList.SpaceTimeMergerT1.set(TstBlocks.SpaceTimeMerger.registerVariant(0));

        // #tr tile.tst.space_time_merger.1.name
        // # SpaceTime Merger T2
        // #zh_CN 时空归并器T2
        GTCMItemList.SpaceTimeMergerT2.set(TstBlocks.SpaceTimeMerger.registerVariant(1));

        // #tr tile.tst.space_time_merger.2.name
        // # SpaceTime Merger T3
        // #zh_CN 时空归并器T3
        GTCMItemList.SpaceTimeMergerT3.set(TstBlocks.SpaceTimeMerger.registerVariant(2));

        // endregion

        // Stabilisation Field Generator

        // #tr tile.tst.stabilisation_field_generator.0.name
        // # Stabilisation Field Generator Framework
        // #zh_CN 稳定力场发生器框架

        // #tr tile.tst.stabilisation_field_generator.0.tooltip
        // # The Beginning?
        // #zh_CN 开始了?
        GTCMItemList.StabilisationFieldGeneratorFramework.set(
            TstBlocks.StabilisationFieldGenerator
                .registerVariantWithTooltips(0, new String[] { TSTUtils.tr("tile.tst.stabilisation_field_generator.0.tooltip") }));

        // #tr tile.tst.stabilisation_field_generator.1.name
        // # Stabilisation Field Generator UEV Tier
        // #zh_CN 稳定力场发生器(UEV)

        // #tr tile.tst.stabilisation_field_generator.1.tooltip
        // # The Beginning
        // #zh_CN 开始了
        GTCMItemList.StabilisationFieldGeneratorUEV.set(
            TstBlocks.StabilisationFieldGenerator
                .registerVariantWithTooltips(1, new String[] { TSTUtils.tr("tile.tst.stabilisation_field_generator.1.tooltip") }));

        // #tr tile.tst.stabilisation_field_generator.2.name
        // # Stabilisation Field Generator UIV Tier
        // #zh_CN 稳定力场发生器(UIV)

        // #tr tile.tst.stabilisation_field_generator.2.tooltip
        // # How Did We Get Here?
        // #zh_CN 为什么会变成这样呢？
        GTCMItemList.StabilisationFieldGeneratorUIV.set(
            TstBlocks.StabilisationFieldGenerator
                .registerVariantWithTooltips(2, new String[] { TSTUtils.tr("tile.tst.stabilisation_field_generator.2.tooltip") }));

        // #tr tile.tst.stabilisation_field_generator.3.name
        // # Stabilisation Field Generator UMV Tier
        // #zh_CN 稳定力场发生器(UMV)

        // #tr tile.tst.stabilisation_field_generator.3.tooltip
        // # We Need to Go Deeper
        // #zh_CN 我们需要再深入些
        GTCMItemList.StabilisationFieldGeneratorUMV.set(
            TstBlocks.StabilisationFieldGenerator
                .registerVariantWithTooltips(3, new String[] { TSTUtils.tr("tile.tst.stabilisation_field_generator.3.tooltip") }));

        // #tr tile.tst.stabilisation_field_generator.4.name
        // # Stabilisation Field Generator UXV Tier
        // #zh_CN 稳定力场发生器(UXV)

        // #tr tile.tst.stabilisation_field_generator.4.tooltip
        // # The End?
        // #zh_CN 结束了?
        GTCMItemList.StabilisationFieldGeneratorUXV.set(
            TstBlocks.StabilisationFieldGenerator
                .registerVariantWithTooltips(4, new String[] { TSTUtils.tr("tile.tst.stabilisation_field_generator.4.tooltip") }));

        // #tr tile.tst.stabilisation_field_generator.5.name
        // # Stabilisation Field Generator MAX Tier
        // #zh_CN 稳定力场发生器(MAX)

        // #tr tile.tst.stabilisation_field_generator.5.tooltip
        // # The End
        // #zh_CN 结束了
        GTCMItemList.StabilisationFieldGeneratorMAX.set(
            TstBlocks.StabilisationFieldGenerator
                .registerVariantWithTooltips(5, new String[] { TSTUtils.tr("tile.tst.stabilisation_field_generator.5.tooltip") }));

        // #tr tile.tst.energy_sustainment_matrix.0.name
        // # Energy Sustainment Matrix Framework
        // #zh_CN 能量维持矩阵框架

        // #tr tile.tst.energy_sustainment_matrix.0.tooltip
        // # With Our Powers Combined
        // #zh_CN 小心轻放
        GTCMItemList.EnergySustainmentMatrixFramework.set(
            TstBlocks.EnergySustainmentMatrix
                .registerVariantWithTooltips(0, new String[] { TSTUtils.tr("tile.tst.energy_sustainment_matrix.0.tooltip") }));

        // #tr tile.tst.energy_sustainment_matrix.1.name
        // # Energy Sustainment Matrix UEV Tier
        // #zh_CN 能量维持矩阵(UEV)

        // #tr tile.tst.energy_sustainment_matrix.1.tooltip
        // # Infinator
        // #zh_CN 无尽工程师
        GTCMItemList.EnergySustainmentMatrixUEV.set(
            TstBlocks.EnergySustainmentMatrix
                .registerVariantWithTooltips(1, new String[] { TSTUtils.tr("tile.tst.energy_sustainment_matrix.1.tooltip") }));

        // #tr tile.tst.energy_sustainment_matrix.2.name
        // # Energy Sustainment Matrix UIV Tier
        // #zh_CN 能量维持矩阵(UIV)

        // #tr tile.tst.energy_sustainment_matrix.2.tooltip
        // # Subspace Cube
        // #zh_CN 亚空间立方体
        GTCMItemList.EnergySustainmentMatrixUIV.set(
            TstBlocks.EnergySustainmentMatrix
                .registerVariantWithTooltips(2, new String[] { TSTUtils.tr("tile.tst.energy_sustainment_matrix.2.tooltip") }));

        // #tr tile.tst.energy_sustainment_matrix.3.name
        // # Energy Sustainment Matrix UMV Tier
        // #zh_CN 能量维持矩阵(UMV)

        // #tr tile.tst.energy_sustainment_matrix.3.tooltip
        // # Paradox
        // #zh_CN 悖论
        GTCMItemList.EnergySustainmentMatrixUMV.set(
            TstBlocks.EnergySustainmentMatrix
                .registerVariantWithTooltips(3, new String[] { TSTUtils.tr("tile.tst.energy_sustainment_matrix.3.tooltip") }));

        // #tr tile.tst.energy_sustainment_matrix.4.name
        // # Energy Sustainment Matrix UXV Tier
        // #zh_CN 能量维持矩阵(UXV)

        // #tr tile.tst.energy_sustainment_matrix.4.tooltip
        // # Lava Topic
        // #zh_CN 热门话题
        GTCMItemList.EnergySustainmentMatrixUXV.set(
            TstBlocks.EnergySustainmentMatrix
                .registerVariantWithTooltips(4, new String[] { TSTUtils.tr("tile.tst.energy_sustainment_matrix.4.tooltip") }));

        // #tr tile.tst.energy_sustainment_matrix.5.name
        // # Energy Sustainment Matrix MAX Tier
        // #zh_CN 能量维持矩阵(MAX)

        // #tr tile.tst.energy_sustainment_matrix.5.tooltip
        // # Great Horizons From Up Here
        // #zh_CN 这上面的视野不错
        GTCMItemList.EnergySustainmentMatrixMAX.set(
            TstBlocks.EnergySustainmentMatrix
                .registerVariantWithTooltips(5, new String[] { TSTUtils.tr("tile.tst.energy_sustainment_matrix.5.tooltip") }));

        // #tr tile.tst.bottledchaos.capacity_block.0.name
        // # Bottled Chaos Capacity Block I
        // #zh_CN 瓶中混沌容量方块 I
        GTCMItemList.BottledChaosCapacityTier1.set(TstBlocks.BottledChaosCapacity.registerVariant(0));

        // #tr tile.tst.bottledchaos.capacity_block.1.name
        // # Bottled Chaos Capacity Block II
        // #zh_CN 瓶中混沌容量方块 II
        GTCMItemList.BottledChaosCapacityTier2.set(TstBlocks.BottledChaosCapacity.registerVariant(1));

        // #tr tile.tst.bottledchaos.capacity_block.2.name
        // # Bottled Chaos Capacity Block III
        // #zh_CN 瓶中混沌容量方块 III
        GTCMItemList.BottledChaosCapacityTier3.set(TstBlocks.BottledChaosCapacity.registerVariant(2));

        // #tr tile.tst.bottledchaos.capacity_block.3.name
        // # Bottled Chaos Capacity Block IV
        // #zh_CN 瓶中混沌容量方块 IV
        GTCMItemList.BottledChaosCapacityTier4.set(TstBlocks.BottledChaosCapacity.registerVariant(3));

        // #tr tile.tst.bottledchaos.capacity_block.4.name
        // # Bottled Chaos Capacity Block V
        // #zh_CN 瓶中混沌容量方块 V
        GTCMItemList.BottledChaosCapacityTier5.set(TstBlocks.BottledChaosCapacity.registerVariant(4));
        TstBlocks.BottledChaosCapacity.registerStructureChannel();

        // end region

        // MaterialBlock
        // spotless:off
        TstBlocks.MetalBlock = new BlockMetal(
            "tst.blockmetal01",
            new Materials[] { MaterialsTST.NeutroniumAlloy, MaterialsTST.AxonisAlloy, MaterialsTST.Axonium, MaterialsTST.Dubnium },
            OrePrefixes.block,
            new IIconContainer[] { Textures.BlockIcons.custom(RESOURCE_ROOT_ID + ":MetalBlock/BlockNeutroniumAlloy"),
                Textures.BlockIcons.custom(RESOURCE_ROOT_ID + ":MetalBlock/BlockAxonisAlloy"),
                Textures.BlockIcons.custom(RESOURCE_ROOT_ID + ":MetalBlock/BlockAxonium"),
                Textures.BlockIcons.custom(RESOURCE_ROOT_ID + ":MetalBlock/BlockDubnium") });
        // spotless:on
        // region PhotonControllerUpgrade

        // #tr tile.tst.photon_controller_upgrades.0.name
        // # Photonic Intensifier LV Tier
        // #zh_CN 光量子增幅器LV Tier
        GTCMItemList.PhotonControllerUpgradeLV.set(
            PhotonControllerUpgrade.registerVariantWithTooltips(
                0,
                // #tr tile.tst.photon_controller_upgrades.0.tooltip
                // # Extra {\RED}1%{\GRAY} Speed Up !
                // #zh_CN 额外{\RED}1%{\GRAY}的速度提升！
                new String[] { TSTUtils.tr("tile.tst.photon_controller_upgrades.0.tooltip") }));

        // #tr tile.tst.photon_controller_upgrades.1.name
        // # Photonic Intensifier MV Tier
        // #zh_CN 光量子增幅器MV Tier
        GTCMItemList.PhotonControllerUpgradeMV.set(
            PhotonControllerUpgrade.registerVariantWithTooltips(
                1,
                // #tr tile.tst.photon_controller_upgrades.1.tooltip
                // # Extra {\RED}2%{\GRAY} Speed Up !
                // #zh_CN 额外{\RED}2%{\GRAY}的速度提升！
                new String[] { TSTUtils.tr("tile.tst.photon_controller_upgrades.1.tooltip") }));

        // #tr tile.tst.photon_controller_upgrades.2.name
        // # Photonic Intensifier HV Tier
        // #zh_CN 光量子增幅器HV Tier
        GTCMItemList.PhotonControllerUpgradeHV.set(
            PhotonControllerUpgrade.registerVariantWithTooltips(
                2,
                // #tr tile.tst.photon_controller_upgrades.2.tooltip
                // # Extra {\RED}3%{\GRAY} Speed Up !
                // #zh_CN 额外{\RED}3%{\GRAY}的速度提升！
                new String[] { TSTUtils.tr("tile.tst.photon_controller_upgrades.2.tooltip") }));

        // #tr tile.tst.photon_controller_upgrades.3.name
        // # Photonic Intensifier EV Tier
        // #zh_CN 光量子增幅器EV Tier
        GTCMItemList.PhotonControllerUpgradeEV.set(
            PhotonControllerUpgrade.registerVariantWithTooltips(
                3,
                // #tr tile.tst.photon_controller_upgrades.3.tooltip
                // # Extra {\RED}4%{\GRAY} Speed Up !
                // #zh_CN 额外{\RED}4%{\GRAY}的速度提升！
                new String[] { TSTUtils.tr("tile.tst.photon_controller_upgrades.3.tooltip") }));

        // #tr tile.tst.photon_controller_upgrades.4.name
        // # Photonic Intensifier IV Tier
        // #zh_CN 光量子增幅器IV Tier
        GTCMItemList.PhotonControllerUpgradeIV.set(
            PhotonControllerUpgrade.registerVariantWithTooltips(
                4,
                // #tr tile.tst.photon_controller_upgrades.4.tooltip
                // # Extra {\RED}5%{\GRAY} Speed Up !
                // #zh_CN 额外{\RED}5%{\GRAY}的速度提升！
                new String[] { TSTUtils.tr("tile.tst.photon_controller_upgrades.4.tooltip") }));

        // #tr tile.tst.photon_controller_upgrades.5.name
        // # Photonic Intensifier LuV Tier
        // #zh_CN 光量子增幅器LuV Tier
        GTCMItemList.PhotonControllerUpgradeLuV.set(
            PhotonControllerUpgrade.registerVariantWithTooltips(
                5,
                // #tr tile.tst.photon_controller_upgrades.5.tooltip
                // # Extra {\RED}10%{\GRAY} Speed Up !
                // #zh_CN 额外{\RED}10%{\GRAY}的速度提升！
                new String[] { TSTUtils.tr("tile.tst.photon_controller_upgrades.5.tooltip") }));

        // #tr tile.tst.photon_controller_upgrades.6.name
        // # Photonic Intensifier ZPM Tier
        // #zh_CN 光量子增幅器ZPM Tier
        GTCMItemList.PhotonControllerUpgradeZPM.set(
            PhotonControllerUpgrade.registerVariantWithTooltips(
                6,
                // #tr tile.tst.photon_controller_upgrades.6.tooltip
                // # Extra {\RED}20%{\GRAY} Speed Up !
                // #zh_CN 额外{\RED}20%{\GRAY}的速度提升！
                new String[] { TSTUtils.tr("tile.tst.photon_controller_upgrades.6.tooltip") }));

        // #tr tile.tst.photon_controller_upgrades.7.name
        // # Photonic Intensifier UV Tier
        // #zh_CN 光量子增幅器UV Tier
        GTCMItemList.PhotonControllerUpgradeUV.set(
            PhotonControllerUpgrade.registerVariantWithTooltips(
                7,
                // #tr tile.tst.photon_controller_upgrades.7.tooltip
                // # Extra {\RED}40%{\GRAY} Speed Up !
                // #zh_CN 额外{\RED}40%{\GRAY}的速度提升！
                new String[] { TSTUtils.tr("tile.tst.photon_controller_upgrades.7.tooltip") }));

        // #tr tile.tst.photon_controller_upgrades.8.name
        // # Photonic Intensifier UHV Tier
        // #zh_CN 光量子增幅器UHV Tier
        GTCMItemList.PhotonControllerUpgradeUHV.set(
            PhotonControllerUpgrade.registerVariantWithTooltips(
                8,
                // #tr tile.tst.photon_controller_upgrades.8.tooltip
                // # Extra {\RED}70%{\GRAY} Speed Up !
                // #zh_CN 额外{\RED}70%{\GRAY}的速度提升！
                new String[] { TSTUtils.tr("tile.tst.photon_controller_upgrades.8.tooltip") }));

        // #tr tile.tst.photon_controller_upgrades.9.name
        // # Photonic Intensifier UEV Tier
        // #zh_CN 光量子增幅器UEV Tier
        GTCMItemList.PhotonControllerUpgradeUEV.set(
            PhotonControllerUpgrade.registerVariantWithTooltips(
                9,
                // #tr tile.tst.photon_controller_upgrades.9.tooltip
                // # Extra {\RED}100%{\GRAY} Speed Up !
                // #zh_CN 额外{\RED}100%{\GRAY}的速度提升！
                new String[] { TSTUtils.tr("tile.tst.photon_controller_upgrades.9.tooltip") }));

        // #tr tile.tst.photon_controller_upgrades.10.name
        // # Photonic Intensifier UIV Tier
        // #zh_CN 光量子增幅器UIV Tier
        GTCMItemList.PhotonControllerUpgradeUIV.set(
            PhotonControllerUpgrade.registerVariantWithTooltips(
                10,
                // #tr tile.tst.photon_controller_upgrades.10.tooltip
                // # Extra 140% Speed Up !
                // #zh_CN 额外140%的速度提升！
                new String[] { TSTUtils.tr("tile.tst.photon_controller_upgrades.10.tooltip") }));

        // #tr tile.tst.photon_controller_upgrades.11.name
        // # Photonic Intensifier UMV Tier
        // #zh_CN 光量子增幅器UMV Tier
        GTCMItemList.PhotonControllerUpgradeUMV.set(
            PhotonControllerUpgrade.registerVariantWithTooltips(
                11,
                // #tr tile.tst.photon_controller_upgrades.11.tooltip.01
                // # Extra {\RED}190%{\GRAY} Speed Up !
                // #zh_CN 额外{\RED}190%{\GRAY}的速度提升！
                new String[] { TSTUtils.tr("tile.tst.photon_controller_upgrades.11.tooltip.01"),
                    // #tr tile.tst.photon_controller_upgrades.11.tooltip.02
                    // # Enable perfect overclocks!
                    // #zh_CN 启用无损超频！
                    TSTUtils.tr("tile.tst.photon_controller_upgrades.11.tooltip.02") }));

        // #tr tile.tst.photon_controller_upgrades.12.name
        // # Photonic Intensifier UXV Tier
        // #zh_CN 光量子增幅器UXV Tier
        GTCMItemList.PhotonControllerUpgradeUXV.set(
            PhotonControllerUpgrade.registerVariantWithTooltips(
                12,
                // #tr tile.tst.photon_controller_upgrades.12.tooltip.01
                // # Extra {\RED}250%{\GRAY} Speed Up !
                // #zh_CN 额外{\RED}250%{\GRAY}的速度提升！
                new String[] { TSTUtils.tr("tile.tst.photon_controller_upgrades.12.tooltip.01"),
                    // #tr tile.tst.photon_controller_upgrades.12.tooltip.02
                    // # Enable perfect overclocks!
                    // #zh_CN 启用无损超频！
                    TSTUtils.tr("tile.tst.photon_controller_upgrades.12.tooltip.02") }));

        // #tr tile.tst.photon_controller_upgrades.13.name
        // # Photonic Intensifier MAX Tier
        // #zh_CN 光量子增幅器MAX Tier
        GTCMItemList.PhotonControllerUpgradeMAX.set(
            PhotonControllerUpgrade.registerVariantWithTooltips(
                13,
                // #tr tile.tst.photon_controller_upgrades.13.tooltip.01
                // # Extra {\RED}320%{\GRAY} Speed Up !
                // #zh_CN 额外{\RED}320%{\GRAY}的速度提升！
                new String[] { TSTUtils.tr("tile.tst.photon_controller_upgrades.13.tooltip.01"),
                    // #tr tile.tst.photon_controller_upgrades.13.tooltip.02
                    // # Enable perfect overclocks!
                    // #zh_CN 启用无损超频！
                    TSTUtils.tr("tile.tst.photon_controller_upgrades.13.tooltip.02") }));

        // endregion
        // ---------------------------------------------------------------------------------------------------------------------------//
        // region MegaSpaceStation
        if (Config.activateMegaSpaceStation) {

            // #tr tile.tst.space_station_structure_block.0.name
            // # SpaceStationStructureBlock LV Tier
            // #zh_CN 空间站结构方块 LV Tier
            GTCMItemList.spaceStationStructureBlockLV.set(SpaceStationStructureBlock.registerVariant(0));

            // #tr tile.tst.space_station_structure_block.1.name
            // # SpaceStationStructureBlock MV Tier
            // #zh_CN 空间站结构方块 MV Tier
            GTCMItemList.spaceStationStructureBlockMV.set(SpaceStationStructureBlock.registerVariant(1));

            // #tr tile.tst.space_station_structure_block.2.name
            // # SpaceStationStructureBlock HV Tier
            // #zh_CN 空间站结构方块 HV Tier
            GTCMItemList.spaceStationStructureBlockHV.set(SpaceStationStructureBlock.registerVariant(2));

            // #tr tile.tst.space_station_structure_block.3.name
            // # SpaceStationStructureBlock EV Tier
            // #zh_CN 空间站结构方块 EV Tier
            GTCMItemList.spaceStationStructureBlockEV.set(SpaceStationStructureBlock.registerVariant(3));

            // #tr tile.tst.space_station_structure_block.4.name
            // # SpaceStationStructureBlock IV Tier
            // #zh_CN 空间站结构方块 IV Tier
            GTCMItemList.spaceStationStructureBlockIV.set(SpaceStationStructureBlock.registerVariant(4));

            // #tr tile.tst.space_station_structure_block.5.name
            // # SpaceStationStructureBlock LuV Tier
            // #zh_CN 空间站结构方块 LuV Tier
            GTCMItemList.spaceStationStructureBlockLuV.set(SpaceStationStructureBlock.registerVariant(5));

            // #tr tile.tst.space_station_structure_block.6.name
            // # SpaceStationStructureBlock ZPM Tier
            // #zh_CN 空间站结构方块 ZPM Tier
            GTCMItemList.spaceStationStructureBlockZPM.set(SpaceStationStructureBlock.registerVariant(6));

            // #tr tile.tst.space_station_structure_block.7.name
            // # SpaceStationStructureBlock UV Tier
            // #zh_CN 空间站结构方块 UV Tier
            GTCMItemList.spaceStationStructureBlockUV.set(SpaceStationStructureBlock.registerVariant(7));

            // #tr tile.tst.space_station_structure_block.8.name
            // # SpaceStationStructureBlock UHV Tier
            // #zh_CN 空间站结构方块 UHV Tier
            GTCMItemList.spaceStationStructureBlockUHV.set(SpaceStationStructureBlock.registerVariant(8));

            // #tr tile.tst.space_station_structure_block.9.name
            // # SpaceStationStructureBlock UEV Tier
            // #zh_CN 空间站结构方块 UEV Tier
            GTCMItemList.spaceStationStructureBlockUEV.set(SpaceStationStructureBlock.registerVariant(9));

            // #tr tile.tst.space_station_structure_block.10.name
            // # SpaceStationStructureBlock UIV Tier
            // #zh_CN 空间站结构方块 UIV Tier
            GTCMItemList.spaceStationStructureBlockUIV.set(SpaceStationStructureBlock.registerVariant(10));

            // #tr tile.tst.space_station_structure_block.11.name
            // # SpaceStationStructureBlock UMV Tier
            // #zh_CN 空间站结构方块 UMV Tier
            GTCMItemList.spaceStationStructureBlockUMV.set(SpaceStationStructureBlock.registerVariant(11));

            // #tr tile.tst.space_station_structure_block.12.name
            // # SpaceStationStructureBlock UXV Tier
            // #zh_CN 空间站结构方块 UXV Tier
            GTCMItemList.spaceStationStructureBlockUXV.set(SpaceStationStructureBlock.registerVariant(12));

            // #tr tile.tst.space_station_structure_block.13.name
            // # SpaceStationStructureBlock MAX Tier
            // #zh_CN 空间站结构方块 MAX Tier
            GTCMItemList.spaceStationStructureBlockMAX.set(SpaceStationStructureBlock.registerVariant(13));

            // ----------------------------------------

            // #tr tile.tst.space_station_anti_gravity_block.0.name
            // # SpaceStationAntiGravityBlock LV Tier
            // #zh_CN 空间站反重力方块 Low Tier
            GTCMItemList.SpaceStationAntiGravityBlockLV.set(SpaceStationAntiGravityBlock.registerVariant(0));

            // #tr tile.tst.space_station_anti_gravity_block.1.name
            // # SpaceStationAntiGravityBlock MV Tier
            // #zh_CN 空间站反重力方块 Middle Tier
            GTCMItemList.SpaceStationAntiGravityBlockMV.set(SpaceStationAntiGravityBlock.registerVariant(1));

            // #tr tile.tst.space_station_anti_gravity_block.2.name
            // # SpaceStationAntiGravityBlock HV Tier
            // #zh_CN 空间站反重力方块 HV Tier
            GTCMItemList.SpaceStationAntiGravityBlockHV.set(SpaceStationAntiGravityBlock.registerVariant(2));

            // #tr tile.tst.space_station_anti_gravity_block.3.name
            // # SpaceStationAntiGravityBlock EV Tier
            // #zh_CN 空间站反重力方块 EV Tier
            GTCMItemList.SpaceStationAntiGravityBlockEV.set(SpaceStationAntiGravityBlock.registerVariant(3));

            // #tr tile.tst.space_station_anti_gravity_block.4.name
            // # SpaceStationAntiGravityBlock IV Tier
            // #zh_CN 空间站反重力方块 IV Tier
            GTCMItemList.SpaceStationAntiGravityBlockIV.set(SpaceStationAntiGravityBlock.registerVariant(4));

            // #tr tile.tst.space_station_anti_gravity_block.5.name
            // # SpaceStationAntiGravityBlock LuV Tier
            // #zh_CN 空间站反重力方块 LuV Tier
            GTCMItemList.SpaceStationAntiGravityBlockLuV.set(SpaceStationAntiGravityBlock.registerVariant(5));

            // #tr tile.tst.space_station_anti_gravity_block.6.name
            // # SpaceStationAntiGravityBlock ZPM Tier
            // #zh_CN 空间站反重力方块 ZPM Tier
            GTCMItemList.SpaceStationAntiGravityBlockZPM.set(SpaceStationAntiGravityBlock.registerVariant(6));

            // #tr tile.tst.space_station_anti_gravity_block.7.name
            // # SpaceStationAntiGravityBlock UV Tier
            // #zh_CN 空间站反重力方块 UV Tier
            GTCMItemList.SpaceStationAntiGravityBlockUV.set(SpaceStationAntiGravityBlock.registerVariant(7));

            // #tr tile.tst.space_station_anti_gravity_block.8.name
            // # SpaceStationAntiGravityBlock UHV Tier
            // #zh_CN 空间站反重力方块 UHV Tier
            GTCMItemList.SpaceStationAntiGravityBlockUHV.set(SpaceStationAntiGravityBlock.registerVariant(8));

            // #tr tile.tst.space_station_anti_gravity_block.9.name
            // # SpaceStationAntiGravityBlock UEV Tier
            // #zh_CN 空间站反重力方块 UEV Tier
            GTCMItemList.SpaceStationAntiGravityBlockUEV.set(SpaceStationAntiGravityBlock.registerVariant(9));

            // #tr tile.tst.space_station_anti_gravity_block.10.name
            // # SpaceStationAntiGravityBlock UIV Tier
            // #zh_CN 空间站反重力方块 UIV Tier
            GTCMItemList.SpaceStationAntiGravityBlockUIV.set(SpaceStationAntiGravityBlock.registerVariant(10));

            // #tr tile.tst.space_station_anti_gravity_block.11.name
            // # SpaceStationAntiGravityBlock UMV Tier
            // #zh_CN 空间站反重力方块 UMV Tier
            GTCMItemList.SpaceStationAntiGravityBlockUMV.set(SpaceStationAntiGravityBlock.registerVariant(11));

            // #tr tile.tst.space_station_anti_gravity_block.12.name
            // # SpaceStationAntiGravityBlock UXV Tier
            // #zh_CN 空间站反重力方块 UXV Tier
            GTCMItemList.SpaceStationAntiGravityBlockUXV.set(SpaceStationAntiGravityBlock.registerVariant(12));

            // #tr tile.tst.space_station_anti_gravity_block.13.name
            // # SpaceStationAntiGravityBlock MAX Tier
            // #zh_CN 空间站反重力方块 MAX Tier
            GTCMItemList.SpaceStationAntiGravityBlockMAX.set(SpaceStationAntiGravityBlock.registerVariant(13));

            // GTCMItemList.NuclearReactorStructure0.set(NuclearReactorBlockMeta("Nuclear Reactor structure block0",
            // 0));
            // GTCMItemList.NuclearReactorStructure1.set(NuclearReactorBlockMeta("Nuclear Reactor structure block1",
            // 1));
            // GTCMItemList.NuclearReactorStructure2.set(NuclearReactorBlockMeta("Nuclear Reactor structure block2",
            // 2));
            // GTCMItemList.NuclearReactorStructure3.set(NuclearReactorBlockMeta("Nuclear Reactor structure block3",
            // 3));
        }
        // endregion
    }

    public static void registry() {
        registryBlocks();
        registryBlockContainers();
    }
}
// spotless:on
