package com.Nxer.TwistSpaceTechnology.common.machine.balllightning;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.fluids.FluidStack;

import com.Nxer.TwistSpaceTechnology.common.machine.TST_BallLightningReactor;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.GTCM_MultiMachineBase.FluidStackLong;
import com.Nxer.TwistSpaceTechnology.common.machine.multiMachineClasses.GTCM_MultiMachineBase.ItemStackLong;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.TST_AEStorageCellHelper;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.TST_AEStorageCellHelper.InputSource;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.TST_AEStorageCellInputBus;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.TST_AEStorageCellInputBus.LongItemInputs;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.TST_AEStorageCellInputHatch;
import com.Nxer.TwistSpaceTechnology.common.machine.singleBlock.hatch.TST_AEStorageCellInputHatch.LongFluidInputs;
import com.github.bsideup.jabel.Desugar;

import gregtech.api.metatileentity.implementations.MTEHatchInputDebug;
import gregtech.api.metatileentity.implementations.MTEHatchMultiInput;
import gregtech.api.objects.XSTR;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.recipe.check.SimpleCheckRecipeResult;
import gregtech.api.util.GTOreDictUnificator;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.GTRecipe.GTRecipe_WithAlt;
import gregtech.api.util.GTRecipe.RecipeItemInput;
import gregtech.api.util.GTUtility;
import gregtech.api.util.ParallelHelper;
import gregtech.api.util.shutdown.ShutDownReasonRegistry;
import gregtech.common.tileentities.machines.IDualInputHatch;
import gregtech.common.tileentities.machines.IDualInputInventory;
import gregtech.common.tileentities.machines.IDualInputInventoryWithPattern;
import gregtech.common.tileentities.machines.MTEHatchCraftingInputME;
import gregtech.common.tileentities.machines.MTEHatchInputBusME;
import gregtech.common.tileentities.machines.MTEHatchInputME;
import gtPlusPlus.xmod.gregtech.api.metatileentity.implementations.MTEHatchSolidifier;

public final class BallInventory implements AutoCloseable {

    @Desugar
    record Recipe(RecipeMap<?> map, GTRecipe value) {}

    @Desugar
    record Request(int color, Recipe recipe) {}

    private final TST_BallLightningReactor machine;
    private final Map<Request, List<List<Requirement>>> candidates = new LinkedHashMap<>();
    private final Map<GTRecipe, Long> reservedCopies = new LinkedHashMap<>();
    private final Map<InputSource, Long> reservedInputs = new LinkedHashMap<>();
    private final Map<InputSource, Long> catalysts = new IdentityHashMap<>();
    private final List<Consumption> consumptions = new ArrayList<>();
    private boolean opened;
    private Products outstanding;
    private Products reservedOutputs;

    public BallInventory(TST_BallLightningReactor machine) {
        this.machine = machine;
    }

    /** Bit 0 is unpainted, bits 1..16 are GT dyes. Empty inputs still have configurable routes. */
    public static int inputGroupMask(TST_BallLightningReactor machine) {
        int mask = 0;
        for (IDualInputHatch hatch : machine.mDualInputHatches) {
            var tile = hatch.getBaseMetaTileEntity();
            if (tile != null && !tile.isDead()) mask |= 1 << (tile.getColorization() + 1);
        }
        for (var bus : machine.mInputBusses) {
            if (bus instanceof MTEHatchCraftingInputME || bus instanceof IDualInputHatch) continue;
            if (bus.isValid()) mask |= 1 << (bus.getColor() + 1);
        }
        for (var hatch : machine.mInputHatches) {
            if (hatch instanceof MTEHatchSolidifier || hatch instanceof IDualInputHatch) continue;
            if (hatch.isValid()) mask |= 1 << (hatch.getColor() + 1);
        }
        return mask == 0 ? 1 : mask;
    }

