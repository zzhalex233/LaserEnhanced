package com.zzhalex233.laserenhanced.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(Minecraft.class)
public abstract class MinecraftClientMixin {

    private static final ResourceLocation LASER_GUN_ID = new ResourceLocation("plustic", "laser_gun");
    private static final String MODE_TAG = "Mode";

    @Redirect(
            method = "rightClickMouse",
            slice = @Slice(
                    from = @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/client/multiplayer/PlayerControllerMP;processRightClick(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/world/World;Lnet/minecraft/util/EnumHand;)Lnet/minecraft/util/EnumActionResult;"
                    )
            ),
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/ItemRenderer;resetEquippedProgress(Lnet/minecraft/util/EnumHand;)V"
            ),
            require = 1
    )
    private void laserfree$keepLaserGunEquipped(ItemRenderer itemRenderer, EnumHand hand) {
        EntityPlayerSP player = Minecraft.getMinecraft().player;
        if (player != null) {
            ItemStack stack = player.getHeldItem(hand);
            NBTTagCompound tag = stack.getTagCompound();
            if (!stack.isEmpty()
                    && LASER_GUN_ID.equals(stack.getItem().getRegistryName())
                    && (tag == null || tag.getInteger(MODE_TAG) == 0)) {
                return;
            }
        }

        itemRenderer.resetEquippedProgress(hand);
    }
}
