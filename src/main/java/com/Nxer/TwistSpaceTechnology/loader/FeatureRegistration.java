package com.Nxer.TwistSpaceTechnology.loader;

import net.minecraftforge.common.MinecraftForge;

import com.Nxer.TwistSpaceTechnology.combat.DamageEventHandler;
import com.Nxer.TwistSpaceTechnology.combat.PlayerEventHandler;
import com.Nxer.TwistSpaceTechnology.combat.items.ItemRegister;
import com.Nxer.TwistSpaceTechnology.command.CombatRework_Command;
import com.Nxer.TwistSpaceTechnology.common.item.ItemYamato;
import com.Nxer.TwistSpaceTechnology.config.TstConfig;
import com.Nxer.TwistSpaceTechnology.config.system.SystemConfig;
import com.Nxer.TwistSpaceTechnology.loader.RegistrationPlan.Phase;

public final class FeatureRegistration {

    public static final RegistrationPlan PLAN = new RegistrationPlan();

    public static void configure() {
        if (SystemConfig.COMBAT_STATS) {
            PLAN.on(Phase.PRE_MATERIALS, () -> MinecraftForge.EVENT_BUS.register(new PlayerEventHandler()));
            PLAN.on(Phase.ITEMS, ItemRegister::registry);
            PLAN.on(Phase.EVENTS, () -> MinecraftForge.EVENT_BUS.register(DamageEventHandler.instance));
            PLAN.commands(event -> event.registerServerCommand(new CombatRework_Command()));
        }

        if (TstConfig.compatibility().rewriteTravelStaff) {
            PLAN.on(Phase.POST_INIT, ItemYamato::rewriteEIOTravelStaffConfig);
        }
    }
}
