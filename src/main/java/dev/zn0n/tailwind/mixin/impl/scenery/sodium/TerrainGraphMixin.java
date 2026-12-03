package dev.zn0n.tailwind.mixin.impl.scenery.sodium;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.doctor4t.wathe.client.WatheClient;
import dev.doctor4t.wathe.compat.IrisHelper;
import dev.zn0n.tailwind.Tailwind;
import net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.RenderSectionManager;
import net.caffeinemc.mods.sodium.client.render.viewport.Viewport;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.ChunkSectionPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SodiumWorldRenderer.class, remap = false)
public class TerrainGraphMixin {
    @Shadow private RenderSectionManager renderSectionManager;
    @Unique private boolean tailwind$moving;
    @Unique private boolean tailwind$limitUpdates;
    @Unique private long tailwind$section;
  
    @Inject(method = "setupTerrain", at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/client/render/chunk/RenderSectionManager;prepareFrame(Lorg/joml/Vector3dc;)V", shift = At.Shift.BEFORE))
    private void tailwind$checkSection(Camera camera, Viewport viewport, boolean spectator, boolean updateChunksImmediately, CallbackInfo ci) {
        boolean moving = WatheClient.isTrainMoving();
        boolean limit = moving && Tailwind.CONFIG.scenery.limitTerrainGraphUpdates() && !IrisHelper.isIrisShaderPackInUse();
        long section = ChunkSectionPos.toLong(camera.getBlockPos());
  
        if (moving != tailwind$moving || limit != tailwind$limitUpdates || (limit && section != tailwind$section)) renderSectionManager.markGraphDirty();

        tailwind$moving = moving;
        tailwind$limitUpdates = limit;
        tailwind$section = section;
    }

    @WrapWithCondition(method = "setupTerrain", at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/client/render/chunk/RenderSectionManager;markGraphDirty()V"))
    private boolean tailwind$allowCameraUpdate(RenderSectionManager manager) {
        return !tailwind$limitUpdates;
    }
}
