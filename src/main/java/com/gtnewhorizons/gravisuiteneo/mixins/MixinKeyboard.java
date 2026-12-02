package com.gtnewhorizons.gravisuiteneo.mixins;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.lib.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.gtnewhorizons.gravisuiteneo.util.GraviChestSyncHelper;
import com.gtnewhorizons.gravisuiteneo.util.QuantumShieldHelper;

import gravisuite.GraviSuite;
import gravisuite.ItemGraviChestPlate;
import gravisuite.keyboard.Keyboard;

@Mixin(Keyboard.class)
public class MixinKeyboard {

    @Shadow(remap = false)
    private static Map<EntityPlayer, Boolean> boostKeyState;
    @Shadow(remap = false)
    private static Map<EntityPlayer, Boolean> jumpKeyState;
    @Shadow(remap = false)
    private static Map<EntityPlayer, Boolean> sneakKeyState;
    @Shadow(remap = false)
    private static Map<EntityPlayer, Boolean> forwardKeyState;
    @Shadow(remap = false)
    private static Map<EntityPlayer, Boolean> altKeyState;
    @Shadow(remap = false)
    private static Map<EntityPlayer, Boolean> modeKeyState;

    /**
     * Replace HashMap with WeakHashMap to prevent leaking EntityPlayer (and contained World) Objects.
     */
    @Inject(method = "<clinit>", at = @At("TAIL"), remap = false)
    private static void gravisuiteneo$clinit(CallbackInfo ci) {
        boostKeyState = new WeakHashMap<>();
        jumpKeyState = new WeakHashMap<>();
        sneakKeyState = new WeakHashMap<>();
        forwardKeyState = new WeakHashMap<>();
        altKeyState = new WeakHashMap<>();
        modeKeyState = new WeakHashMap<>();
    }

    @Inject(
            at = @At(
                    opcode = Opcodes.GETFIELD,
                    ordinal = 1,
                    remap = true,
                    target = "Lnet/minecraft/entity/player/EntityPlayer;inventory:Lnet/minecraft/entity/player/InventoryPlayer;",
                    value = "FIELD"),
            method = "processKeyPressed",
            remap = false)
    private void gravisuiteneo$switchGraviChestShieldMode(EntityPlayer player, int keyPressed, CallbackInfo ci) {
        ItemStack itemstack = player.inventory.armorInventory[2];
        if (itemstack != null && itemstack.getItem() == GraviSuite.graviChestPlate && Keyboard.isSneakKeyDown(player)) {
            QuantumShieldHelper.switchShieldMode(player, itemstack);
        }
    }

    @Inject(at = @At("HEAD"), cancellable = true, method = "processKeyPressed", remap = false)
    private void gravisuiteneo$validateUndressPacket(EntityPlayer player, int keyPressed, CallbackInfo ci) {
        if (keyPressed != 3 || player == null || player.worldObj == null || player.worldObj.isRemote) {
            return;
        }
        ItemStack chest = player.inventory.armorInventory[2];
        if (chest != null && chest.getItem() == GraviSuite.graviChestPlate
                && ItemGraviChestPlate.readFlyStatus(chest)) {
            // Stale client undress packet (e.g. during dimension change or inventory reload) while an active
            // GraviChestPlate is still equipped on the server: resync state instead of stripping flight.
            if (player instanceof EntityPlayerMP) {
                EntityPlayerMP mp = (EntityPlayerMP) player;
                if (!mp.capabilities.allowFlying) {
                    mp.capabilities.allowFlying = true;
                }
                mp.sendPlayerAbilities();
                GraviChestSyncHelper.syncChestplateSlot(mp, chest);
            }
            ci.cancel();
            return;
        }
        if (!player.capabilities.isCreativeMode) {
            player.capabilities.allowFlying = false;
            player.capabilities.isFlying = false;
            if (player instanceof EntityPlayerMP) {
                ((EntityPlayerMP) player).sendPlayerAbilities();
            }
        }
        GraviSuite.proxy.SetFlyActiveByMod(player, false);
        GraviSuite.proxy.SetLastUndressed(player, true);
        ci.cancel();
    }

    @Inject(at = @At("TAIL"), method = "processKeyPressed", remap = false)
    private void gravisuiteneo$performGraviChestMedkitAction(EntityPlayer player, int keyPressed, CallbackInfo ci) {
        if (keyPressed == 4) {
            ItemStack itemstack = player.inventory.armorInventory[2];
            if (itemstack != null && itemstack.getItem() == GraviSuite.graviChestPlate) {
                QuantumShieldHelper.performMedkitAction(player, itemstack);
            }
        }
    }
}
