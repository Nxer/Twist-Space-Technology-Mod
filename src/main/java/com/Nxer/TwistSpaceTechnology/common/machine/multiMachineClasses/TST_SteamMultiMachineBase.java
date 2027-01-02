package com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses;

import static gregtech.api.GregTechAPI.sBlockCasings1;
import static gregtech.api.GregTechAPI.sBlockCasings2;

import java.util.List;

import javax.annotation.Nonnull;

import net.minecraft.block.Block;

import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.NotNull;

import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.processingLogics.GTCM_ProcessingLogic;
import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.TstConfig;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineDefaults;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.Nxer.TwistSpaceTechnology.util.text.TSTTooltipCredit;
import com.google.common.collect.ImmutableList;

import gregtech.api.enums.Textures;
import gregtech.api.interfaces.IIconContainer;
import gregtech.api.logic.ProcessingLogic;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.OverclockCalculator;
import gtPlusPlus.xmod.gregtech.api.metatileentity.implementations.base.MTESteamMultiBlockBase;

public abstract class TST_SteamMultiMachineBase<T extends TST_SteamMultiMachineBase<T>>
    extends MTESteamMultiBlockBase<T> implements TSTTooltipCredit {

    public static final class Settings extends MachineDefaults {

        public Settings(ConfigReader reader) {
            super(reader, "SteamMachines", "Steam machines | 蒸汽机器");
            power(1.33F);
        }
    }

    private MachineDefaults.Processing configuredProcessing;

    protected final MachineDefaults.Processing configuredProcessing() {
        if (configuredProcessing == null) configuredProcessing = TstConfig.machines()
            .processing(getClass());
        return configuredProcessing;
    }

    public TST_SteamMultiMachineBase(String aName) {
        super(aName);
    }

    protected TST_SteamMultiMachineBase(int id, MachineText text) {
        super(id, text.registrationName(), text.tr("name"));
    }

    // region Textures

    @Override
    protected IIconContainer getActiveOverlay() {
        return Textures.BlockIcons.OVERLAY_FRONT_STEAM_FURNACE_MULTI_ACTIVE;
    }

    @Override
    protected IIconContainer getInactiveOverlay() {
        return Textures.BlockIcons.OVERLAY_FRONT_STEAM_FURNACE_MULTI;
    }

    @Override
    protected IIconContainer getActiveGlowOverlay() {
        return Textures.BlockIcons.OVERLAY_FRONT_STEAM_FURNACE_MULTI_GLOW_ACTIVE;
    }

    @Override
    protected IIconContainer getInactiveGlowOverlay() {
        return Textures.BlockIcons.OVERLAY_FRONT_STEAM_FURNACE_MULTI_GLOW;
    }

    // endregion

    // region Processing Logic
    public static final List<Pair<Block, Integer>> STEAM_CASING_LIST = ImmutableList
        .of(Pair.of(sBlockCasings1, 10), Pair.of(sBlockCasings2, 0));

    public static int checkSteamCasingTier(Block block, int meta) {
        if (null == block || ((block != sBlockCasings1) && (block != sBlockCasings2))) return 0;
        if (block == sBlockCasings1 && meta == 10) return 1;
        if (block == sBlockCasings2 && meta == 0) return 2;
        return 0;
    }

    public static int getCasingTextureID(int steamCasingTier) {
        if (steamCasingTier == 2) return 16;
        return 10;
    }

    public void repairMachine() {
        mHardHammer = true;
        mSoftMallet = true;
        mScrewdriver = true;
        mCrowbar = true;
        mSolderingTool = true;
        mWrench = true;
    }

    @Override
    protected ProcessingLogic createProcessingLogic() {
        return new GTCM_ProcessingLogic() {

            @Override
            @Nonnull
            protected OverclockCalculator createOverclockCalculator(@NotNull GTRecipe recipe) {
                return OverclockCalculator.ofNoOverclock(recipe)
                    .setDurationModifier(speedBoost)
                    .setEUtDiscount(configuredProcessing().powerOr(1F));
            }

        }.setSpeedBonusSupplier(() -> configuredProcessing().durationOr(1D, 0))
            .setMaxParallelSupplier(this::getTrueParallel);
    }

    @Override
    public int getMaxParallelRecipes() {
        return configuredProcessing().parallelOr(16, 0);
    }

    // endregion

}
