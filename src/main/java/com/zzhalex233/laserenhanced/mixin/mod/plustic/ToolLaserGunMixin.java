package com.zzhalex233.laserenhanced.mixin.mod.plustic;

import landmaster.plustic.api.Sounds;
import landmaster.plustic.api.event.PTEnergyDrain;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.utils.TagUtil;

import java.util.Optional;

@Mixin(targets = "landmaster.plustic.tools.ToolLaserGun", remap = false)
public abstract class ToolLaserGunMixin {

    private static final String ATTACK_DURATION_TAG = "AttackDuration";
    private static final String MODE_TAG = "Mode";

    @Shadow(remap = false)
    private int energyPerAttack(ItemStack stack) {
        throw new AssertionError();
    }

    @Shadow(remap = false)
    private int maxAttackDuration(ItemStack stack) {
        throw new AssertionError();
    }

    @Shadow(remap = false)
    public abstract int extractEnergy(ItemStack stack, int maxExtract, boolean simulate);

    @Inject(method = "_rightClick", at = @At("HEAD"), cancellable = true, require = 1, remap = false)
    private void laserenhanced$claimAttackClickOnClient(ItemStack stack, World world, EntityPlayer player,
                                                    EnumHand hand,
                                                    CallbackInfoReturnable<ActionResult<ItemStack>> cir) {
        if (world.isRemote && TagUtil.getTagSafe(stack).getInteger(MODE_TAG) == 0) {
            cir.setReturnValue(new ActionResult<>(EnumActionResult.SUCCESS, stack));
        }
    }

    @Redirect(
            method = "_rightClick",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Optional;orElse(Ljava/lang/Object;)Ljava/lang/Object;"
            ),
            require = 1,
            remap = false
    )
    private Object laserenhanced$fireWithoutTarget(Optional<?> shotResult, Object fallback, ItemStack stack,
                                               World world, EntityPlayer player, EnumHand hand) {
        if (shotResult.isPresent()) {
            return shotResult.get();
        }

        NBTTagCompound tag = TagUtil.getTagSafe(stack);
        PTEnergyDrain energyEvent = new PTEnergyDrain(stack, player, this.energyPerAttack(stack));
        MinecraftForge.EVENT_BUS.post(energyEvent);

        int energy = energyEvent.energyDrained;
        if (this.extractEnergy(stack, energy, true) < energy
                || tag.getInteger(ATTACK_DURATION_TAG) > 0) {
            return fallback;
        }

        this.extractEnergy(stack, energy, false);
        tag.setInteger(ATTACK_DURATION_TAG, this.maxAttackDuration(stack));
        stack.setTagCompound(tag);
        Sounds.playSoundToAll(player, Sounds.LASER_BEAM, 1.0F, 1.0F);
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }
}
