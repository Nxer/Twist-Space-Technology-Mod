package com.Nxer.TwistSpaceTechnology.common.machine.balllightning;

import static java.math.BigInteger.ZERO;
import static java.math.BigInteger.valueOf;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.FluidStack;

import com.Nxer.TwistSpaceTechnology.common.machine.TST_BallLightningReactor;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallInventory.Preview;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallInventory.Products;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallInventory.Recipe;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallInventory.Request;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallPlan.Offer;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallPower.Admission;
import com.Nxer.TwistSpaceTechnology.common.machine.balllightning.BallRouting.Rule;

import gregtech.api.enums.GTValues;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.recipe.check.SingleRecipeCheck;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.GTRecipeConstants;
import gregtech.api.util.GTUtility;
import gregtech.nei.formatter.FusionSpecialValueFormatter;
import tectech.recipe.TecTechRecipeMaps;

/** One shared work budget per 20 ticks, including work already paid for. */
public final class BallJobs {

    private Products due = new Products();
    private Products later = new Products();
    private boolean showRate;
    private BigInteger remaining = ZERO;
    private BigInteger slice = ZERO;
    private long held;
    private SingleRecipeCheck running;
    private int cursor;
    private boolean retry;

    public long slots;
    public BigInteger work = ZERO;
    public BigInteger bill = ZERO;

    public boolean hasPending() {
        return remaining.signum() > 0 || !due.isEmpty();
    }

    public boolean needsRetry() {
        return retry || hasPending();
    }

    public Preview preview() {
        if (!due.isEmpty()) return due.preview();
        if (!later.isEmpty()) return later.preview();
        return Preview.EMPTY;
    }

    public boolean showRate() {
        return showRate;
    }

    public boolean settle(TST_BallLightningReactor machine, BallPower power, BallBattery battery, boolean enabled) {
        slots = 0;
        bill = work = ZERO;
        retry = false;
        showRate = false;
        try (BallInventory inputs = new BallInventory(machine)) {
            if (!due.isEmpty()) {
                inputs.deliver(due);
                if (!due.isEmpty()) {
                    machine.setCheckRecipeResult(due.blockedResult());
                    return false;
                }
            }
            if (!enabled) return false;
            machine.setCheckRecipeResult(CheckRecipeResultRegistry.NO_RECIPE);
            if (remaining.signum() > 0) {
                slots = held;
                work = slice.min(remaining);
                remaining = remaining.subtract(work);
                if (remaining.signum() == 0) {
                    due = later;
                    later = new Products();
                }
            }
            UUID network = machine.isWireless() ? machine.getBaseMetaTileEntity()
                .getOwnerUuid() : null;
            int tier = network == null ? battery.voltageTier() : Integer.MAX_VALUE;
            if (machine.isWireless() && network == null || tier < 0) {
                machine.setCheckRecipeResult(CheckRecipeResultRegistry.insufficientPower(1));
                return work.signum() > 0;
            }
            BigInteger balance = battery.balance(network);
            if (balance.signum() == 0) {
                retry = true;
                machine.setCheckRecipeResult(CheckRecipeResultRegistry.insufficientStartupPower(BigInteger.ONE));
            } else if (power.available(work, balance)
                .signum() > 0) {
                    schedule(machine, inputs, battery, power, network, balance, tier);
                }
            if (remaining.signum() == 0) running = null;
            return work.signum() > 0;
        }
    }

    private void schedule(TST_BallLightningReactor machine, BallInventory inputs, BallBattery battery, BallPower power,
        UUID network, BigInteger balance, int tier) {
        List<Request> requests = inputs.beginRound(later.isEmpty() ? due : later);
        if (requests.isEmpty()) return;
        retry = true;
        List<Offer<Recipe>> offers = new ArrayList<>();
        for (Request request : requests) {
            Rule group = machine.getRouting()
                .get(request.color());
            Admission entry = admit(machine, request.recipe(), power, tier, group.allowBoost());
            if (entry == null) continue;
            if (power.discounted(entry.unit())
                .compareTo(balance) > 0) {
                machine.setCheckRecipeResult(
                    CheckRecipeResultRegistry.insufficientStartupPower(power.discounted(entry.unit())));
                continue;
            }
            offers.add(
                new Offer<>(
                    request.recipe(),
                    entry,
                    group.priority(),
                    group.allowBoost(),
                    max -> inputs.reserve(request, max)));
        }
        Recipe paid = running != null && work.signum() > 0 ? new Recipe(running.getRecipeMap(), running.getRecipe())
            : null;
        BallPlan<Recipe> plan = new BallPlan<>(power, work, balance, slots, paid);
        plan.allocate(offers, cursor++);
        if (plan.planned.signum() == 0) return;
        BigInteger cost = plan.cost();
        if (!commit(inputs, battery, network, cost)) return;
        slots = plan.slots;
        bill = cost;
        work = work.add(plan.planned);
        if (plan.order != null) {
            held = slots;
            slice = plan.order.slice();
            remaining = plan.remaining;
            if (remaining.signum() > 0) {
                later = new Products();
                inputs.collectProducts(later);
                running = SingleRecipeCheck.builder(plan.longRecipe.map())
                    .setRecipe(plan.longRecipe.value())
                    .setBefore(new ItemStack[0], new FluidStack[0])
                    .setAfter(new ItemStack[0], new FluidStack[0])
                    .build();
                return;
            }
        }
        // A 20-tick rate would overstate a prepaid order that spans multiple rounds.
        boolean fresh = due.isEmpty();
        inputs.collectProducts(due);
        showRate = fresh && plan.order == null && !due.isEmpty();
    }

