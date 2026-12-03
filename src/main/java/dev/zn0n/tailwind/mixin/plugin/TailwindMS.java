package dev.zn0n.tailwind.mixin.plugin;

import com.bawnorton.mixinsquared.api.MixinCanceller;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.SemanticVersion;
import net.fabricmc.loader.api.metadata.ModMetadata;

import java.util.List;

/**
 * @author rezelyn
 */
public class TailwindMS implements MixinCanceller {
    public static final boolean watheIsCorrectVersion = FabricLoader.getInstance()
            .getModContainer("wathe")
            // No version check needed because we depends on wathe 1.4 in fabric.mod.json
            .filter(mod -> mod.findPath("dev/doctor4t/wathe/client/render/WatheShake.class").isEmpty())
            .isPresent();

    public static final boolean sodiumIsPresentAndSlow = FabricLoader.getInstance()
            .getModContainer("sodium")
            .map(ModContainer::getMetadata).map(ModMetadata::getVersion)
            .filter(version -> version instanceof SemanticVersion v && v.getVersionComponent(1) == 8 && v.getVersionComponent(2) == 13)
            .isPresent();

    public static final boolean sodiumIsPresentAndFast = FabricLoader.getInstance()
            .getModContainer("sodium")
            .map(ModContainer::getMetadata).map(ModMetadata::getVersion)
            .filter(version -> version instanceof SemanticVersion v && v.getVersionComponent(1) >= 8 && v.getVersionComponent(2) >= 14)
            .isPresent();

    public static final boolean sodiumIsPresent = sodiumIsPresentAndSlow || sodiumIsPresentAndFast;

    @Override
    public boolean shouldCancel(List<String> targetClassNames, String mixinClassName) {
        if (!watheIsCorrectVersion) return false;

        return switch (mixinClassName) {
            case "dev.doctor4t.wathe.mixin.client.scenery.CameraMixin",
                 "dev.doctor4t.wathe.mixin.client.scenery.ClientWorldMixin" -> true;

            case "dev.doctor4t.wathe.mixin.compat.sodium.DefaultChunkRendererMixin",
                 "dev.doctor4t.wathe.mixin.compat.sodium.OcclusionCullerMixin",
                 "dev.doctor4t.wathe.mixin.compat.sodium.RenderSectionManagerMixin",
                 "dev.doctor4t.wathe.mixin.client.scenery.SceneryWorldRendererMixin" -> sodiumIsPresent;

            default -> false;
        };
    }
}
