package svenhjol.charm.feature.glint_coloring.client;

import net.minecraft.world.item.DyeColor;

public interface ColoredGlintState {
    DyeColor charm$glintColor();
    void charm$setGlintColor(DyeColor color);
}
