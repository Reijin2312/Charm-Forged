package svenhjol.charm.feature.wood.ebony_wood.common;

import java.util.stream.Stream;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

record EbonyTreePatchFeature(Holder<PlacedFeature> feature, int tries, int horizontalSpread, int verticalSpread) implements Feature {
    static final MapCodec<EbonyTreePatchFeature> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        PlacedFeature.CODEC.fieldOf("feature").forGetter(EbonyTreePatchFeature::feature),
        Codec.intRange(1, 256).fieldOf("tries").forGetter(EbonyTreePatchFeature::tries),
        Codec.intRange(0, 256).fieldOf("xz_spread").forGetter(EbonyTreePatchFeature::horizontalSpread),
        Codec.intRange(0, 256).fieldOf("y_spread").forGetter(EbonyTreePatchFeature::verticalSpread)
    ).apply(instance, EbonyTreePatchFeature::new));

    @Override
    public MapCodec<EbonyTreePatchFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
        var candidate = new BlockPos.MutableBlockPos();
        boolean placed = false;
        int horizontal = horizontalSpread + 1;
        int vertical = verticalSpread + 1;
        for (int attempt = 0; attempt < tries; attempt++) {
            candidate.setWithOffset(origin, random.nextInt(horizontal) - random.nextInt(horizontal),
                random.nextInt(vertical) - random.nextInt(vertical), random.nextInt(horizontal) - random.nextInt(horizontal));
            placed |= feature.value().place(level, generator, random, candidate);
        }
        return placed;
    }

    @Override
    public Stream<Holder<Feature>> getSubFeatures() {
        return feature.value().getFeatures();
    }
}
