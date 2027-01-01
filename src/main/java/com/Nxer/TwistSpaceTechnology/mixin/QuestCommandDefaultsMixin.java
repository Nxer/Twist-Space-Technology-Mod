package com.Nxer.TwistSpaceTechnology.mixin;

import net.minecraft.command.ICommandSender;
import net.minecraft.nbt.NBTTagCompound;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.Nxer.TwistSpaceTechnology.config.Config;
import com.Nxer.TwistSpaceTechnology.loader.TwistQuestbook;

import betterquesting.storage.DefaultQuestArchive;

@Pseudo
@Mixin(targets = "betterquesting.commands.admin.QuestCommandDefaults", remap = false)
public abstract class QuestCommandDefaultsMixin {

    // GTNH 2.9.3 loads world and default definitions here before restoring progress and syncing players.
    @Inject(
        method = "applyDatabase(Lnet/minecraft/command/ICommandSender;Ljava/lang/String;Lnet/minecraft/nbt/NBTTagCompound;Z)Z",
        at = @At("HEAD"),
        require = 0)
    private static void tst$loadQuestbook(ICommandSender sender, String databaseName, NBTTagCompound database,
        boolean loadWorldSettings, CallbackInfoReturnable<Boolean> cir) {
        // The default archive can also be loaded by name. Leave other named backups alone.
        if (databaseName == null || DefaultQuestArchive.FILE_NAME.equals(databaseName)) {
            TwistQuestbook.apply(database, Config.EnableBuiltInQuestbook);
        }
    }
}
