package dev.zn0n.tailwind.mixin.impl.scenery;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.doctor4t.wathe.client.WatheClient;
import dev.zn0n.tailwind.render.scenery.TrainScenery;
import net.minecraft.client.gl.GlUniform;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.chunk.ChunkBuilder;
import net.minecraft.util.math.BlockPos;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** @author rezelyn */
@Mixin(WorldRenderer.class)
public class VanillaSceneryMixin {
    @Unique private final TrainScenery tailwind$scenery = new TrainScenery();

    @ModifyExpressionValue(method = "setupTerrain", at = @At(value = "FIELD", target = "Lnet/minecraft/client/MinecraftClient;chunkCullingEnabled:Z"))
    private boolean tailwind$includeSourceSections(boolean enabled) {
        return enabled && !WatheClient.isTrainMoving();
    }

    @Inject(method = "renderLayer", at = @At("HEAD"))
    private void tailwind$beginLayer(RenderLayer layer, double x, double y, double z, Matrix4f view, Matrix4f projection, CallbackInfo ci) {
        tailwind$scenery.begin(view, projection, x, y, z);
    }

    @ModifyExpressionValue(method = "renderLayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/chunk/ChunkBuilder$ChunkData;isEmpty(Lnet/minecraft/client/render/RenderLayer;)Z"))
    private boolean tailwind$skipHiddenSection(boolean empty, @Local ChunkBuilder.BuiltChunk chunk) {
        if (empty || !tailwind$scenery.moving()) return empty;

        BlockPos pos = chunk.getOrigin();
        tailwind$scenery.locate(pos.getX(), pos.getY(), pos.getZ());

        return !tailwind$scenery.visible(pos.getX(), pos.getY(), pos.getZ(), false);
    }

    @WrapOperation(method = "renderLayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gl/GlUniform;set(FFF)V", ordinal = 0))
    private void tailwind$positionSection(GlUniform uniform, float x, float y, float z, Operation<Void> original) {
        if (tailwind$scenery.moving()) {
            x += tailwind$scenery.dx();
            y += tailwind$scenery.dy();
            z += tailwind$scenery.dz();
        }

        original.call(uniform, x, y, z);
    }
}
