package com.Nxer.TwistSpaceTechnology.event;

import com.Nxer.TwistSpaceTechnology.common.structure.animation.StructureRecoveryData;
import com.Nxer.TwistSpaceTechnology.system.DysonSphereProgram.logic.DSP_Event;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

public class TickingEvent {

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase == TickEvent.Phase.END) StructureRecoveryData.tick(event.world);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ServerTickEvent event) {
        DSP_Event.onTick();
    }
}
