package svenhjol.charmony.feature.custom_wood.registry;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.properties.WoodType;
import svenhjol.charmony.block.CharmonyStandingSignBlock;
import svenhjol.charmony.block.CharmonyWallSignBlock;
import svenhjol.charmony.feature.custom_wood.CustomWoodHelper;
import svenhjol.charmony.feature.custom_wood.CustomWoodHolder;
import svenhjol.charmony.iface.ICommonRegistry;
import svenhjol.charmony.item.CharmonySignItem;
import svenhjol.charmony_api.iface.IVariantWoodMaterial;

public class CustomSign {
   public final Supplier<CharmonyStandingSignBlock> standingBlock;
   public final Supplier<CharmonyWallSignBlock> wallBlock;
   public final Supplier<CharmonySignItem> item;

   public CustomSign(CustomWoodHolder holder) {
      ICommonRegistry registry = holder.getRegistry();
      IVariantWoodMaterial material = holder.getMaterial();
      WoodType woodType = holder.getWoodType();
      String signId = holder.getMaterialName() + "_sign";
      String wallSignId = holder.getMaterialName() + "_wall_sign";
      this.standingBlock = registry.block(signId, () -> new CharmonyStandingSignBlock(material, woodType));
      this.wallBlock = registry.wallSignBlock(wallSignId, material, this.standingBlock, woodType);
      this.item = registry.item(signId, () -> new CharmonySignItem(material, this.standingBlock, this.wallBlock));
      CustomWoodHelper.addSignItem(this.item);
      registry.blockEntityBlocks(() -> BlockEntityType.SIGN, List.of(this.standingBlock, this.wallBlock));
      holder.addCreativeTabItem("signs", this.item);
   }
}
