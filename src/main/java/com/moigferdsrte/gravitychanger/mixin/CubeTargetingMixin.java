package com.moigferdsrte.gravitychanger.mixin;

import com.moigferdsrte.gravitychanger.util.GravityDirectionUtil;
import com.moigferdsrte.gravitychanger.util.RotationUtil;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Slime.class, MagmaCube.class})
public abstract class CubeTargetingMixin {
    @Unique
    private static final double MAXIMUM_LOCAL_TARGET_HEIGHT = 4.0;

    @Inject(
        method = "lambda$addTargetingGoals$0(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/server/level/ServerLevel;)Z",
        at = @At("HEAD"),
        cancellable = true
    )
    private void gravitychanger$checkTargetHeightAlongGravity(
        final LivingEntity target,
        final ServerLevel level,
        final CallbackInfoReturnable<Boolean> cir
    ) {
        AbstractCubeMob cubeMob = (AbstractCubeMob)(Object)this;
        Direction gravityDirection = GravityDirectionUtil.getGravityDirection(cubeMob);
        if (gravityDirection == Direction.DOWN) {
            return;
        }

        Vec3 localDelta = RotationUtil.vecWorldToPlayer(target.position().subtract(cubeMob.position()), gravityDirection);
        cir.setReturnValue(Math.abs(localDelta.y) <= MAXIMUM_LOCAL_TARGET_HEIGHT);
    }
}
