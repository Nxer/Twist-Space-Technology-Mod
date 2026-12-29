package com.Nxer.TwistSpaceTechnology.util.text;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import com.Nxer.TwistSpaceTechnology.config.machine.MachineDefaults.Processing;

import cpw.mods.fml.relauncher.ReflectionHelper;
import gregtech.GTMod;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.api.util.tooltip.TooltipTier;

/**
 * Adds machine text, ordinary-page notes and shape dimensions to the GregTech tooltip.
 */
public class TSTMultiblockTooltipBuilder extends MultiblockTooltipBuilder {

    private static final String TAB = "   ";
    private static final String OLD_PROJECTOR_TOOLTIP = EnumChatFormatting.WHITE
        + StatCollector.translateToLocal("GT5U.MBTT.Structure.SeeStructure1")
        + EnumChatFormatting.BLUE
        + " Structure"
        + EnumChatFormatting.DARK_BLUE
        + "Lib "
        + EnumChatFormatting.RESET
        + EnumChatFormatting.WHITE
        + StatCollector.translateToLocal("GT5U.MBTT.Structure.SeeStructure2");

    private enum Note {
        PERFECT_OC,
        CHISEL_CHANNEL
    }

    private final MachineText text;
    private final Set<Note> notes = new LinkedHashSet<>();
    private int subtitleIndex = -1;
    private Supplier<String> animatedSubtitle;
    private boolean autoPerfectOC;
    private EnumChatFormatting pendingColor;
    private int pendingLength;

    public TSTMultiblockTooltipBuilder() {
        text = null;
    }

    public TSTMultiblockTooltipBuilder(MachineText text) {
        this.text = Objects.requireNonNull(text);
    }

    public TSTMultiblockTooltipBuilder(MachineText text, Processing processing) {
        this(text);
        autoPerfectOC = processing.perfectOverclockOr(false);
    }

    private MachineText machineText() {
        if (text == null)
            throw new IllegalStateException("Pass MachineText to the tooltip builder to use relative keys");
        return text;
    }

    public TSTMultiblockTooltipBuilder addMachineType() {
        return addMachineType(machineText().tr("tooltip.machine_type"));
    }

    public TSTMultiblockTooltipBuilder addControllerInfo() {
        return addInfo(machineText().tr("tooltip.controller"));
    }

    /** One animated subtitle per tooltip. Reject a second call before adding another line. */
    public TSTMultiblockTooltipBuilder addAnimatedSubtitle(String text, Supplier<String> animation) {
        if (animatedSubtitle != null) throw new IllegalStateException("An animated subtitle is already set");
        Objects.requireNonNull(text);
        Objects.requireNonNull(animation);
        flushSeparator();
        // GT exposes only the finished array. Read the actual insertion index once, including multi-line helpers.
        List<?> lines = ReflectionHelper.getPrivateValue(MultiblockTooltipBuilder.class, this, "iLines");
        subtitleIndex = lines.size();
        animatedSubtitle = animation;
        super.addInfo(text);
        return this;
    }

    @Override
    public String[] getInformation() {
        String[] lines = super.getInformation();
        if (animatedSubtitle == null || lines == null) return lines;
        String current = animatedSubtitle.get();
        if (lines[subtitleIndex].equals(current)) return lines;
        lines = lines.clone();
        lines[subtitleIndex] = current;
        return lines;
    }

    public TSTMultiblockTooltipBuilder addInfo(int line, Object... values) {
        return addInfo(machineText().info(line, values));
    }

    public TSTMultiblockTooltipBuilder addStructureInfo(int line, Object... values) {
        return addStructureInfo(machineText().structure(line, values));
    }