    List<Request> beginRound(Products outstanding) {
        close();
        BallRouting routing = machine.getRouting();
        int tier = machine.getStructureTier();
        if (!routing.hasActiveGroup(tier)) return Collections.emptyList();
        this.outstanding = outstanding;
        reservedOutputs = new Products();
        opened = true;
        machine.startRecipeProcessing();

        Map<Object, Map<Object, InputSource>> sources = new IdentityHashMap<>();
        for (IDualInputHatch hatch : machine.mDualInputHatches) {
            if (hatch.getBaseMetaTileEntity() == null) continue;
            int color = hatch.getBaseMetaTileEntity()
                .getColorization();
            if (!routing.active(color, tier)) continue;
            ItemStack[] shared = hatch.getSharedItems();
            var inventories = hatch.inventories();
            while (inventories.hasNext()) {
                IDualInputInventory slot = inventories.next();
                if (slot.isEmpty()) continue;
                List<InputSource> inputs = new ArrayList<>();
                appendItems(inputs, shared);
                appendItems(inputs, slot.getItemInputs());
                FluidStack[] fluids = slot.getFluidInputs();
                if (fluids != null) {
                    for (FluidStack fluid : fluids) inputs.add(InputSource.of(fluid, fluid));
                }
                scan(color, sources, inputs, slot);
            }
        }

        // GT's color accessor also includes every unpainted hatch. Partition before looking up recipes instead.
        Map<Integer, List<InputSource>> groups = new LinkedHashMap<>();
        for (var bus : GTUtility.filterValidMTEs(machine.mInputBusses)) {
            if (bus instanceof MTEHatchCraftingInputME || bus instanceof IDualInputHatch) continue;
            int color = bus.getColor();
            if (!routing.active(color, tier)) continue;
            List<InputSource> inputs = groups.computeIfAbsent(color, ignored -> new ArrayList<>());
            if (bus instanceof TST_AEStorageCellInputBus cell) {
                LongItemInputs.appendSources(cell, inputs);
                continue;
            }
            Object grid = bus instanceof MTEHatchInputBusME me ? TST_AEStorageCellHelper.getNetwork(me.getProxy())
                : null;
            for (int i = bus.getSizeInventory() - 1; i >= 0; i--) {
                ItemStack item = bus.getStackInSlot(i);
                if (item == null) continue;
                Object owner = grid != null && i < MTEHatchInputBusME.SLOT_COUNT ? grid : item;
                inputs.add(InputSource.of(owner, item));
            }
        }
        for (var hatch : GTUtility.filterValidMTEs(machine.mInputHatches)) {
            if (hatch instanceof MTEHatchSolidifier || hatch instanceof IDualInputHatch) continue;
            int color = hatch.getColor();
            if (!routing.active(color, tier)) continue;
            List<InputSource> inputs = groups.computeIfAbsent(color, ignored -> new ArrayList<>());
            if (hatch instanceof TST_AEStorageCellInputHatch cell) {
                LongFluidInputs.appendSources(cell, inputs);
            } else if (hatch instanceof MTEHatchInputME me) {
                Object grid = TST_AEStorageCellHelper.getNetwork(me.getProxy());
                for (FluidStack fluid : me.getStoredFluids())
                    inputs.add(InputSource.of(grid == null ? fluid : grid, fluid));
            } else if (hatch instanceof MTEHatchMultiInput multi) {
                for (FluidStack fluid : multi.getStoredFluid()) inputs.add(InputSource.of(fluid, fluid));
            } else if (hatch instanceof MTEHatchInputDebug debug) {
                for (FluidStack fluid : debug.getFluidList()) {
                    if (fluid != null)
                        inputs.add(InputSource.of(hatch, GTUtility.copyAmount(Integer.MAX_VALUE, fluid)));
                }
            } else {
                FluidStack fluid = hatch.getFillableStack();
                inputs.add(InputSource.of(fluid, fluid));
            }
        }
        groups.forEach((color, inputs) -> scan(color, sources, inputs, null));
        return new ArrayList<>(candidates.keySet());
    }

    private static void appendItems(List<InputSource> inputs, ItemStack[] items) {
        if (items != null) {
            for (ItemStack item : items) inputs.add(InputSource.of(item, item));
        }
    }

