package com.zzhalex233.laserenhanced.mixin;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.FMLClientHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(Minecraft.class)
public abstract class MinecraftClientMixin {

    private static final ResourceLocation LASER_GUN_ID = new ResourceLocation("plustic", "laser_gun");
    private static final String MODE_TAG = "Mode";

    @ModifyArg(
            method = "refreshResources()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/resources/IReloadableResourceManager;reloadResources(Ljava/util/List;)V"
            ),
            index = 0,
            require = 2,
            allow = 2
    )
    private List<IResourcePack> laserenhanced$placeResourcesAfterPlusTiC(List<IResourcePack> resourcePacks) {
        FMLClientHandler clientHandler = FMLClientHandler.instance();
        IResourcePack plusTiCPack = clientHandler.getResourcePackFor("plustic");
        IResourcePack laserEnhancedPack = clientHandler.getResourcePackFor("laserenhanced");
        if (plusTiCPack == null || laserEnhancedPack == null) {
            return resourcePacks;
        }

        int plusTiCIndex = resourcePacks.indexOf(plusTiCPack);
        int laserEnhancedIndex = resourcePacks.indexOf(laserEnhancedPack);
        if (plusTiCIndex < 0 || laserEnhancedIndex < 0 || laserEnhancedIndex == plusTiCIndex + 1) {
            return resourcePacks;
        }

        resourcePacks.remove(laserEnhancedIndex);
        plusTiCIndex = resourcePacks.indexOf(plusTiCPack);
        resourcePacks.add(plusTiCIndex + 1, laserEnhancedPack);
        return resourcePacks;
    }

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
    private void laserenhanced$keepLaserGunEquipped(ItemRenderer itemRenderer, EnumHand hand) {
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
