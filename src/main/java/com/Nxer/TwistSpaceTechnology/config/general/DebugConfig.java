package com.Nxer.TwistSpaceTechnology.config.general;

import com.Nxer.TwistSpaceTechnology.config.ConfigReader;
import com.Nxer.TwistSpaceTechnology.config.ConfigSection;

public final class DebugConfig extends ConfigSection {

    public final boolean showAdvCircuitAssemblyLineRecipes = bool(
        "showAdvCircuitAssemblyLineRecipes",
        false,
        "Show the Advanced Circuit Assembly Line's internal recipes in NEI (must match on client and server)"
            + " | 在 NEI 显示进阶电路装配线的实际配方（客户端与服务端须一致）");
    public final boolean logExtremeCraftingRecipes = bool(
        "logExtremeCraftingRecipes",
        false,
        "Log each extreme crafting recipe during loading | 加载时记录每条极限合成配方的明细");

    public DebugConfig(ConfigReader reader) {
        super(reader, "debug", "Diagnostics | 调试");
    }
}
