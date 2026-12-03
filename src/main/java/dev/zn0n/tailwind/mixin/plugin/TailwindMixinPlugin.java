package dev.zn0n.tailwind.mixin.plugin;

import net.fabricmc.loader.api.FabricLoader;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;

/**
 * @author rezelyn, zn0n_
 */
public class TailwindMixinPlugin implements IMixinConfigPlugin {
    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.contains(".impl.scenery.")) {
            if (!TailwindMS.watheIsCorrectVersion) return false;
            if (mixinClassName.endsWith("TerrainGraphMixin")) return TailwindMS.sodiumIsPresent;
            if (mixinClassName.contains(".sodium.")) return TailwindMS.sodiumIsPresent;
            if (mixinClassName.endsWith("VanillaSceneryMixin")) return !FabricLoader.getInstance().isModLoaded("sodium");
        }

        return true;
    }
}
