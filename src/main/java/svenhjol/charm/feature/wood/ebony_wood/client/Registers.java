package svenhjol.charm.feature.wood.ebony_wood.client;

import svenhjol.charm.feature.core.custom_wood.CustomWood;
import svenhjol.charm.feature.wood.ebony_wood.EbonyWoodClient;
import svenhjol.charm.feature.wood.ebony_wood.common.EbonyMaterial;
import svenhjol.charm.charmony.feature.RegisterHolder;

import java.util.List;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.block.state.BlockState;

public final class Registers extends RegisterHolder<EbonyWoodClient> {
    public Registers(EbonyWoodClient feature) {
        super(feature);

        var registry = feature.registry();
        var holder = CustomWood.holder(EbonyMaterial.EBONY);

        var leaves = holder.leaves().orElseThrow();
        registry.blockColor(new BlockTintSource() {
            @Override
            public int color(BlockState state) {
                return FoliageColor.FOLIAGE_DEFAULT;
            }

            @Override
            public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
                return BiomeColors.getAverageFoliageColor(level, pos);
            }
        }, List.of(leaves.block));
    }
}
