package svenhjol.charm.feature.wood.ebony_wood.client;

import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import svenhjol.charm.feature.core.custom_wood.CustomWood;
import svenhjol.charm.feature.wood.ebony_wood.EbonyWoodClient;
import svenhjol.charm.feature.wood.ebony_wood.common.EbonyMaterial;
import svenhjol.charm.charmony.feature.RegisterHolder;

import java.util.List;

public final class Registers extends RegisterHolder<EbonyWoodClient> {
    public Registers(EbonyWoodClient feature) {
        super(feature);

        var registry = feature.registry();
        var holder = CustomWood.holder(EbonyMaterial.EBONY);

        var door = holder.door().orElseThrow();
        var leaves = holder.leaves().orElseThrow();
        var sapling = holder.sapling().orElseThrow();
        var trapdoor = holder.trapdoor().orElseThrow();

        // Cut out transparent areas.
        registry.blockRenderType(door.block, ChunkSectionLayer.CUTOUT);
        registry.blockRenderType(sapling.block, ChunkSectionLayer.CUTOUT);
        registry.blockRenderType(trapdoor.block, ChunkSectionLayer.CUTOUT);

        // Foliage colors.
        registry.blockColor(registry::handleLeavesColor, List.of(leaves.block));
    }
}
