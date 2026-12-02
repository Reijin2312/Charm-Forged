package svenhjol.charmony.feature.variant_wood.registry;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.entity.BlockEntityType;
import svenhjol.charmony.feature.variant_wood.block.VariantBarrelBlock;
import svenhjol.charmony.iface.ICommonRegistry;
import svenhjol.charmony_api.iface.IVariantMaterial;

public class CustomBarrel {
   public final Supplier<VariantBarrelBlock> block;
   public final Supplier<VariantBarrelBlock.BlockItem> item;

   public CustomBarrel(ICommonRegistry registry, IVariantMaterial material) {
      String id = material.getSerializedName() + "_barrel";
      this.block = registry.block(id, () -> new VariantBarrelBlock(material));
      this.item = registry.item(id, () -> new VariantBarrelBlock.BlockItem(this.block));
      registry.fuel(this.item);
      registry.blockEntityBlocks(() -> BlockEntityType.BARREL, List.of(this.block));
      registry.pointOfInterestBlockStates(
         () -> (PoiType)BuiltInRegistries.POINT_OF_INTEREST_TYPE.getOrThrow(PoiTypes.FISHERMAN),
         () -> this.block.get().getStateDefinition().getPossibleStates()
      );
   }
}
