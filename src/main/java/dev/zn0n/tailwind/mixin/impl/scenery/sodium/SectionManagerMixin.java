package dev.zn0n.tailwind.mixin.impl.scenery.sodium;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.doctor4t.wathe.client.WatheClient;
import dev.zn0n.tailwind.render.scenery.AlwaysVisibleSodiumFrustum;
import net.caffeinemc.mods.sodium.client.render.chunk.RenderSectionManager;
import net.caffeinemc.mods.sodium.client.render.viewport.Viewport;
import org.joml.Vector3d;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = RenderSectionManager.class, remap = false)
public class SectionManagerMixin {
    @ModifyVariable(method = "createTerrainRenderList", at = @At("HEAD"), argsOnly = true, name = "viewport")
    private Viewport tailwind$collectSourceSections(Viewport viewport) {
        if (!WatheClient.isTrainMoving()) return viewport;
        var pos = viewport.getTransform();
        return new Viewport(AlwaysVisibleSodiumFrustum.INST, new Vector3d(pos.x, pos.y, pos.z));
    }

    @ModifyReturnValue(method = "shouldUseOcclusionCulling", at = @At("RETURN"))
    private boolean tailwind$ignoreSourceOcclusion(boolean enabled) {
        return enabled && !WatheClient.isTrainMoving();
    }

    @ModifyExpressionValue(method = "getSearchDistance", at = @At(value = "FIELD", target = "Lnet/caffeinemc/mods/sodium/client/gui/SodiumOptions$PerformanceSettings;useFogOcclusion:Z", opcode = Opcodes.GETFIELD))
    private boolean tailwind$ignoreSourceFog(boolean enabled) {
        return enabled && !WatheClient.isTrainMoving();
    }
}
