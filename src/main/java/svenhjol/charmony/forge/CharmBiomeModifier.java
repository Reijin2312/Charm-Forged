package svenhjol.charmony.forge;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ModifiableBiomeInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

public record CharmBiomeModifier(HolderGetter<PlacedFeature> features) implements BiomeModifier {
    public static final Codec<CharmBiomeModifier> CODEC = RecordCodecBuilder.create(instance ->
        instance.group(RegistryOps.retrieveGetter(Registries.PLACED_FEATURE)).apply(instance, CharmBiomeModifier::new));
    private static final List<Spawn> SPAWNS = new ArrayList<>();
    private static final List<Addition> ADDITIONS = new ArrayList<>();

    public static void addSpawn(Predicate<Holder<Biome>> biomes, MobCategory category, Supplier<? extends EntityType<? extends Entity>> entity,
                                int weight, int minimum, int maximum) {
        SPAWNS.add(new Spawn(biomes, category, entity, weight, minimum, maximum));
    }

    public static void addFeature(Predicate<Holder<Biome>> biomes, GenerationStep.Decoration step, ResourceKey<PlacedFeature> feature) {
        ADDITIONS.add(new Addition(biomes, step, feature));
    }

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase != Phase.ADD) {
            return;
        }
        for (var spawn : SPAWNS) {
            if (spawn.biomes.test(biome)) {
                builder.getMobSpawnSettings().addSpawn(spawn.category,
                    new MobSpawnSettings.SpawnerData(spawn.entity.get(), spawn.weight, spawn.minimum, spawn.maximum));
            }
        }
        for (var addition : ADDITIONS) {
            if (addition.biomes.test(biome)) {
                builder.getGenerationSettings().addFeature(addition.step, features.getOrThrow(addition.feature));
            }
        }
    }

    @Override
    public Codec<? extends BiomeModifier> codec() {
        return CODEC;
    }

    private record Spawn(Predicate<Holder<Biome>> biomes, MobCategory category, Supplier<? extends EntityType<?>> entity,
                         int weight, int minimum, int maximum) {}
    private record Addition(Predicate<Holder<Biome>> biomes, GenerationStep.Decoration step, ResourceKey<PlacedFeature> feature) {}
}
