package com.moigferdsrte.gravitychanger.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moigferdsrte.gravitychanger.util.GravityDirectionUtil;
import com.moigferdsrte.gravitychanger.util.RotationUtil;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin extends AbstractClientPlayer {
    public LocalPlayerMixin(ClientLevel level, GameProfile gameProfile) {
        super(level, gameProfile);
    }

    @Inject(method = "moveTowardsClosestSpace", at = @At("HEAD"), cancellable = true)
    private void gravitychanger$skipWorldHorizontalPushOutForSideGravity(final double x, final double z, final CallbackInfo ci) {
        LocalPlayer player = (LocalPlayer)(Object)this;
        if (GravityDirectionUtil.getGravityDirection(player).getAxis().isHorizontal()) {
            ci.cancel();
        }
    }

    @WrapOperation(
            method = "aiStep",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/LocalPlayer;addDeltaMovement(DDD)V",
                    ordinal = 0
            )
    ) private void gravitychanger$moveCreativeFlightVertically(
        final LocalPlayer instance,
        final double x,
        final double y,
        final double z,
        final Operation<Void> original
    ) {
        LocalPlayer player = (LocalPlayer) (Object) this;
        Direction gravityDirection = GravityDirectionUtil.getGravityDirection(player);
        Vec3 movement = RotationUtil.vecPlayerToWorld(x, y, z, gravityDirection);
        original.call(instance, movement.x, movement.y, movement.z);
    }
}