    private void scan(int color, Map<Object, Map<Object, InputSource>> sources, List<InputSource> inputs,
        IDualInputInventory slot) {
        Set<InputSource> scope = new LinkedHashSet<>();
        for (InputSource input : inputs) {
            InputSource registered = input == null ? null : input.register(sources);
            if (registered != null) scope.add(registered);
        }
        if (scope.isEmpty()) return;
        List<ItemStack> items = new ArrayList<>();
        List<FluidStack> fluids = new ArrayList<>();
        for (InputSource source : scope) {
            int amount = (int) Math.min(Integer.MAX_VALUE, source.amount);
            if (source.template instanceof ItemStack item) items.add(GTUtility.copyAmountUnsafe(amount, item));
            else fluids.add(GTUtility.copyAmount(amount, (FluidStack) source.template));
        }
        ItemStack[] itemArray = items.toArray(new ItemStack[0]);
        FluidStack[] fluidArray = fluids.toArray(new FluidStack[0]);
        for (int mode = BallRouting.ARC; mode <= BallRouting.PLASMA; mode++) {
            if (!machine.getRouting()
                .matches(color, machine.getStructureTier(), mode)) continue;
            RecipeMap<?> map = TST_BallLightningReactor.recipeMapFor(mode);
            Predicate<GTRecipe> filter = ignored -> true;
            if (slot instanceof IDualInputInventoryWithPattern pattern && pattern.shouldBeCached()) {
                var request = pattern.getPatternInputs();
                Set<GTRecipe> recipes = map.findRecipeQuery()
                    .items(request.inputItems)
                    .fluids(request.inputFluid)
                    .specialSlot(machine.getControllerSlot())
                    .findAll()
                    .collect(Collectors.toSet());
                if (recipes.isEmpty()) continue;
                filter = recipes::contains;
            }
            map.findRecipeQuery()
                .items(itemArray)
                .fluids(fluidArray)
                .specialSlot(machine.getControllerSlot())
                .dontCheckStackSizes(true)
                .filter(filter)
                .findAll()
                .distinct()
                .forEach(
                    recipe -> candidates
                        .computeIfAbsent(new Request(color, new Recipe(map, recipe)), ignored -> new ArrayList<>())
                        .add(requirements(recipe, scope)));
        }
    }

    private static List<Requirement> requirements(GTRecipe recipe, Set<InputSource> scope) {
        List<Requirement> requirements = new ArrayList<>();
        for (int i = 0; i < recipe.mInputs.length; i++) {
            ItemStack stack = recipe.mInputs[i];
            if (stack == null) continue;
            RecipeItemInput ingredient = new RecipeItemInput(stack.copy(), recipe.isNBTSensitive);
            if (recipe instanceof GTRecipe_WithAlt alt) {
                int oreId = alt.mOreDictIds != null && i < alt.mOreDictIds.length ? alt.mOreDictIds[i] : -1;
                if (oreId >= 0) {
                    ItemStack[] items = alt.mOreDictAlt != null && i < alt.mOreDictAlt.length ? alt.mOreDictAlt[i]
                        : null;
                    ingredient = new RecipeItemInput(
                        oreId,
                        stack.copy(),
                        stack.stackSize,
                        recipe.isNBTSensitive,
                        items);
                }
            }
            List<InputSource> matching = new ArrayList<>();
            for (InputSource input : scope) {
                if (input.template instanceof ItemStack item
                    && ingredient.matchesRecipe(GTOreDictUnificator.getAssociation(item), item)) {
                    matching.add(input);
                }
            }
            requirements.add(
                new Requirement(
                    Collections.singletonList(new Option(stack.stackSize, matching)),
                    recipe.getInputChance(i)));
        }
        for (int i = 0; i < recipe.mFluidInputs.length; i++) {
            FluidStack stack = recipe.mFluidInputs[i];
            if (stack == null || stack.amount <= 0) continue;
            FluidStack[] alternatives = recipe.mAltFluidInputs != null && i < recipe.mAltFluidInputs.length
                && recipe.mAltFluidInputs[i] != null ? recipe.mAltFluidInputs[i] : new FluidStack[] { stack };
            List<Option> options = new ArrayList<>();
            for (FluidStack alternative : alternatives) {
                if (alternative == null || alternative.amount <= 0) continue;
                List<InputSource> matching = new ArrayList<>();
                for (InputSource input : scope) {
                    if (input.template instanceof FluidStack fluid && fluid.isFluidEqual(alternative)) {
                        matching.add(input);
                    }
                }
                options.add(new Option(alternative.amount, matching));
            }
            if (!options.isEmpty()) requirements.add(new Requirement(options, recipe.getFluidInputChance(i)));
        }
        // Take narrow matches and secure catalysts before spending interchangeable ingredients.
        requirements.sort(
            Comparator.<Requirement>comparingInt(
                requirement -> requirement.options()
                    .get(0)
                    .amount() > 0 ? 1 : 0)
                .thenComparingInt(
                    requirement -> requirement.options()
                        .stream()
                        .mapToInt(
                            option -> option.sources()
                                .size())
                        .sum()));
        return requirements;
    }

