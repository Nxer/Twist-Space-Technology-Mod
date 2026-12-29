package com.Nxer.TwistSpaceTechnology.common.modularizedMachine.modularHatches.PowerConsumptionControllers;

import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.ModularizedMachineLogic.IModularizedMachine;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.ModularizedMachineLogic.ModularizedMachineBase;
import com.Nxer.TwistSpaceTechnology.common.modularizedMachine.modularHatches.IStaticModularHatch;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;

import gregtech.api.interfaces.ITexture;

public abstract class StaticPowerConsumptionControllerBase extends PowerConsumptionControllerBase
    implements IStaticModularHatch {

    protected StaticPowerConsumptionControllerBase(int id, int tier, MachineText text) {
        super(id, tier, text);
    }

    public StaticPowerConsumptionControllerBase(String aName, int aTier, String[] aDescription,
        ITexture[][][] aTextures) {
        super(aName, aTier, aDescription, aTextures);
    }

    @Override
    public void onCheckMachine(ModularizedMachineBase<?> machine) {
        if (machine instanceof IModularizedMachine.ISupportPowerConsumptionController supportPowerConsumptionController) {
            float p = supportPowerConsumptionController.getStaticPowerConsumptionParameterValue();
            if (p <= 0) {
                throw new RuntimeException("Error: Power Consumption Multiplier is 0 at machine - " + machine);
            }

            float tp = getPowerConsumptionMultiplier();
            if (tp <= 0) {
                throw new RuntimeException(
                    "Error: Power Consumption Multiplier is 0. Please try to change your settings at " + this);
            }

            supportPowerConsumptionController.setStaticPowerConsumptionParameterValue(p * tp);
        }
    }

}
