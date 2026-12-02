package com.gtnewhorizons.gravisuiteneo.mixins;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;

import org.spongepowered.asm.lib.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import gravisuite.ServerTickHandler;

@Mixin(ServerTickHandler.class)
public class MixinServerTickHandler {

    @Inject(
            at = @At(
                    opcode = Opcodes.PUTFIELD,
                    remap = true,
                    shift = At.Shift.AFTER,
                    target = "Lnet/minecraft/entity/player/PlayerCapabilities;isFlying:Z",
                    value = "FIELD"),
            method = "ontickPlayer",
            remap = false)
    private static void gravisuiteneo$syncAbilitiesOnUndress(EntityPlayer player, CallbackInfo ci) {
        if (player instanceof EntityPlayerMP) {
            ((EntityPlayerMP) player).sendPlayerAbilities();
        }
    }
}
