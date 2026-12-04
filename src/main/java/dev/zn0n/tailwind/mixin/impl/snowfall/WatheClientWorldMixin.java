package dev.zn0n.tailwind.mixin.impl.snowfall;

import com.bawnorton.mixinsquared.TargetHandler;
import dev.zn0n.tailwind.Tailwind;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BooleanSupplier;

@Mixin(value = ClientWorld.class, priority = 1500)
public abstract class WatheClientWorldMixin {
    @TargetHandler(mixin = "dev.doctor4t.wathe.mixin.client.scenery.ClientWorldMixin", name = "wathe$addSnowflakes")
    @Inject(method = "@MixinSquared:Handler", at = @At("HEAD"), cancellable = true, remap = false)
    private void tailwind$toggleWatheSnowflakes(BooleanSupplier shouldKeepTicking, CallbackInfo watheCi, CallbackInfo ci) {
        if (!Tailwind.CONFIG.snow.useWatheSnow()) ci.cancel();
    }
}
