package svenhjol.charm.neoforge;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import svenhjol.charm.Charm;
import svenhjol.charm.charmony.Resolve;
import svenhjol.charm.charmony.common.CommonFeature;
import svenhjol.charm.charmony.common.CommonLoader;
import svenhjol.charm.charmony.enums.Side;

public record CharmBiomeModifier(Holder<PlacedFeature> ebonyTrees) implements BiomeModifier {
    public static final MapCodec<CharmBiomeModifier> CODEC =
        PlacedFeature.CODEC.fieldOf("ebony_trees").xmap(CharmBiomeModifier::new, CharmBiomeModifier::ebonyTrees);

    @Override
    public void modify(RegistryAccess registries, Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase == Phase.ADD) {
            Resolve.<CommonFeature, CommonLoader>tryLoader(Side.COMMON, Charm.ID).orElseThrow()
                .registry().modifyBiome(biome, builder, ebonyTrees);
        }
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return CODEC;
    }
}
