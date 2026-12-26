package com.Nxer.TwistSpaceTechnology.common.block;

import java.util.ArrayList;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import com.Nxer.TwistSpaceTechnology.common.tile.TileMiracleTopRender;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.GregTechAPI;

/**
 * Invisible carrier block for {@link TileMiracleTopRender} TESR dynamic ring rendering.
 * <p>
 * While the machine is virtualised the carrier is a piece of its structure, standing in for one quantum glass of the
 * tube around the centre column, and it announces its coming and going like any casing does: the machine update it
 * causes travels down the column to the controller, whose next structure check finds the tube incomplete, puts the
 * solid tube back and switches the animation off: a carrier can only be lost to something outside the machine, see
 * {@link com.Nxer.TwistSpaceTechnology.common.machine.TST_MiracleTop_Exp}. The machine's own virtualise and restore run
 * with those updates switched off, so they never set one off themselves.
 */
public class BlockMiracleTopRender extends Block {

    public BlockMiracleTopRender() {
        super(Material.iron);
        setBlockName("tst.miracle_top_exp.render");
        setHardness(-1.0F);
        setResistance(20.0F);
        setLightLevel(0.0F);
        GregTechAPI.registerMachineBlock(this, -1);
    }

    @Override
    public void onBlockAdded(World aWorld, int aX, int aY, int aZ) {
        if (GregTechAPI.isMachineBlock(this, aWorld.getBlockMetadata(aX, aY, aZ))) {
            GregTechAPI.causeMachineUpdate(aWorld, aX, aY, aZ);
        }
    }

    @Override
    public void breakBlock(World aWorld, int aX, int aY, int aZ, Block aBlock, int aMetaData) {
        if (GregTechAPI.isMachineBlock(this, aMetaData)) {
            GregTechAPI.causeMachineUpdate(aWorld, aX, aY, aZ);
        }
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean canRenderInPass(int pass) {
        return true;
    }

    @Override
    public int getRenderType() {
        return -1;
    }

    @Override
    public boolean hasTileEntity(int metadata) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, int metadata) {
        return new TileMiracleTopRender();
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
        return new ArrayList<>();
    }

    @Override
    public boolean isCollidable() {
        return false;
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World worldIn, int x, int y, int z) {
        return null;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public AxisAlignedBB getSelectedBoundingBoxFromPool(World worldIn, int x, int y, int z) {
        return null;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        // Rendered entirely by MiracleTopExpRenderer TESR.
    }
}
