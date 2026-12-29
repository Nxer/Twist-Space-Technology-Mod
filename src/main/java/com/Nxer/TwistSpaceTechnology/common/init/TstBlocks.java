package com.Nxer.TwistSpaceTechnology.common.init;

import net.minecraft.block.Block;

import com.Nxer.TwistSpaceTechnology.common.block.BlockArcaneHole;
import com.Nxer.TwistSpaceTechnology.common.block.BlockCondensedStarCore;
import com.Nxer.TwistSpaceTechnology.common.block.BlockEssentiaDiscretizer;
import com.Nxer.TwistSpaceTechnology.common.block.BlockEyeOfWoodRender;
import com.Nxer.TwistSpaceTechnology.common.block.BlockLargeSolarBoilerRender;
import com.Nxer.TwistSpaceTechnology.common.block.BlockLaserBeacon;
import com.Nxer.TwistSpaceTechnology.common.block.BlockMiracleTopRender;
import com.Nxer.TwistSpaceTechnology.common.block.BlockPowerChair;
import com.Nxer.TwistSpaceTechnology.common.block.BlockStar;
import com.Nxer.TwistSpaceTechnology.common.block.bloodMagic.BlockTimeBendingSpeedRune;
import com.Nxer.TwistSpaceTechnology.common.block.meta.BlockNuclearReactor;
import com.Nxer.TwistSpaceTechnology.common.block.meta.BottledChaosCapacityBlock;
import com.Nxer.TwistSpaceTechnology.common.block.meta.TstMetaBlock;
import com.Nxer.TwistSpaceTechnology.common.block.meta.casing.PhotonControllerUpgradeCasing;
import com.Nxer.TwistSpaceTechnology.common.block.meta.casing.TstMetaBlockCasing;
import com.Nxer.TwistSpaceTechnology.common.block.meta.casing.TstMetaBlockGlassCasing;
import com.Nxer.TwistSpaceTechnology.common.block.meta.casing.TstMetaBlockGlowCasing;
import com.Nxer.TwistSpaceTechnology.common.block.meta.casing.TstMetaBlockStructureCasing;
import com.Nxer.TwistSpaceTechnology.common.block.meta.multiuse.BlockMultiUseCore;
import com.Nxer.TwistSpaceTechnology.common.block.meta.spaceStation.SpaceStationAntiGravityCasing;
import com.Nxer.TwistSpaceTechnology.common.block.meta.spaceStation.SpaceStationStructureCasing;

public class TstBlocks {

    /**
     * UnlocalizedName: {@code MetaBlock01}
     */
    // #tr tile.tst.MetaBlock01.name
    // # MetaBlock01
    // #zh_CN MetaBlock01
    public static final TstMetaBlock MetaBlock01 = new TstMetaBlock("MetaBlock01");

    public static final BlockCondensedStarCore CondensedStarCore = new BlockCondensedStarCore();

    /**
     * UnlocalizedName: {@code MetaBlockCasing01}
     */
    public static final TstMetaBlockCasing MetaBlockCasing01 = new TstMetaBlockCasing("MetaBlockCasing01", (byte) 0);

    /**
     * UnlocalizedName: {@code MetaBlockCasing02}
     */
    public static final TstMetaBlockCasing MetaBlockCasing02 = new TstMetaBlockCasing("MetaBlockCasing02", (byte) 16);

    public static final TstMetaBlockGlassCasing MetaBlockGlass01 = new TstMetaBlockGlassCasing(
        "MetaBlockGlass01",
        (byte) 32);

    public static final TstMetaBlockGlowCasing MetaBlockGlow01 = new TstMetaBlockGlowCasing(
        "MetaBlockGlow01",
        (byte) 48);

    public static final BottledChaosCapacityBlock BottledChaosCapacity = new BottledChaosCapacityBlock();

    public static final PhotonControllerUpgradeCasing PhotonControllerUpgrade = new PhotonControllerUpgradeCasing();

    public static final TstMetaBlockStructureCasing SpaceTimeOscillator = new TstMetaBlockStructureCasing(
        "SpaceTimeOscillator");
    public static final TstMetaBlockStructureCasing SpaceTimeConstraintor = new TstMetaBlockStructureCasing(
        "SpaceTimeConstraintor");
    public static final TstMetaBlockStructureCasing SpaceTimeMerger = new TstMetaBlockStructureCasing(
        "SpaceTimeMerger");
    public static final TstMetaBlockStructureCasing StabilisationFieldGenerator = new TstMetaBlockStructureCasing(
        "StabilisationFieldGenerator");
    public static final TstMetaBlockStructureCasing EnergySustainmentMatrix = new TstMetaBlockStructureCasing(
        "EnergySustainmentMatrix");
    public static final SpaceStationStructureCasing SpaceStationStructureBlock = new SpaceStationStructureCasing();

    public static final SpaceStationAntiGravityCasing SpaceStationAntiGravityBlock = new SpaceStationAntiGravityCasing();
    public static Block MetalBlock;
    public static final Block BlockStar = new BlockStar();
    public static final Block BlockEyeOfWoodRender = new BlockEyeOfWoodRender();
    public static final Block NuclearReactorBlock = new BlockNuclearReactor();

    public static final Block BlockPowerChair = new BlockPowerChair();
    public static final Block BlockArcaneHole = new BlockArcaneHole();

    public static final BlockTimeBendingSpeedRune TimeBendingSpeedRune = new BlockTimeBendingSpeedRune();

    public static final BlockMultiUseCore MultiUseCore = new BlockMultiUseCore();

    public static Block LaserBeaconRender = new BlockLaserBeacon();

    public static final Block BlockLargeSolarBoilerRender = new BlockLargeSolarBoilerRender();

    public static final Block BlockMiracleTopRender = new BlockMiracleTopRender();

    public static final BlockEssentiaDiscretizer BlockEssentiaDiscretizer = new BlockEssentiaDiscretizer().register();

}