    private static boolean commit(BallInventory inputs, BallBattery battery, UUID owner, BigInteger amount) {
        if (!battery.change(owner, amount.negate())) return false;
        boolean committed = false;
        try {
            committed = inputs.commit();
            return committed;
        } finally {
            if (!committed) battery.change(owner, amount);
        }
    }

    private static Admission admit(TST_BallLightningReactor machine, Recipe key, BallPower power, int tier,
        boolean allowBoost) {
        GTRecipe recipe = key.value();
        if (!recipe.mEnabled || recipe.mFakeRecipe) return null;
        int voltage = GTUtility.getTier(recipe.mEUt);
        long base = BallPower.G;
        BigInteger unit = valueOf(recipe.mEUt).multiply(valueOf(recipe.mDuration));
        if (key.map() == RecipeMaps.fusionRecipes) {
            base = recipe.getMetadataOrDefault(GTRecipeConstants.FUSION_THRESHOLD, 0L);
            int required = voltage > 10 ? 6 : FusionSpecialValueFormatter.getFusionTier(base, recipe.mEUt);
            if (machine.getCoilTier() < required) {
                machine.setCheckRecipeResult(CheckRecipeResultRegistry.insufficientMachineTier(required));
                return null;
            }
        } else if (key.map() == TecTechRecipeMaps.godforgePlasmaRecipes) {
            int level = recipe.getMetadataOrDefault(GTRecipeConstants.FOG_PLASMA_TIER, 0);
            boolean multi = recipe.getMetadataOrDefault(GTRecipeConstants.FOG_PLASMA_MULTISTEP, false);
            if (level < 0 || level > 2 || recipe.mFluidOutputs == null) return null;
            long litres = 0;
            for (FluidStack stack : recipe.mFluidOutputs) if (stack != null) litres += stack.amount;
            base <<= level + (multi ? 1 : 0);
            voltage = 11 + level;
            unit = valueOf(31_457_280L << (level * 2)).multiply(valueOf(litres))
                .divide(valueOf(multi ? 2 : 4));
        }
        Admission result = power.admit(base, voltage - tier, machine.getCoilTier(), unit, allowBoost);
        if (result == null) {
            machine.setCheckRecipeResult(
                voltage > tier ? CheckRecipeResultRegistry.insufficientVoltage(GTValues.V[voltage])
                    : CheckRecipeResultRegistry.insufficientStartupPower(valueOf(base)));
        }
        return result;
    }

    public void save(NBTTagCompound tag) {
        if (running != null && remaining.signum() > 0) tag.setTag("inFlight", running.writeToNBT());
        tag.setTag("due", due.save());
        tag.setTag("later", later.save());
        tag.setByteArray("remaining", remaining.toByteArray());
        tag.setByteArray("slice", slice.toByteArray());
        tag.setLong("held", held);
        tag.setInteger("cursor", cursor);
        tag.setLong("slots", slots);
        tag.setByteArray("work", work.toByteArray());
        tag.setByteArray("bill", bill.toByteArray());
    }

    public void load(NBTTagCompound tag) {
        running = SingleRecipeCheck.tryLoad(null, tag.getCompoundTag("inFlight"));
        due = Products.load(tag.getCompoundTag("due"));
        later = Products.load(tag.getCompoundTag("later"));
        remaining = BallBattery.number(tag, "remaining");
        slice = BallBattery.number(tag, "slice");
        held = tag.getLong("held");
        cursor = tag.getInteger("cursor");
        slots = tag.getLong("slots");
        work = BallBattery.number(tag, "work");
        bill = BallBattery.number(tag, "bill");
        showRate = false;
    }
}
