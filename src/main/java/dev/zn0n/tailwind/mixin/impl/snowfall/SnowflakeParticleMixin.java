package dev.zn0n.tailwind.mixin.impl.snowfall;

import dev.zn0n.tailwind.Tailwind;
import net.minecraft.client.particle.SnowflakeParticle;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SnowflakeParticle.class, remap = false)
public abstract class SnowflakeParticleMixin extends SpriteBillboardParticle {
    protected SnowflakeParticleMixin(ClientWorld clientWorld, double d, double e, double f) {
        super(clientWorld, d, e, f);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    public void tailwind$initAlpha(ClientWorld world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, SpriteProvider spriteProvider, CallbackInfo ci) {
        alpha = Tailwind.CONFIG.snow.particleFadeInTicks() <= 0 ? .6f : 0f;
    }

    @Inject(method = "tick", at = @At("TAIL"))
    public void tailwind$fadeAlpha(CallbackInfo ci) {
        alpha = .6f * Math.min(1f, (float) age / Math.max(1, Tailwind.CONFIG.snow.particleFadeInTicks()));
    }
}
