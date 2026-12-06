package dev.zn0n.tailwind.mixin.impl;

import dev.doctor4t.wathe.WatheConfig;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WatheConfig.class)
public class WatheConfigMixin {
    @Inject(method = "writeChanges", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/MinecraftClient;getInstance()Lnet/minecraft/client/MinecraftClient;"), cancellable = true)
    private static void overrideGetInstance(String modid, CallbackInfo ci) {
        if (MinecraftClient.getInstance().options == null) {
            ci.cancel();
        }
    }
}
