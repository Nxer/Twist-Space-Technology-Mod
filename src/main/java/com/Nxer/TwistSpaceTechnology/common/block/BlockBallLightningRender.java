package com.Nxer.TwistSpaceTechnology.common.block;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.Nxer.TwistSpaceTechnology.common.tile.BallLightningRenderTile;

public final class BlockBallLightningRender extends BlockContainer {

    public static final BlockBallLightningRender INSTANCE = new BlockBallLightningRender();

    private BlockBallLightningRender() {
        super(Material.circuits);
        setBlockName("tst.ball_lightning_render");
        setBlockUnbreakable();
        setResistance(6000000);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int metadata) {
        return new BallLightningRenderTile();
    }

    @Override
    public int getRenderType() {
        return -1;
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
    public boolean canEntityDestroy(IBlockAccess world, int x, int y, int z, Entity entity) {
        return false;
    }

    @Override
    public boolean canCollideCheck(int metadata, boolean hitIfLiquid) {
        return false;
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return null;
    }
}
