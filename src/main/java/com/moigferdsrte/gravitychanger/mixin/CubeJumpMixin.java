package com.moigferdsrte.gravitychanger.mixin;

import com.moigferdsrte.gravitychanger.util.GravityDirectionUtil;
import com.moigferdsrte.gravitychanger.util.RotationUtil;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({AbstractCubeMob.class, MagmaCube.class})
public abstract class CubeJumpMixin extends LivingEntity {

    protected CubeJumpMixin(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    @Inject(method = "jumpFromGround", at = @At("HEAD"), cancellable = true)
    private void gravitychanger$jumpAlongGravityDirection(final CallbackInfo ci) {
        AbstractCubeMob cubeMob = (AbstractCubeMob)(Object)this;
        Direction gravityDirection = GravityDirectionUtil.getGravityDirection(cubeMob);
        if (gravityDirection == Direction.DOWN) {
            return;
        }

        ci.cancel();
        double jumpPower = this.getJumpPower();
        if (cubeMob instanceof MagmaCube magmaCube) {
            jumpPower += magmaCube.getSize() * 0.1;
        }
        jumpPower *= GravityDirectionUtil.getJumpVelocityScale(cubeMob);

        Vec3 localMovement = RotationUtil.vecWorldToPlayer(cubeMob.getDeltaMovement(), gravityDirection);
        cubeMob.setDeltaMovement(RotationUtil.vecPlayerToWorld(
            localMovement.x,
            Math.max(jumpPower, localMovement.y),
            localMovement.z,
            gravityDirection
        ));
        cubeMob.needsSync = true;
    }
}