    long reserve(Request request, long max) {
        if (!opened || max <= 0) return 0;
        GTRecipe recipe = request.recipe()
            .value();
        Plan chosen = plan(request, max);
        if (chosen.copies == 0) return 0;
        if (!outputFits(recipe, chosen.copies)) {
            long low = 0;
            long high = chosen.copies - 1;
            while (low < high) {
                long mid = upperMid(low, high);
                if (outputFits(recipe, mid)) low = mid;
                else high = mid - 1;
            }
            if (low == 0) return 0;
            chosen = plan(request, low);
        }

        reservedCopies.merge(recipe, chosen.copies, Math::addExact);
        reservedOutputs.add(recipeProducts(recipe, chosen.copies, true));
        chosen.inputs.forEach((source, amount) -> reservedInputs.merge(source, amount, Math::addExact));
        catalysts.putAll(chosen.catalysts);
        consumptions.addAll(chosen.consumptions);
        return chosen.copies;
    }

    private Plan plan(Request request, long max) {
        Plan batch = new Plan();
        for (List<Requirement> scope : candidates.getOrDefault(request, Collections.emptyList())) {
            long limit = max - batch.copies;
            for (Requirement requirement : scope) {
                if (requirement.options()
                    .get(0)
                    .amount() <= 0) continue;
                long capacity = 0;
                for (Option option : requirement.options()) {
                    capacity = Math.max(capacity, capacity(option, batch, null));
                }
                limit = Math.min(limit, capacity);
            }
            if (limit == 0) continue;
            Plan allocation = allocate(scope, batch, limit);
            if (allocation == null) {
                long low = 0;
                long high = limit - 1;
                while (low < high) {
                    long mid = upperMid(low, high);
                    if (allocate(scope, batch, mid) != null) low = mid;
                    else high = mid - 1;
                }
                if (low == 0) continue;
                allocation = allocate(scope, batch, low);
            }
            batch.add(allocation);
            if (batch.copies == max) break;
        }
        return batch;
    }

    private Plan allocate(List<Requirement> requirements, Plan batch, long copies) {
        Plan allocation = new Plan();
        allocation.copies = copies;
        for (Requirement requirement : requirements) {
            if (requirement.options()
                .get(0)
                .amount() <= 0) {
                if (!reserveCatalyst(
                    requirement.options()
                        .get(0),
                    batch,
                    allocation)) return null;
                continue;
            }
            Option best = null;
            long capacity = -1;
            for (Option option : requirement.options()) {
                long optionCapacity = capacity(option, batch, allocation);
                if (optionCapacity > capacity) {
                    capacity = optionCapacity;
                    best = option;
                }
            }
            if (copies > capacity) return null;
            long left = copies * best.amount();
            Map<InputSource, Long> take = new LinkedHashMap<>();
            for (InputSource source : best.sources()) {
                long amount = Math.min(left, remaining(source, batch, allocation));
                if (amount == 0) continue;
                allocation.inputs.merge(source, amount, Math::addExact);
                take.put(source, amount);
                left -= amount;
                if (left == 0) break;
            }
            if (!take.isEmpty()) {
                allocation.consumptions.add(new Consumption(take, best.amount(), copies, requirement.chance()));
            }
        }
        return allocation;
    }

    private boolean reserveCatalyst(Option option, Plan batch, Plan allocation) {
        for (InputSource source : option.sources()) {
            if (source.amount == 0 || retained(source, batch, allocation) > 0) return true;
        }
        for (InputSource source : option.sources()) {
            if (remaining(source, batch, allocation) > 0) {
                allocation.catalysts.put(source, 1L);
                return true;
            }
        }
        return false;
    }

    private long capacity(Option option, Plan batch, Plan allocation) {
        long amount = 0;
        for (InputSource source : option.sources()) {
            long available = remaining(source, batch, allocation);
            amount += Math.min(available, Long.MAX_VALUE - amount);
        }
        return amount / option.amount();
    }

    private long retained(InputSource source, Plan batch, Plan allocation) {
        long retained = Math.max(catalysts.getOrDefault(source, 0L), batch.catalysts.getOrDefault(source, 0L));
        return allocation == null ? retained : Math.max(retained, allocation.catalysts.getOrDefault(source, 0L));
    }

