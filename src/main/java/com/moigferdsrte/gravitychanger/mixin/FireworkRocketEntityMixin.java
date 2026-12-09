package com.moigferdsrte.gravitychanger.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moigferdsrte.gravitychanger.util.ElytraFlightUtil;
import com.moigferdsrte.gravitychanger.util.GravityDirectionUtil;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FireworkRocketEntity.class)
public abstract class FireworkRocketEntityMixin {
    @WrapOperation(
        method = "tick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;addDeltaMovement(DDD)V"
        )
    )
    private void gravitychanger$applyDirectionalElytraBoost(
        final LivingEntity entity,
        final double xd,
        final double yd,
        final double zd,
        final Operation<Void> operation
    ) {
        Direction gravityDirection = GravityDirectionUtil.getGravityDirection(entity);
        if (gravityDirection == Direction.DOWN) {
            operation.call(entity, xd, yd, zd);
            return;
        }

        Vec3 movement = ElytraFlightUtil.applyFireworkBoost(
            entity.getDeltaMovement(),
            entity.getLookAngle(),
            gravityDirection
        );
        Vec3 boost = movement.subtract(entity.getDeltaMovement());
        operation.call(entity, boost.x, boost.y, boost.z);
    }
}
