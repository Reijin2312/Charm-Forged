package svenhjol.charm.mixin.feature.wood.azalea_wood;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.stateproviders.SimpleStateProvider;
import org.spongepowered.asm.mixin.Mixin;
import svenhjol.charm.charmony.Resolve;
import svenhjol.charm.charmony.helper.ConfigHelper;
import svenhjol.charm.feature.core.custom_wood.CustomWood;
import svenhjol.charm.feature.wood.azalea_wood.AzaleaWood;

@Mixin(TreeFeature.class)
public abstract class AzaleaTrunkPlacerMixin {
    @WrapMethod(method = "place")
    private boolean charm$placeAzaleaWithCharmLogs(WorldGenLevel level, ChunkGenerator generator, RandomSource random,
                                                   BlockPos pos, Operation<Boolean> original) {
        var feature = Resolve.feature(AzaleaWood.class);
        if (!feature.isEnabled() || ConfigHelper.isModLoaded("affinity")) {
            return original.call(level, generator, random, pos);
        }
        var tree = (TreeFeature)(Object)this;
        var vanillaAzalea = level.registryAccess().lookupOrThrow(Registries.FEATURE).get(TreeFeatures.AZALEA_TREE);
        if (vanillaAzalea.isEmpty() || vanillaAzalea.get().value() != tree) {
            return original.call(level, generator, random, pos);
        }
        var wood = CustomWood.holder(feature.registers.material.get());
        var trunk = Holder.<net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider>direct(new SimpleStateProvider(wood.log().orElseThrow().block.get().defaultBlockState()));
        var azalea = new TreeFeature(trunk, tree.trunkPlacer(), tree.foliageProvider(), tree.foliagePlacer(),
            tree.rootPlacer(), tree.minimumSize(), tree.decorators(), tree.ignoreVines(), tree.belowTrunkProvider());
        return azalea.place(level, generator, random, pos);
    }
}