    private long remaining(InputSource source, Plan batch, Plan allocation) {
        long spent = reservedInputs.getOrDefault(source, 0L) + batch.inputs.getOrDefault(source, 0L);
        if (allocation != null) spent += allocation.inputs.getOrDefault(source, 0L);
        return source.amount - spent - retained(source, batch, allocation);
    }

    private static long upperMid(long low, long high) {
        return high - (high - low) / 2;
    }

    private boolean outputFits(GTRecipe recipe, long copies) {
        if (copies > Long.MAX_VALUE - reservedCopies.getOrDefault(recipe, 0L)) return false;
        Products combined = new Products();
        try {
            combined.add(reservedOutputs);
            combined.add(recipeProducts(recipe, copies, true));
            if (!outstanding.canAdd(combined)) return false;
        } catch (ArithmeticException ignored) {
            return false;
        }
        if (!machine.protectsExcessItem() && !machine.protectsExcessFluid()) return true;
        BallOutput transaction = new BallOutput(machine, true);
        outstanding.offer(transaction, null);
        return combined.offer(transaction, null);
    }

    /** GT ME hatches verify and finalize their stocked input snapshots when the round closes. */
    public boolean commit() {
        if (!opened) return false;
        boolean extracted = false;
        machine.setCheckRecipeResult(CheckRecipeResultRegistry.SUCCESSFUL);
        try {
            for (var entry : reservedInputs.entrySet()) {
                InputSource source = entry.getKey();
                if (source.available.getAsLong() < entry.getValue() + catalysts.getOrDefault(source, 0L)) return false;
            }
            for (var entry : catalysts.entrySet()) {
                InputSource source = entry.getKey();
                if (!reservedInputs.containsKey(source) && source.available.getAsLong() < entry.getValue())
                    return false;
            }
            Map<InputSource, Long> actual = new LinkedHashMap<>();
            for (Consumption consumption : consumptions) {
                long left = consumption.amount()
                    * outputMultiplier(Math.min(10000, consumption.chance()), consumption.copies(), false);
                for (var entry : consumption.take()
                    .entrySet()) {
                    long amount = Math.min(left, entry.getValue());
                    if (amount > 0) actual.merge(entry.getKey(), amount, Math::addExact);
                    left -= amount;
                }
            }
            extracted = true;
            for (var entry : actual.entrySet()) {
                if (entry.getKey().extract.applyAsLong(entry.getValue()) != entry.getValue()) {
                    // A direct withdrawal can already have consumed stock. Do not retry it automatically.
                    machine.stopMachine(ShutDownReasonRegistry.CRITICAL_NONE);
                    machine.setCheckRecipeResult(
                        SimpleCheckRecipeResult.ofFailurePersistOnShutdown(
                            entry.getKey().template instanceof ItemStack ? "stocking_bus_fail_extraction"
                                : "stocking_hatch_fail_extraction"));
                    extracted = false;
                    break;
                }
            }
        } finally {
            opened = false;
            machine.endRecipeProcessing();
            machine.updateSlots();
            if (!extracted && machine.getCheckRecipeResult()
                .wasSuccessful()) {
                machine.setCheckRecipeResult(CheckRecipeResultRegistry.NO_RECIPE);
            }
        }
        return extracted && machine.getCheckRecipeResult()
            .wasSuccessful();
    }

    @Override
    public void close() {
        if (opened) {
            opened = false;
            machine.endRecipeProcessing();
        }
        candidates.clear();
        reservedCopies.clear();
        reservedInputs.clear();
        catalysts.clear();
        consumptions.clear();
        outstanding = null;
        reservedOutputs = null;
    }

    void collectProducts(Products target) {
        if (reservedCopies.size() <= 1) {
            reservedCopies.forEach((recipe, copies) -> target.add(recipeProducts(recipe, copies, false)));
            return;
        }

        // Roll and deliver in scheduling order. Only the display follows input discovery order.
        Products display = new Products();
        display.add(target);
        Map<GTRecipe, Products> batches = new HashMap<>();
        reservedCopies.forEach((recipe, copies) -> {
            Products batch = recipeProducts(recipe, copies, false);
            target.add(batch);
            batches.put(recipe, batch);
        });
        for (Request request : candidates.keySet()) {
            Products batch = batches.remove(
                request.recipe()
                    .value());
            if (batch != null) display.add(batch);
        }
        target.preview = display.preview();
    }

