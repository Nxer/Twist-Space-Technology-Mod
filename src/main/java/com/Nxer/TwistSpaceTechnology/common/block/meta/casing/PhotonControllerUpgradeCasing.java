package com.Nxer.TwistSpaceTechnology.common.block.meta.casing;

import com.Nxer.TwistSpaceTechnology.common.block.meta.TstMetaBlockMachine;
import com.Nxer.TwistSpaceTechnology.common.machine.GT_TileEntity_PreciseHighEnergyPhotonicQuantumMaster;
import com.Nxer.TwistSpaceTechnology.config.TstConfig;

public class PhotonControllerUpgradeCasing extends TstMetaBlockMachine {

    public PhotonControllerUpgradeCasing() {
        // #tr tile.tst.photon_controller_upgrades.name
        // # Photon Controller Upgrade
        // #zh_CN 光子掌控者升级
        super("PhotonControllerUpgrades");
        this.setHardness(9.0F);
        this.setResistance(5.0F);
        this.setHarvestLevel("wrench", 1);
    }

    /**
     * The Speed Increment of the Upgrade Casing.
     * Total Speed Increment is the sum of each Upgrade Casing.
     * Total value 10,000 means time cost *0.5 .
     */
    public static int[] speedIncrements() {
        return TstConfig
            .machine(GT_TileEntity_PreciseHighEnergyPhotonicQuantumMaster.Settings.class).upgradeSpeedIncrements;
    }

    public int getSpeedIncrement(int meta) {
        return speedIncrements()[meta];
    }

    public void setSpeedIncrement(int speedIncrement, int meta) {
        speedIncrements()[meta] = speedIncrement;
    }

}
