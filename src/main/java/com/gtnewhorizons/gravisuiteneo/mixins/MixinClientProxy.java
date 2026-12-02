package com.gtnewhorizons.gravisuiteneo.mixins;

import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.gtnewhorizons.gravisuiteneo.common.EntityPlasmaBallMKII;

import gravisuite.EntityPlasmaBall;
import gravisuite.ServerProxy;
import gravisuite.client.ClientProxy;

@Mixin(ClientProxy.class)
public class MixinClientProxy extends ServerProxy {

    @ModifyConstant(
            constant = @Constant(classValue = EntityPlasmaBall.class),
            method = "registerRenderers",
            remap = false)
    private Class<?> gravisuiteneo$getEntityPlasmaBallClass(Class<?> original) {
        return EntityPlasmaBallMKII.class;
    }

    // In singleplayer/LAN, GraviSuite.proxy is a ClientProxy instance shared by both logical sides.
    // ClientProxy overrides ServerProxy's per-player maps with single client booleans and drops server-side
    // writes behind !isSimulating(), causing the integrated server to read stale client state.
    // Delegate logical-server calls to ServerProxy's per-player maps so client and server state stay isolated.
    @Inject(method = "SetLastUndressed", at = @At("HEAD"), cancellable = true, remap = false)
    private void gravisuiteneo$serverSetLastUndressed(EntityPlayer player, Boolean value, CallbackInfo ci) {
        if (player != null && player.worldObj != null && !player.worldObj.isRemote) {
            super.SetLastUndressed(player, value);
            ci.cancel();
        }
    }

    @Inject(method = "SetFlyActiveByMod", at = @At("HEAD"), cancellable = true, remap = false)
    private void gravisuiteneo$serverSetFlyActiveByMod(EntityPlayer player, Boolean value, CallbackInfo ci) {
        if (player != null && player.worldObj != null && !player.worldObj.isRemote) {
            super.SetFlyActiveByMod(player, value);
            ci.cancel();
        }
    }

    @Inject(method = "SetLastCreativeState", at = @At("HEAD"), cancellable = true, remap = false)
    private void gravisuiteneo$serverSetLastCreativeState(EntityPlayer player, Boolean value, CallbackInfo ci) {
        if (player != null && player.worldObj != null && !player.worldObj.isRemote) {
            super.SetLastCreativeState(player, value);
            ci.cancel();
        }
    }

    @Inject(method = "checkLastUndressed", at = @At("HEAD"), cancellable = true, remap = false)
    private void gravisuiteneo$serverCheckLastUndressed(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
        if (player != null && player.worldObj != null && !player.worldObj.isRemote) {
            cir.setReturnValue(super.checkLastUndressed(player));
        }
    }

    @Inject(method = "checkFlyActiveByMod", at = @At("HEAD"), cancellable = true, remap = false)
    private void gravisuiteneo$serverCheckFlyActiveByMod(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
        if (player != null && player.worldObj != null && !player.worldObj.isRemote) {
            cir.setReturnValue(super.checkFlyActiveByMod(player));
        }
    }

    @Inject(method = "checkLastCreativeState", at = @At("HEAD"), cancellable = true, remap = false)
    private void gravisuiteneo$serverCheckLastCreativeState(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
        if (player != null && player.worldObj != null && !player.worldObj.isRemote) {
            cir.setReturnValue(super.checkLastCreativeState(player));
        }
    }
}
