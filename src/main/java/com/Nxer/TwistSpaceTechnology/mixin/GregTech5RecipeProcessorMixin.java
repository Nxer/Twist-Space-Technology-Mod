package com.Nxer.TwistSpaceTechnology.mixin;

import net.minecraftforge.fluids.FluidStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import com.Nxer.TwistSpaceTechnology.common.material.BECCondensates;

import codechicken.nei.PositionedStack;

@Pseudo
@Mixin(targets = "com.github.vfyjxf.nee.processor.GregTech5RecipeProcessor", remap = false)
public abstract class GregTech5RecipeProcessorMixin {

    // Reuse NEE's decoded display stack. Older NEE versions have no condensate conversion step.
    @Inject(
        method = "disentangle",
        at = @At(
            value = "INVOKE",
            target = "Lgregtech/api/enums/CondensateType;getCondensateType(Lnet/minecraftforge/fluids/Fluid;)Lgregtech/api/enums/CondensateType;"),
        locals = LocalCapture.CAPTURE_FAILHARD,
        cancellable = true,
        require = 0)
    private static void tst$disentangleAdditionalCondensates(PositionedStack input,
        CallbackInfoReturnable<PositionedStack> cir, FluidStack fluid) {
        FluidStack source = BECCondensates.getSourceForCondensate(fluid);
        if (source != null) cir.setReturnValue(new PositionedStack(source, input.relx, input.rely));
    }
}
