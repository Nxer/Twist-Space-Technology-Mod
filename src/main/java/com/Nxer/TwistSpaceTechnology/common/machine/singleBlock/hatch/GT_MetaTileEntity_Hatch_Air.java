package com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch;

import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;

import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.TstConfig;
import com.Nxer.TwistSpaceTechnology.config.machine.MachineSettings;
import com.Nxer.TwistSpaceTechnology.util.text.ID;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.Nxer.TwistSpaceTechnology.util.text.TSTTooltipCredit;

import gregtech.api.enums.Materials;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity.SkipGenerateDescription;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.render.TextureFactory;
import gtPlusPlus.xmod.gregtech.api.metatileentity.implementations.MTEHatchFluidGenerator;
import gtPlusPlus.xmod.gregtech.common.blocks.textures.TexturesGtBlock;

@SkipGenerateDescription
public class GT_MetaTileEntity_Hatch_Air extends MTEHatchFluidGenerator implements TSTTooltipCredit {

    // #tr name
    // # Infinite Air Hatch
    // #zh_CN 无限进气仓
    public static final String MACHINE_ID = "InfiniteAirHatch";
    private static final MachineText TEXT = new MachineText(MACHINE_ID);

    public static final class Settings extends MachineSettings {

        public Settings(ConfigReader reader) {
            super(reader, MACHINE_ID, Registration.ALWAYS);
        }

        public final double fillSeconds = decimal("fillSeconds", 1d, "Time to fill the hatch (seconds) | 充满进气仓的时间（秒）");
    }

    private static Settings settings() {
        return TstConfig.machine(Settings.class);
    }

    public GT_MetaTileEntity_Hatch_Air(int id) {
        this(id, "Name" + MACHINE_ID, TEXT.tr("name"), 9);
    }

    public GT_MetaTileEntity_Hatch_Air(final int aID, final String aName, final String aNameRegional, final int aTier) {
        super(aID, aName, aNameRegional, aTier);
        registerTooltipCredits(ID.SHORDINGER);
    }

    public GT_MetaTileEntity_Hatch_Air(final String aName, final int aTier, final String[] aDescription,
        final ITexture[][][] aTextures) {
        super(aName, aTier, aDescription, aTextures);
    }

    @Override
    public MetaTileEntity newMetaEntity(final IGregTechTileEntity aTileEntity) {
        return new GT_MetaTileEntity_Hatch_Air(this.mName, this.mTier, this.mDescriptionArray, this.mTextures);
    }

    @Override
    public String[] getCustomTooltip() {
        return new String[] {
            // #tr
            // # Infinite air supply hatch
            // #zh_CN 无限进气仓
            TEXT.info(1),
            // #tr
            // # Fills to capacity every %s seconds
            // #zh_CN 每%s秒填满内部空间
            TEXT.info(2, settings().fillSeconds) };
    }

    @Override
    public Fluid getFluidToGenerate() {
        int id = this.getBaseMetaTileEntity()
            .getWorld().provider.dimensionId;

        if (id == -1) {
            return Materials.NetherAir.mFluid;
        } else {
            return Materials.Air.getGas(1)
                .getFluid();
        }
    }

    @Override
    public int getAmountOfFluidToGenerate() {
        return 2_000_000_000;
    }

    @Override
    public int getMaxTickTime() {
        return (int) (20 * settings().fillSeconds);
    }

    @Override
    public int getCapacity() {
        return 2_000_000_000;
    }

    @Override
    public boolean doesHatchMeetConditionsToGenerate() {
        return true;
    }

    @Override
    public void generateParticles(World aWorld, String name) {}

    @Override
    public ITexture[] getTexturesActive(final ITexture aBaseTexture) {
        return new ITexture[] { aBaseTexture, TextureFactory.of(TexturesGtBlock.Overlay_Hatch_Muffler_Adv) };
    }

    @Override
    public ITexture[] getTexturesInactive(final ITexture aBaseTexture) {
        return new ITexture[] { aBaseTexture, TextureFactory.of(TexturesGtBlock.Overlay_Hatch_Muffler_Adv) };
    }
}
