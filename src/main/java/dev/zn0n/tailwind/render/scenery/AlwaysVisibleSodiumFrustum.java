package dev.zn0n.tailwind.render.scenery;

import net.caffeinemc.mods.sodium.client.render.viewport.frustum.Frustum;
import org.joml.FrustumIntersection;

public enum AlwaysVisibleSodiumFrustum implements Frustum {
    INST;

    @Override
    public boolean testAab(float v, float v1, float v2, float v3, float v4, float v5) {
        return true;
    }

    @Override
    public int intersectAab(float v, float v1, float v2, float v3, float v4, float v5) {
        return FrustumIntersection.INSIDE;
    }

    @Override
    public boolean testSection(float v, float v1, float v2) {
        return true;
    }

    @Override
    public boolean testSectionExpanded(float v, float v1, float v2, float v3) {
        return true;
    }
}
