package com.moigferdsrte.gravitychanger.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moigferdsrte.gravitychanger.util.GravityDirectionUtil;
import com.moigferdsrte.gravitychanger.util.RotationUtil;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.rabbit.Rabbit;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({Rabbit.class, Sniffer.class})
public abstract class DirectionalCreatureJumpMixin {
    @WrapOperation(
        method = "jumpFromGround",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/phys/Vec3;horizontalDistanceSqr()D"
        )
    )
    private double gravitychanger$getLocalHorizontalDistanceSqr(
        final Vec3 movement,
        final Operation<Double> operation
    ) {
        Direction gravityDirection = GravityDirectionUtil.getGravityDirection((Entity)(Object)this);
        if (gravityDirection == Direction.DOWN) {
            return operation.call(movement);
        }

        Vec3 localMovement = RotationUtil.vecWorldToPlayer(movement, gravityDirection);
        return localMovement.x * localMovement.x + localMovement.z * localMovement.z;
    }
}
