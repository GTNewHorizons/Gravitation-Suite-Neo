package com.gtnewhorizons.gravisuiteneo.mixins;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import gravisuite.ServerProxy;

@Mixin(ServerProxy.class)
public class MixinServerProxy {

    @Shadow(remap = false)
    private Map<EntityPlayer, Boolean> isFlyActiveByMod;

    @Shadow(remap = false)
    private Map<EntityPlayer, Boolean> lastUndressed;

    @Shadow(remap = false)
    private Map<EntityPlayer, Boolean> isLastCreativeState;

    /**
     * Replace unsynchronized HashMaps with synchronized WeakHashMaps to avoid leaking EntityPlayer (and World)
     * instances and prevent concurrent access issues in singleplayer/LAN.
     */
    @Inject(method = "<init>", at = @At("TAIL"), remap = false)
    private void gravisuiteneo$useSynchronizedWeakMaps(CallbackInfo ci) {
        this.isFlyActiveByMod = Collections.synchronizedMap(new WeakHashMap<>());
        this.lastUndressed = Collections.synchronizedMap(new WeakHashMap<>());
        this.isLastCreativeState = Collections.synchronizedMap(new WeakHashMap<>());
    }
}
