package svenhjol.charm.feature.wood.ebony_wood.common;

import java.util.stream.Stream;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

final class EbonyTreePatchFeature extends Feature<EbonyTreePatchFeature.Configuration> {
    EbonyTreePatchFeature() {
        super(Configuration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<Configuration> context) {
        var config = context.config();
        var random = context.random();
        var candidate = new BlockPos.MutableBlockPos();
        boolean placed = false;
        int horizontal = config.horizontalSpread() + 1;
        int vertical = config.verticalSpread() + 1;

        for (int attempt = 0; attempt < config.tries(); attempt++) {
            candidate.setWithOffset(context.origin(), random.nextInt(horizontal) - random.nextInt(horizontal),
                random.nextInt(vertical) - random.nextInt(vertical), random.nextInt(horizontal) - random.nextInt(horizontal));
            placed |= config.feature().value().place(context.level(), context.chunkGenerator(), random, candidate);
        }
        return placed;
    }

    record Configuration(Holder<PlacedFeature> feature, int tries, int horizontalSpread, int verticalSpread)
        implements FeatureConfiguration {
        static final Codec<Configuration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            PlacedFeature.CODEC.fieldOf("feature").forGetter(Configuration::feature),
            Codec.intRange(1, 256).fieldOf("tries").forGetter(Configuration::tries),
            Codec.intRange(0, 256).fieldOf("xz_spread").forGetter(Configuration::horizontalSpread),
            Codec.intRange(0, 256).fieldOf("y_spread").forGetter(Configuration::verticalSpread)
        ).apply(instance, Configuration::new));

        @Override
        public Stream<Holder<ConfiguredFeature<?, ?>>> getSubFeatures() {
            return feature.value().getFeatures();
        }
    }
}