    @Override
    public TSTMultiblockTooltipBuilder addStructureInfo(String info) {
        super.addStructureInfo(info);
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder addPerfectOCInfo() {
        return addPerfectOCInfo(true);
    }

    /** An explicit choice, including false, takes precedence over the whole-machine setting. */
    public TSTMultiblockTooltipBuilder addPerfectOCInfo(boolean enabled) {
        autoPerfectOC = false;
        if (enabled) notes.add(Note.PERFECT_OC);
        return this;
    }

    public TSTMultiblockTooltipBuilder addChiselChannelInfo() {
        notes.add(Note.CHISEL_CHANNEL);
        return this;
    }

    private void appendChiselChannelInfo() {
        // #tr tst.shared.machine_tooltip.chisel_channel
        // # Use {\BLUE}channel:{\YELLOW}chisel{\GRAY} to auto-convert Chisel blocks. Check NEI for valid variants.
        // #zh_CN 搭建时可用 {\BLUE}信道:{\YELLOW}chisel{\GRAY} 自动转换凿子方块, 可在 NEI 预览可用方块.
        super.addInfo(StatCollector.translateToLocal("tst.shared.machine_tooltip.chisel_channel"));
    }

    @Override
    public TSTMultiblockTooltipBuilder addSeparator() {
        super.addSeparator();
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder addSeparator(EnumChatFormatting color) {
        super.addSeparator(color);
        return this;
    }

    // Keep a manual divider until the next ordinary line or the first note consumes it.
    @Override
    public TSTMultiblockTooltipBuilder addSeparator(EnumChatFormatting color, int length) {
        if (pendingColor == null) {
            pendingColor = color;
            pendingLength = length;
        }
        return this;
    }

    private void flushSeparator() {
        if (pendingColor == null) return;
        super.addSeparator(pendingColor, pendingLength);
        pendingColor = null;
    }

    @Override
    public TSTMultiblockTooltipBuilder toolTipFinisher(EnumChatFormatting separatorColor, int separatorLength) {
        finishInformation(super::addSeparator);
        super.toolTipFinisher(separatorColor, separatorLength);
        return this;
    }

    // Let GT render the divider in the player's chosen style, independently of its LSHIFT prompt.
    private void finishInformation(BiConsumer<EnumChatFormatting, Integer> divider) {
        if (autoPerfectOC) addPerfectOCInfo();
        if (notes.isEmpty()) return;
        if (pendingColor == null) addSeparator();
        divider.accept(pendingColor, pendingLength);
        pendingColor = null;
        for (Note note : notes) {
            switch (note) {
                case PERFECT_OC -> super.addPerfectOCInfo();
                case CHISEL_CHANNEL -> appendChiselChannelInfo();
            }
        }
    }

    @Override
    public TSTMultiblockTooltipBuilder addMachineType(String machine) {
        flushSeparator();
        super.addMachineType(machine);
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder addInfo(String info) {
        flushSeparator();
        super.addInfo(info);
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder addInfoAll(String... infoStrings) {
        if (infoStrings.length != 0) flushSeparator();
        super.addInfoAll(infoStrings);
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder addMarkdown(ResourceLocation loc) {
        flushSeparator();
        super.addMarkdown(loc);
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder addMarkdown(ResourceLocation loc, Map<String, Object> vars) {
        flushSeparator();
        super.addMarkdown(loc, vars);
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder addDeprecatedLine(String info) {
        flushSeparator();
        super.addDeprecatedLine(info);
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder addStructureDeprecatedLine() {
        super.addStructureDeprecatedLine();
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder addPollutionAmount(int pollution) {
        if (pollution != 0) flushSeparator();
        super.addPollutionAmount(pollution);
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder addStaticParallelInfo(Integer parallels) {
        flushSeparator();
        super.addStaticParallelInfo(parallels);
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder addDynamicParallelInfo(Integer parallels, TooltipTier tier) {
        flushSeparator();
        super.addDynamicParallelInfo(parallels, tier);
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder addVoltageParallelInfo(int parallels) {
        super.addVoltageParallelInfo(parallels);
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder addDynamicMultiplicativeParallelInfo(Integer factor, TooltipTier tier) {
        flushSeparator();
        super.addDynamicMultiplicativeParallelInfo(factor, tier);
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder addStaticSpeedInfo(float speed) {
        flushSeparator();
        super.addStaticSpeedInfo(speed);
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder addDynamicSpeedBonusInfo(float speed, TooltipTier tier) {
        flushSeparator();
        super.addDynamicSpeedBonusInfo(speed, tier);
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder addDynamicSpeedInfo(float speed, TooltipTier tier) {
        flushSeparator();
        super.addDynamicSpeedInfo(speed, tier);
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder addStaticEuEffInfo(float euEff) {
        flushSeparator();
        super.addStaticEuEffInfo(euEff);
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder addDynamicEuEffInfo(float euEff, TooltipTier tier) {
        flushSeparator();
        super.addDynamicEuEffInfo(euEff, tier);
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder addBulkMachineInfo(int parallels, float speed, float euEff) {
        super.addBulkMachineInfo(parallels, speed, euEff);
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder addStaticSteamEffInfo(float steamEff) {
        flushSeparator();
        super.addStaticSteamEffInfo(steamEff);
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder addSteamBulkMachineInfo(int parallels, float speed, float steamEff) {
        super.addSteamBulkMachineInfo(parallels, speed, steamEff);
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder addSupportMultiAmp() {
        flushSeparator();
        super.addSupportMultiAmp();
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder addSupportLaser() {
        flushSeparator();
        super.addSupportLaser();
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder addSupportAny() {
        flushSeparator();
        super.addSupportAny();
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder addGlassEnergyLimitInfo() {
        flushSeparator();
        super.addGlassEnergyLimitInfo();
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder addNoTierSkips() {
        flushSeparator();
        super.addNoTierSkips();
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder addMaxTierSkips(int skips) {
        flushSeparator();
        super.addMaxTierSkips(skips);
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder addUnlimitedTierSkips() {
        flushSeparator();
        super.addUnlimitedTierSkips();
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder addTierNote(String info) {
        super.addTierNote(info);
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder addEnergyHatchGlassTier() {
        super.addEnergyHatchGlassTier();
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder addMinGlassForLaser(int t) {
        super.addMinGlassForLaser(t);
        return this;
    }

    @Override
    public TSTMultiblockTooltipBuilder beginStructureBlock(int width, int height, int length, boolean hollow) {
        super.beginStructureBlock(width, height, length, hollow);
        return this;
    }

    /**
     * Returns width, height and length for a shape arranged as {@code [height][length][width]}, before
     * {@code StructureUtility.transpose}. Spaces, including outer padding, count towards the dimensions.
     */
    public static int[] getStructureDimensions(String[][] shape) {
        Objects.requireNonNull(shape, "shape");
        int width = 0;
        int rows = 0;
        for (String[] layer : shape) {
            Objects.requireNonNull(layer, "shape layer");
            rows = Math.max(rows, layer.length);
            for (String row : layer) {
                width = Math.max(
                    width,
                    Objects.requireNonNull(row, "shape row")
                        .length());
            }
        }
        if (shape.length == 0 || rows == 0 || width == 0) {
            throw new IllegalArgumentException("Structure shape must have positive width, height and length");
        }
        return new int[] { width, shape.length, rows };
    }

    /**
     * Begins a non-hollow structure tooltip. Lists the complete dimensions of up to five alternative shapes
     * in their input order, separated by commas, with one shared axis label.
     * Pass shapes before {@code StructureUtility.transpose}, not separate pieces of one structure.
     */
    public TSTMultiblockTooltipBuilder beginStructureBlock(String[][]... shapes) {
        return beginStructureBlock(false, shapes);
    }

    /**
     * Begins a structure tooltip with an optional hollow tag, using the same shape layout as
     * {@link #getStructureDimensions(String[][])}. Existing numeric GregTech overloads remain available.
     */
    public TSTMultiblockTooltipBuilder beginStructureBlock(boolean hollow, String[][]... shapes) {
        Objects.requireNonNull(shapes, "shapes");
        if (shapes.length == 0 || shapes.length > 5) {
            throw new IllegalArgumentException("Between one and five structure shapes are required");
        }
        if (shapes.length == 1) {
            int[] dimensions = getStructureDimensions(shapes[0]);
            return beginStructureBlock(dimensions[0], dimensions[1], dimensions[2], hollow);
        }
        StringJoiner dimensionGroups = new StringJoiner(EnumChatFormatting.GRAY + ", ");
        for (String[][] shape : shapes) {
            int[] dimensions = getStructureDimensions(shape);
            dimensionGroups.add(
                EnumChatFormatting.GOLD + Integer.toString(dimensions[2])
                    + EnumChatFormatting.GRAY
                    + "x"
                    + EnumChatFormatting.GOLD
                    + dimensions[0]
                    + EnumChatFormatting.GRAY
                    + "x"
                    + EnumChatFormatting.GOLD
                    + dimensions[1]);
        }
        return beginStructureBlockWithDimensions(dimensionGroups.toString(), hollow);
    }

    /**
     * Begins a manually sized structure tooltip. Use LxWxH groups separated by commas, including formulas
     * such as {@code "15x15x(8+4xn)"} for a fixed section plus n repeatable slices.
     */
    public TSTMultiblockTooltipBuilder beginStructureBlock(String dimensions, boolean hollow) {
        Objects.requireNonNull(dimensions, "dimensions");
        if (dimensions.trim()
            .isEmpty() || dimensions.split(",").length > 5) {
            throw new IllegalArgumentException("Between one and five dimension groups are required");
        }
        return beginStructureBlockWithDimensions(
            EnumChatFormatting.GRAY
                + dimensions.replaceAll("([0-9n]+)", EnumChatFormatting.GOLD + "$1" + EnumChatFormatting.GRAY),
            hollow);
    }

    private TSTMultiblockTooltipBuilder beginStructureBlockWithDimensions(String dimensions, boolean hollow) {
        super.addStructureFooter(
            EnumChatFormatting.WHITE + StatCollector.translateToLocal("GT5U.MBTT.Dimensions")
                + ": "
                + dimensions
                + EnumChatFormatting.GRAY
                + " ("
                + EnumChatFormatting.GOLD
                + "L"
                + EnumChatFormatting.GRAY
                + "x"
                + EnumChatFormatting.GOLD
                + "W"
                + EnumChatFormatting.GRAY
                + "x"
                + EnumChatFormatting.GOLD
                + "H"
                + EnumChatFormatting.GRAY
                + ") "
                + (hollow ? EnumChatFormatting.RED + StatCollector.translateToLocal("GT5U.MBTT.Hollow") : ""));
        super.addStructureFooter(
            EnumChatFormatting.WHITE + StatCollector.translateToLocal("GT5U.MBTT.Structure") + ": ");
        return this;
    }

    @Override
    public String[] getStructureInformation() {
        String[] structureInformation = super.getStructureInformation();
        if (structureInformation == null || structureInformation.length == 0) return structureInformation;

        String[] correctedInformation = structureInformation.clone();
        int projectorIndex = correctedInformation.length - 1;
        // Match the complete legacy sentence so unrelated structure lines are never rewritten.
        if (OLD_PROJECTOR_TOOLTIP.equals(correctedInformation[projectorIndex])) {
            correctedInformation[projectorIndex] = StatCollector.translateToLocal("GT5U.MBTT.Structure.Projector");
        }

        int separatorIndex = projectorIndex - 1;
        // Old GT indents the separator as structure text; current GT renders the footer separator at full width.
        if (GTMod.proxy.tooltipFinisherStyle != 0 && separatorIndex >= 0
            && correctedInformation[separatorIndex].startsWith(TAB)) {
            correctedInformation[separatorIndex] = correctedInformation[separatorIndex].substring(TAB.length());
        }
        return correctedInformation;
    }

}
