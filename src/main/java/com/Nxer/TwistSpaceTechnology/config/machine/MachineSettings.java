package com.Nxer.TwistSpaceTechnology.config.machine;

import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.ConfigText;
import com.Nxer.TwistSpaceTechnology.util.text.MachineText;
import com.Nxer.TwistSpaceTechnology.util.text.TSTMultiblockTooltipBuilder;

/** The build registers each controller's static Settings class before GT creates controllers. */
public abstract class MachineSettings extends MachineDefaults {

    protected enum Crafting {
        ENABLED,
        DISABLED,
        ALWAYS
    }

    public final MachineText text;
    public final String nameKey;
    public final boolean enabled;

    protected MachineSettings(ConfigReader reader, String id) {
        this(reader, id, Crafting.ENABLED);
    }

    protected MachineSettings(ConfigReader reader, String id, Crafting crafting) {
        super(reader, id, "");
        text = new MachineText(id);
        nameKey = text.key("name");
        title(MachineConfig.MachineNames.name(nameKey));
        enabled = crafting == Crafting.ALWAYS || bool("enabled", crafting == Crafting.ENABLED, ConfigText.ENABLE.text);
    }

    public TSTMultiblockTooltipBuilder tooltip() {
        return new TSTMultiblockTooltipBuilder(text, processing);
    }

    /** Apply dependencies without overwriting the player's own switch. */
    protected boolean isCraftingEnabled(MachineConfig machines) {
        return enabled;
    }

    protected final void sharedWith(String otherId) {
        title(
            MachineConfig.MachineNames.name(nameKey) + " / "
                + MachineConfig.MachineNames.name(MachineText.key(otherId, "name")));
    }

    protected final String tierSection(int number) {
        String key = text.key("tier." + number + ".name");
        section(MachineConfig.MachineNames.name(key));
        return key;
    }
}
