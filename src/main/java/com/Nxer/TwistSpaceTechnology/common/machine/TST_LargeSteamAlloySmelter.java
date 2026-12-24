package com.Nxer.TwistSpaceTechnology.common.machine;

import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlock;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofChain;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.transpose;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_PYROLYSE_OVEN;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_PYROLYSE_OVEN_ACTIVE;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_PYROLYSE_OVEN_ACTIVE_GLOW;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_FRONT_PYROLYSE_OVEN_GLOW;
import static gregtech.api.util.GTStructureUtility.buildHatchAdder;

import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.ForgeDirection;

import com.Nxer.TwistSpaceTechnology.common.machine.MachineTexture.TSTControllerTextures;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.TST_SteamMultiMachineBase;
import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.TstConfig;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineSettings;
import com.Nxer.TwistSpaceTechnology.util.TSTUtils;
import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.Nxer.TwistSpaceTechnology.util.text.TSTMultiblockTooltipBuilder;
import com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization;
import com.gtnewhorizon.structurelib.alignment.constructable.ISurvivalConstructable;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.GregTechAPI;
import gregtech.api.enums.SoundResource;
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.structure.error.StructureError;
import gregtech.api.util.MultiblockTooltipBuilder;

@SkipGenerateDescription
public class TST_LargeSteamAlloySmelter extends TST_SteamMultiMachineBase<TST_LargeSteamAlloySmelter>
    implements ISurvivalConstructable {

    // #tr name
    // # Large Steam Alloy Smelter
    // #zh_CN 大型蒸汽合金炉
    public static final String MACHINE_ID = "LargeSteamAlloySmelter";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    public static final class Settings extends MachineSettings {

        public Settings(ConfigReader reader) {
            super(reader, MACHINE_ID);
        }

        public final boolean enabled = enable(true);
    }

    public static boolean isEnabled() {
        return TstConfig.machine(Settings.class).enabled;
    }

    // region Class Constructor
    public TST_LargeSteamAlloySmelter(String aName) {
        super(aName);
    }

    public TST_LargeSteamAlloySmelter(int id) {
        super(id, TEXT);
        registerTooltipCredits(ID.NXER);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new TST_LargeSteamAlloySmelter(this.mName);
    }
    // endregion

    // region Structure
    private static IStructureDefinition<TST_LargeSteamAlloySmelter> STRUCTURE_DEFINITION = null;

    // spotless:off
    private static final String[][] SHAPE_MAIN = new String[][]{
        {"BBBBB","BBBBB","BBBBB"},
        {"BB~BB","AAAAA","BBBBB"},
        {"BBBBB","BBBBB","BBBBB"}
    };
    // spotless:on

    @Override
    public IStructureDefinition<TST_LargeSteamAlloySmelter> getStructureDefinition() {
        if (STRUCTURE_DEFINITION == null) {
            STRUCTURE_DEFINITION = StructureDefinition.<TST_LargeSteamAlloySmelter>builder()
                .addShape(mName, transpose(SHAPE_MAIN))
                .addElement('A', ofBlock(GregTechAPI.sBlockCasings3, 14))
                .addElement(
                    'B',
                    ofChain(
                        buildSteamInput(TST_LargeSteamAlloySmelter.class).casingIndex(1090)
                            .hint(1)
                            .build(),
                        buildHatchAdder(TST_LargeSteamAlloySmelter.class)
                            .atLeast(SteamHatchElement.InputBus_Steam, SteamHatchElement.OutputBus_Steam)
                            .casingIndex(1090)
                            .hint(1)
                            .build(),
                        ofBlock(GregTechAPI.sBlockCasingsNH, 2)))
                .build();
        }
        return STRUCTURE_DEFINITION;
    }

    @Override
    public void construct(ItemStack stackSize, boolean hintsOnly) {
        buildPiece(mName, stackSize, hintsOnly, 2, 1, 0);
    }

    @Override
    public int survivalConstruct(ItemStack stackSize, int elementBudget, ISurvivalBuildEnvironment env) {
        return survivalBuildPiece(mName, stackSize, 2, 1, 0, elementBudget, env, false, true);
    }

    @Override
    public void checkMachine(IGregTechTileEntity aBaseMetaTileEntity, ItemStack aStack, List<StructureError> errors) {
        repairMachine();
        checkPiece(mName, 2, 1, 0, errors);
    }
    // endregion

    // region Processing Logic

    @Override
    public RecipeMap<?> getRecipeMap() {
        return RecipeMaps.alloySmelterRecipes;
    }

    @Override
    public int getMaxParallelRecipes() {
        return 48;
    }

    /**
     * No more machine error
     */
    @Override
    public boolean getDefaultHasMaintenanceChecks() {
        return false;
    }

    /**
     * No more machine error
     */
    @Override
    public final boolean shouldCheckMaintenance() {
        return false;
    }

    /**
     * No more machine error
     */
    @Override
    public void checkMaintenance() {}

    @SideOnly(Side.CLIENT)
    @Override
    protected SoundResource getActivitySoundLoop() {
        return SoundResource.IC2_MACHINES_INDUCTION_LOOP;
    }

    @Override
    public int getTierRecipes() {
        // todo
        return 3;
    }

    @Override
    protected boolean isHighPressure() {
        return false;
    }

    @Override
    public String getMachineType() {
        return "Alloy Smelter";
    }

    /**
     * No more machine error
     */
    @Override
    public boolean doRandomMaintenanceDamage() {
        return true;
    }

    // endregion

    // region Textures

    @Override
    public ITexture[] getTexture(IGregTechTileEntity baseMetaTileEntity, ForgeDirection sideDirection,
        ForgeDirection facingDirection, int colorIndex, boolean active, boolean redstoneLevel) {
        return TSTControllerTextures.getTexture(
            sideDirection,
            facingDirection,
            active,
            Textures.BlockIcons.casingTexturePages[8][66],
            OVERLAY_FRONT_PYROLYSE_OVEN,
            OVERLAY_FRONT_PYROLYSE_OVEN_GLOW,
            OVERLAY_FRONT_PYROLYSE_OVEN_ACTIVE,
            OVERLAY_FRONT_PYROLYSE_OVEN_ACTIVE_GLOW);
    }

    // endregion

    // region Tooltip

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        final TSTMultiblockTooltipBuilder tt = new TSTMultiblockTooltipBuilder();
        // spotless:off
        // #tr tst.machine.LargeSteamAlloySmelter.tooltip.machine_type
        // # Alloy Smelter
        // #zh_CN 合金炉
        tt.addMachineType(TSTUtils.tr("tst.machine.LargeSteamAlloySmelter.tooltip.machine_type"))
            // #tr tst.machine.LargeSteamAlloySmelter.tooltip.controller
            // # Controller block for the Large Steam Alloy Smelter
            // #zh_CN 大型蒸汽合金炉的控制器方块
            .addInfo(TSTUtils.tr("tst.machine.LargeSteamAlloySmelter.tooltip.controller"))
            // #tr tst.machine.LargeSteamAlloySmelter.tooltip.info.01
            // # Steam Tech Operational
            // #zh_CN 蒸汽科技，启动！
            .addInfo(TSTUtils.tr("tst.machine.LargeSteamAlloySmelter.tooltip.info.01"))
            .beginStructureBlock(SHAPE_MAIN)
            .addController(TSTSharedLocalization.Structure.textFrontCenter)
            .addInputBus(TSTSharedLocalization.Structure.textAnyCasing, 2)
            .addOutputBus(TSTSharedLocalization.Structure.textAnyCasing, 2)
            .toolTipFinisher();
        // spotless:on
        return tt;
    }

    // endregion

}
