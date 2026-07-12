package com.zzhalex233.laserenhanced.mixin.mod.plustic;

import landmaster.plustic.util.ClientUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import slimeknights.tconstruct.library.utils.EntityUtil;

@Mixin(targets = "landmaster.plustic.tools.ToolLaserGun$ProxyClient", remap = false)
public abstract class ToolLaserGunProxyClientMixin {

    @Unique
    private static final Vec3d LASERENHANCED_WORLD_UP = new Vec3d(0.0D, 1.0D, 0.0D);

    @Unique
    private static final double LASERENHANCED_FIRST_PERSON_FORWARD = 0.65D;

    @Unique
    private static final double LASERENHANCED_FIRST_PERSON_SIDE = 0.45D;

    @Unique
    private static final double LASERENHANCED_FIRST_PERSON_DOWN = 0.25D;

    @Unique
    private static final double LASERENHANCED_THIRD_PERSON_FORWARD = 0.55D;

    @Unique
    private static final double LASERENHANCED_THIRD_PERSON_SIDE = 0.32D;

    @Unique
    private static final double LASERENHANCED_THIRD_PERSON_DOWN = 0.35D;

    @Redirect(
            method = "lambda$doRenderBeam$1",
            at = @At(
                    value = "INVOKE",
                    target = "Lslimeknights/tconstruct/library/utils/EntityUtil;raytraceEntityPlayerLook(Lnet/minecraft/entity/player/EntityPlayer;F)Lnet/minecraft/util/math/RayTraceResult;"
            ),
            require = 1,
            remap = false
    )
    private static RayTraceResult laserenhanced$extendBeamOnMiss(EntityPlayer player, float range,
                                                             EntityLivingBase shooter) {
        RayTraceResult hit = EntityUtil.raytraceEntityPlayerLook(player, range);
        if (hit != null) {
            return hit;
        }

        Vec3d endpoint = shooter.getPositionEyes(1.0F).add(shooter.getLook(1.0F).scale(range));
        return new RayTraceResult(RayTraceResult.Type.MISS, endpoint, EnumFacing.UP, new BlockPos(endpoint));
    }

    @Redirect(
            method = "lambda$doRenderBeam$1",
            at = @At(
                    value = "INVOKE",
                    target = "Llandmaster/plustic/util/ClientUtils;drawBeam(Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Vec3d;F)V"
            ),
            require = 1,
            remap = false
    )
    private static void laserenhanced$drawBeamFromMuzzle(Vec3d originalStart, Vec3d endpoint,
                                                     Vec3d cameraPosition, float width,
                                                     EntityLivingBase shooter, ItemStack activeLaserGun) {
        ClientUtils.drawBeam(
                laserenhanced$getMuzzlePosition(shooter, activeLaserGun),
                endpoint,
                cameraPosition,
                width
        );
    }

    @Unique
    private static Vec3d laserenhanced$getMuzzlePosition(EntityLivingBase shooter, ItemStack activeLaserGun) {
        Minecraft minecraft = Minecraft.getMinecraft();
        float partialTicks = minecraft.getRenderPartialTicks();
        Vec3d eyePosition = laserenhanced$getInterpolatedEyePosition(shooter, partialTicks);
        double handSign = laserenhanced$getPhysicalHand(shooter, activeLaserGun) == EnumHandSide.RIGHT
                ? 1.0D
                : -1.0D;

        if (shooter == minecraft.player && minecraft.gameSettings.thirdPersonView == 0) {
            Vec3d forward = shooter.getLook(partialTicks).normalize();
            Vec3d right = laserenhanced$getViewRight(shooter, forward, partialTicks);
            Vec3d up = right.crossProduct(forward).normalize();
            return eyePosition
                    .add(forward.scale(LASERENHANCED_FIRST_PERSON_FORWARD))
                    .add(right.scale(handSign * LASERENHANCED_FIRST_PERSON_SIDE))
                    .add(up.scale(-LASERENHANCED_FIRST_PERSON_DOWN));
        }

        float bodyYaw = shooter.prevRenderYawOffset
                + MathHelper.wrapDegrees(shooter.renderYawOffset - shooter.prevRenderYawOffset) * partialTicks;
        double yawRadians = Math.toRadians(bodyYaw);
        Vec3d bodyForward = new Vec3d(-Math.sin(yawRadians), 0.0D, Math.cos(yawRadians));
        Vec3d bodyRight = new Vec3d(-Math.cos(yawRadians), 0.0D, -Math.sin(yawRadians));
        return eyePosition
                .add(bodyForward.scale(LASERENHANCED_THIRD_PERSON_FORWARD))
                .add(bodyRight.scale(handSign * LASERENHANCED_THIRD_PERSON_SIDE))
                .add(0.0D, -LASERENHANCED_THIRD_PERSON_DOWN, 0.0D);
    }

    @Unique
    private static Vec3d laserenhanced$getInterpolatedEyePosition(EntityLivingBase shooter, float partialTicks) {
        double x = shooter.lastTickPosX + (shooter.posX - shooter.lastTickPosX) * partialTicks;
        double y = shooter.lastTickPosY + (shooter.posY - shooter.lastTickPosY) * partialTicks;
        double z = shooter.lastTickPosZ + (shooter.posZ - shooter.lastTickPosZ) * partialTicks;
        return new Vec3d(x, y + shooter.getEyeHeight(), z);
    }

    @Unique
    private static EnumHandSide laserenhanced$getPhysicalHand(EntityLivingBase shooter, ItemStack activeLaserGun) {
        EnumHand hand = shooter.getHeldItem(EnumHand.OFF_HAND) == activeLaserGun
                ? EnumHand.OFF_HAND
                : EnumHand.MAIN_HAND;
        return hand == EnumHand.MAIN_HAND
                ? shooter.getPrimaryHand()
                : shooter.getPrimaryHand().opposite();
    }

    @Unique
    private static Vec3d laserenhanced$getViewRight(EntityLivingBase shooter, Vec3d forward,
                                                float partialTicks) {
        Vec3d right = forward.crossProduct(LASERENHANCED_WORLD_UP);
        if (right.lengthSquared() > 1.0E-6D) {
            return right.normalize();
        }

        float yaw = shooter.prevRotationYaw
                + MathHelper.wrapDegrees(shooter.rotationYaw - shooter.prevRotationYaw) * partialTicks;
        double yawRadians = Math.toRadians(yaw);
        return new Vec3d(-Math.cos(yawRadians), 0.0D, -Math.sin(yawRadians));
    }
}