    public void deliver(Products products) {
        if (products.isEmpty()) return;
        BallOutput transaction = new BallOutput(machine, false);
        Products remaining = new Products();
        products.offer(transaction, remaining);
        transaction.commit();
        products.items.clear();
        products.fluids.clear();
        products.add(remaining);
    }

    private static Products recipeProducts(GTRecipe recipe, long copies, boolean upperBound) {
        Products products = new Products();
        for (int i = 0; i < recipe.mOutputs.length; i++) {
            ItemStack item = recipe.mOutputs[i];
            if (item != null && item.stackSize > 0) {
                long multiplier = outputMultiplier(recipe.getOutputChance(i), copies, upperBound);
                products.add(item, Math.multiplyExact(item.stackSize, multiplier));
            }
        }
        for (int i = 0; i < recipe.mFluidOutputs.length; i++) {
            FluidStack fluid = recipe.mFluidOutputs[i];
            if (fluid != null && fluid.amount > 0) {
                long multiplier = outputMultiplier(recipe.getFluidOutputChance(i), copies, upperBound);
                products.add(fluid, Math.multiplyExact(fluid.amount, multiplier));
            }
        }
        return products;
    }

    private static long outputMultiplier(int chance, long copies, boolean upperBound) {
        if (chance <= 0 || copies == 0) return 0;
        int whole = chance / 10000;
        int fraction = chance % 10000;
        long guaranteed = Math.multiplyExact(whole, copies);
        if (fraction == 0) return guaranteed;
        if (upperBound) return Math.addExact(guaranteed, copies);
        if (copies <= Integer.MAX_VALUE) {
            return Math
                .addExact(guaranteed, ParallelHelper.calculateIntegralChancedOutputMultiplier(fraction, (int) copies));
        }
        // GT also uses a normal approximation once the tails fit inside the possible output range.
        double probability = fraction / 10000.0;
        double mean = copies * probability;
        double spread = Math.sqrt(mean * (1 - probability));
        long rolled = Math.round(mean + spread * XSTR.XSTR_INSTANCE.nextGaussian());
        return Math.addExact(guaranteed, Math.max(0L, Math.min(copies, rolled)));
    }

    @Desugar
    private record Requirement(List<Option> options, int chance) {}

    @Desugar
    private record Option(int amount, List<InputSource> sources) {}

    @Desugar
    private record Consumption(Map<InputSource, Long> take, int amount, long copies, int chance) {}

    private static final class Plan {

        private long copies;
        private final Map<InputSource, Long> inputs = new LinkedHashMap<>();
        private final Map<InputSource, Long> catalysts = new IdentityHashMap<>();
        private final List<Consumption> consumptions = new ArrayList<>();

        private void add(Plan plan) {
            copies += plan.copies;
            plan.inputs.forEach((source, amount) -> inputs.merge(source, amount, Math::addExact));
            catalysts.putAll(plan.catalysts);
            consumptions.addAll(plan.consumptions);
        }
    }

    @Desugar
    public record Preview(List<ItemStackLong> items, List<FluidStackLong> fluids, int hidden) {

        private static final int DISPLAY_LIMIT = 8;
        static final Preview EMPTY = new Preview(Collections.emptyList(), Collections.emptyList(), 0);

        // Only copy final, rolled products. Never expose the delivery buffer to GUI synchronization.
        static Preview capture(Collection<Product<ItemStack>> items, Collection<Product<FluidStack>> fluids) {
            if (items.isEmpty() && fluids.isEmpty()) return EMPTY;
            List<ItemStackLong> itemRows = new ArrayList<>(Math.min(items.size(), DISPLAY_LIMIT));
            for (Product<ItemStack> item : items) {
                if (itemRows.size() == DISPLAY_LIMIT) break;
                itemRows.add(
                    new ItemStackLong(
                        item.template()
                            .copy(),
                        item.amount()));
            }
            List<FluidStackLong> fluidRows = new ArrayList<>(Math.min(fluids.size(), DISPLAY_LIMIT));
            for (Product<FluidStack> fluid : fluids) {
                if (fluidRows.size() == DISPLAY_LIMIT) break;
                fluidRows.add(
                    new FluidStackLong(
                        fluid.template()
                            .copy(),
                        fluid.amount()));
            }
            return new Preview(
                Collections.unmodifiableList(itemRows),
                Collections.unmodifiableList(fluidRows),
                items.size() + fluids.size() - itemRows.size() - fluidRows.size());
        }
    }

