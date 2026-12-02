package svenhjol.charmony.feature.custom_wood.registry;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.grower.AbstractTreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import svenhjol.charmony.block.CharmonySaplingBlock;
import svenhjol.charmony.feature.custom_wood.CustomWoodHolder;

public class CustomSapling {
   public final Supplier<CharmonySaplingBlock> block;
   public final Supplier<CharmonySaplingBlock.BlockItem> item;

   public CustomSapling(CustomWoodHolder holder) {
      String saplingId = holder.getMaterialName() + "_sapling";
      String treeId = holder.getMaterialName() + "_tree";
      ResourceKey<ConfiguredFeature<?, ?>> key = ResourceKey.create(Registries.CONFIGURED_FEATURE, new ResourceLocation(holder.getModId(), treeId));
      this.block = holder.getRegistry().block(saplingId, () -> new CharmonySaplingBlock(holder.getMaterial(), new AbstractTreeGrower() {
         protected ResourceKey<ConfiguredFeature<?, ?>> getConfiguredFeature(RandomSource random, boolean hasBees) {
            return key;
         }
      }));
      this.item = holder.getRegistry().item(saplingId, () -> new CharmonySaplingBlock.BlockItem(this.block));
      holder.addCreativeTabItem("saplings", this.item);
   }
}
