package com.Nxer.TwistSpaceTechnology.util.text;

import static com.Nxer.TwistSpaceTechnology.util.text.TSTSharedLocalization.Structure.textColon;
import static gregtech.api.interfaces.tileentity.IGregTechDeviceInformation.encode;

import net.minecraft.util.EnumChatFormatting;

import com.Nxer.TwistSpaceTechnology.util.TSTUtils;

/** The build binds each enum constant to its #tr key. Translate only when displaying the message. */
public interface MachineMessage {

    default String key() {
        return GeneratedMachineMessages.key(this);
    }

    default String tr() {
        return TSTUtils.tr(key());
    }

    default String tr(Object... values) {
        return values.length == 0 ? tr() : TSTUtils.tr(key(), values);
    }

    default String waila(String value) {
        return EnumChatFormatting.YELLOW + tr() + textColon + EnumChatFormatting.WHITE + value;
    }

    /** Direct Message.NAME.scan(...) calls generate a localized scanner line from the same label. */
    default String scan(String value) {
        // Chat resets colors between components, so keep the value's color in its own argument.
        return encode(key() + ".scan", EnumChatFormatting.GOLD + value);
    }
}
