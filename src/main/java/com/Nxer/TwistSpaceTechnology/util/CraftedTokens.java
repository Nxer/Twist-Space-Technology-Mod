package com.Nxer.TwistSpaceTechnology.util;

import java.util.ArrayList;

import net.minecraft.util.EnumChatFormatting;

public enum CraftedTokens {

    Aditya("Aditya & Hive Run", EnumChatFormatting.LIGHT_PURPLE),
    Horoboros_Koneko("Horoboros & Koneko", EnumChatFormatting.RED),
    Monroth_HyperCreep("Monroth & HyperCreep", EnumChatFormatting.AQUA),
    Tuna("Tuna", EnumChatFormatting.AQUA),
    AdmiralGUMI_MAIM0_LKOperan("Admiral_GUMI & MAIM0 & LK_Operan", EnumChatFormatting.GREEN),
    RandomPotato10_Nebniloc_Ablazing("RandomPotato10 & Nebniloc & Ablazing", EnumChatFormatting.YELLOW),
    Komart("Komart", EnumChatFormatting.RED),
    OrangeCreamsicle_ValueTown("Orange Creamsicle & ValueTown", EnumChatFormatting.GOLD),
    DuneRun("Hollow Wings & Annie Pendragon & Darth", EnumChatFormatting.AQUA),
    Huhmps_Josh012("Huhmps & Josh_012", EnumChatFormatting.AQUA),
    CRIMSTAL_PIGEO("CRIMSTAL & PIGEO", EnumChatFormatting.DARK_PURPLE),
    MRSIB("MrSiB", EnumChatFormatting.WHITE),
    Thenextelement_Nathngo_Scooobygreenbelt("Thenextelement & Nathngo & Scoobygreenbelt",
        EnumChatFormatting.DARK_PURPLE),
    Maekt("Mae_kt", EnumChatFormatting.GREEN),
    FreekTeam("EvgenWarGold & Crazer & Faotik", EnumChatFormatting.DARK_RED),
    Vindrake_CatsCozyGames("Vindrake & CatsCozyGames", EnumChatFormatting.DARK_PURPLE),
    SoulEater("Soul Eater", EnumChatFormatting.DARK_RED),
    Rubigon("Rubigon", EnumChatFormatting.GREEN),
    Golter_MangusWtf("Golter & MangusWtf", EnumChatFormatting.DARK_PURPLE),
    FJXRichard("FJXRichard", EnumChatFormatting.GOLD),
    misscce_and_yuanhaiwu("misscce & yuanhaiwu", EnumChatFormatting.WHITE);

    private final String name;
    private final EnumChatFormatting color;

    CraftedTokens(String name, EnumChatFormatting color) {
        this.name = name;
        this.color = color;
    }

    public int getId() {
        return this.ordinal() + 1;
    }

    public static ArrayList<String> getAllName() {
        ArrayList<String> list = new ArrayList<>();
        for (CraftedTokens craftedTokens : CraftedTokens.values()) {
            list.add(
                "    " + craftedTokens
                    .getId() + ": " + craftedTokens.color + craftedTokens.name + EnumChatFormatting.RESET);
        }
        return list;
    }
}
