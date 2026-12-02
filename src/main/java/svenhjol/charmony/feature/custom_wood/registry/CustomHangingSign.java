package svenhjol.charmony.feature.custom_wood.registry;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.properties.WoodType;
import svenhjol.charmony.block.CharmonyCeilingHangingSignBlock;
import svenhjol.charmony.block.CharmonyWallHangingSignBlock;
import svenhjol.charmony.feature.custom_wood.CustomWoodHelper;
import svenhjol.charmony.feature.custom_wood.CustomWoodHolder;
import svenhjol.charmony.iface.ICommonRegistry;
import svenhjol.charmony.item.CharmonyHangingSignItem;
import svenhjol.charmony_api.iface.IVariantWoodMaterial;

public class CustomHangingSign {
   public final Supplier<CharmonyCeilingHangingSignBlock> hangingBlock;
   public final Supplier<CharmonyWallHangingSignBlock> wallBlock;
   public final Supplier<CharmonyHangingSignItem> item;

   public CustomHangingSign(CustomWoodHolder holder) {
      ICommonRegistry registry = holder.getRegistry();
      IVariantWoodMaterial material = holder.getMaterial();
      WoodType woodType = holder.getWoodType();
      String hangingId = holder.getMaterialName() + "_hanging_sign";
      String wallId = holder.getMaterialName() + "_wall_hanging_sign";
      this.hangingBlock = registry.block(hangingId, () -> new CharmonyCeilingHangingSignBlock(material, woodType));
      this.wallBlock = registry.wallHangingSignBlock(wallId, material, this.hangingBlock, woodType);
      this.item = registry.item(hangingId, () -> new CharmonyHangingSignItem(material, this.hangingBlock, this.wallBlock));
      CustomWoodHelper.addHangingSignItem(this.item);
      registry.blockEntityBlocks(() -> BlockEntityType.HANGING_SIGN, List.of(this.hangingBlock, this.wallBlock));
      holder.addCreativeTabItem("hanging_signs", this.item);
   }
}