    public static final class Products {

        private final Map<GTUtility.ItemId, Product<ItemStack>> items = new LinkedHashMap<>();
        private final Map<GTUtility.FluidId, Product<FluidStack>> fluids = new LinkedHashMap<>();
        private Preview preview;

        Preview preview() {
            if (preview == null) preview = Preview.capture(items.values(), fluids.values());
            return preview;
        }

        public boolean isEmpty() {
            return items.isEmpty() && fluids.isEmpty();
        }

        CheckRecipeResult blockedResult() {
            return items.isEmpty() ? CheckRecipeResultRegistry.FLUID_OUTPUT_FULL
                : CheckRecipeResultRegistry.ITEM_OUTPUT_FULL;
        }

        public void add(Products other) {
            preview = null;
            other.items.forEach((id, product) -> items.merge(id, product, Product::add));
            other.fluids.forEach((id, product) -> fluids.merge(id, product, Product::add));
        }

        private boolean canAdd(Products other) {
            return canAdd(items, other.items) && canAdd(fluids, other.fluids);
        }

        private static <K, T> boolean canAdd(Map<K, Product<T>> buffer, Map<K, Product<T>> additional) {
            for (var entry : additional.entrySet()) {
                Product<T> existing = buffer.get(entry.getKey());
                if (existing != null && existing.amount() > Long.MAX_VALUE - entry.getValue()
                    .amount()) return false;
            }
            return true;
        }

        private void add(ItemStack stack, long amount) {
            if (amount <= 0) return;
            ItemStack template = GTUtility.copyAmountUnsafe(1, stack);
            items.merge(GTUtility.ItemId.createNoCopy(template), new Product<>(template, amount), Product::add);
        }

        private void add(FluidStack stack, long amount) {
            if (amount <= 0) return;
            FluidStack template = GTUtility.copyAmount(1, stack);
            fluids.merge(GTUtility.FluidId.create(template), new Product<>(template, amount), Product::add);
        }

        private boolean offer(BallOutput output, Products remaining) {
            boolean complete = true;
            for (Product<ItemStack> product : items.values()) {
                long left = output.remainder(product.template(), product.amount());
                if (left > 0) {
                    complete = false;
                    if (remaining != null) remaining.add(product.template(), left);
                }
            }
            for (Product<FluidStack> product : fluids.values()) {
                long left = output.remainder(product.template(), product.amount());
                if (left > 0) {
                    complete = false;
                    if (remaining != null) remaining.add(product.template(), left);
                }
            }
            return complete;
        }

        public NBTTagCompound save() {
            NBTTagCompound tag = new NBTTagCompound();
            NBTTagList itemTags = new NBTTagList();
            for (Product<ItemStack> product : items.values()) {
                NBTTagCompound entry = product.template()
                    .writeToNBT(new NBTTagCompound());
                entry.setLong("quantity", product.amount());
                itemTags.appendTag(entry);
            }
            tag.setTag("items", itemTags);
            NBTTagList fluidTags = new NBTTagList();
            for (Product<FluidStack> product : fluids.values()) {
                NBTTagCompound entry = product.template()
                    .writeToNBT(new NBTTagCompound());
                entry.setLong("quantity", product.amount());
                fluidTags.appendTag(entry);
            }
            tag.setTag("fluids", fluidTags);
            return tag;
        }

        public static Products load(NBTTagCompound tag) {
            Products products = new Products();
            NBTTagList itemTags = tag.getTagList("items", 10);
            for (int i = 0; i < itemTags.tagCount(); i++) {
                NBTTagCompound entry = itemTags.getCompoundTagAt(i);
                ItemStack item = ItemStack.loadItemStackFromNBT(entry);
                if (item != null) products.add(item, entry.getLong("quantity"));
            }
            NBTTagList fluidTags = tag.getTagList("fluids", 10);
            for (int i = 0; i < fluidTags.tagCount(); i++) {
                NBTTagCompound entry = fluidTags.getCompoundTagAt(i);
                FluidStack fluid = FluidStack.loadFluidStackFromNBT(entry);
                if (fluid != null) products.add(fluid, entry.getLong("quantity"));
            }
            return products;
        }
    }

    @Desugar
    record Product<T> (T template, long amount) {

        private Product<T> add(Product<T> other) {
            return new Product<>(template, Math.addExact(amount, other.amount));
        }
    }
}
