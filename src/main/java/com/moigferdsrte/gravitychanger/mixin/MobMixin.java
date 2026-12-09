package com.moigferdsrte.gravitychanger.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moigferdsrte.gravitychanger.entity.ai.DirectionalGroundPathNavigation;
import com.moigferdsrte.gravitychanger.entity.ai.DirectionalMobAiUtil;
import com.moigferdsrte.gravitychanger.util.GravityDirectionUtil;
import com.moigferdsrte.gravitychanger.util.RotationUtil;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.StandardLookControl;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class MobMixin {
    @Shadow
    protected PathNavigation navigation;

    @Unique
    private boolean gravitychanger$usesVanillaGroundNavigation;

    @WrapOperation(
        method = "getAttackBoundingBox",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/phys/AABB;inflate(DDD)Lnet/minecraft/world/phys/AABB;"
        )
    )
    private AABB gravitychanger$expandAttackBoxInMovementPlane(
        final AABB box,
        final double x,
        final double y,
        final double z,
        final Operation<AABB> operation
    ) {
        Mob mob = (Mob)(Object)this;
        Direction gravityDirection = GravityDirectionUtil.getGravityDirection(mob);
        if (gravityDirection == Direction.DOWN) {
            return operation.call(box, x, y, z);
        }

        Vec3 inflation = DirectionalMobAiUtil.getAttackBoxInflation(x, gravityDirection);
        return operation.call(box, inflation.x, inflation.y, inflation.z);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void gravitychanger$updateDirectionalNavigation(final CallbackInfo ci) {
        Mob mob = (Mob)(Object)this;
        Direction gravityDirection = GravityDirectionUtil.getGravityDirection(mob);

        if (this.navigation.getClass() == GroundPathNavigation.class) {
            this.gravitychanger$usesVanillaGroundNavigation = true;
        } else if (!(this.navigation instanceof DirectionalGroundPathNavigation)) {
            this.gravitychanger$usesVanillaGroundNavigation = false;
        }

        if (gravityDirection == Direction.DOWN) {
            if (this.navigation instanceof DirectionalGroundPathNavigation) {
                this.navigation = this.gravitychanger$newGroundNavigation(mob);
            }
            return;
        }

        if (this.gravitychanger$usesVanillaGroundNavigation
            && (!(this.navigation instanceof DirectionalGroundPathNavigation directional)
                || directional.gravityDirection() != gravityDirection)) {
            this.navigation = this.gravitychanger$newDirectionalNavigation(mob, gravityDirection);
        }
    }

    @Inject(
        method = "serverAiStep",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/ai/control/LookControl;tick()V",
            shift = At.Shift.AFTER
        )
    )
    private void gravitychanger$updateNonStandardLookControl(final CallbackInfo ci) {
        Mob mob = (Mob)(Object)this;
        Direction gravityDirection = GravityDirectionUtil.getGravityDirection(mob);
        LookControl lookControl = mob.getLookControl();
        if (gravityDirection == Direction.DOWN
            || lookControl instanceof StandardLookControl
            || !lookControl.isLookingAtTarget()) {
            return;
        }

        Vec3 localDelta = RotationUtil.vecWorldToPlayer(
            lookControl.getWantedPosition().subtract(mob.getEyePosition()),
            gravityDirection
        );
        double horizontalDistance = Math.sqrt(localDelta.x * localDelta.x + localDelta.z * localDelta.z);
        if (Math.abs(localDelta.x) > 1.0E-5F || Math.abs(localDelta.z) > 1.0E-5F) {
            float targetYaw = (float)(Mth.atan2(localDelta.z, localDelta.x) * 180.0F / Math.PI) - 90.0F;
            mob.setYHeadRot(lookControl.rotateTowards(mob.getYHeadRot(), targetYaw, mob.getHeadRotSpeed()));
        }

        if (Math.abs(localDelta.y) > 1.0E-5F || Math.abs(horizontalDistance) > 1.0E-5F) {
            float targetPitch = (float)(-(Mth.atan2(localDelta.y, horizontalDistance) * 180.0F / Math.PI));
            mob.setXRot(lookControl.rotateTowards(mob.getXRot(), targetPitch, mob.getMaxHeadXRot()));
        }
    }

    @Unique
    private GroundPathNavigation gravitychanger$newGroundNavigation(final Mob mob) {
        GroundPathNavigation replacement = new GroundPathNavigation(mob, mob.level());
        this.gravitychanger$copyNavigationCapabilities(replacement);
        return replacement;
    }

    @Unique
    private DirectionalGroundPathNavigation gravitychanger$newDirectionalNavigation(
        final Mob mob,
        final Direction gravityDirection
    ) {
        DirectionalGroundPathNavigation replacement = new DirectionalGroundPathNavigation(mob, mob.level(), gravityDirection);
        this.gravitychanger$copyNavigationCapabilities(replacement);
        return replacement;
    }

    @Unique
    private void gravitychanger$copyNavigationCapabilities(final GroundPathNavigation replacement) {
        NodeEvaluator source = this.navigation.getNodeEvaluator();
        replacement.setCanFloat(source.canFloat());
        replacement.setCanOpenDoors(source.canOpenDoors());
        replacement.getNodeEvaluator().setCanPassDoors(source.canPassDoors());
        replacement.setCanWalkOverFences(source.canWalkOverFences());
    }
}
