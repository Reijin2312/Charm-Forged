package svenhjol.charmony.item;

import java.util.function.Supplier;
import net.minecraft.world.item.SignItem;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import svenhjol.charmony_api.iface.IVariantWoodMaterial;

public class CharmonySignItem extends SignItem {
   protected final IVariantWoodMaterial variantMaterial;
   protected final Supplier<? extends SignBlock> signBlock;
   protected final Supplier<? extends WallSignBlock> wallSignBlock;

   public <S extends SignBlock, W extends WallSignBlock> CharmonySignItem(IVariantWoodMaterial material, Supplier<S> signBlock, Supplier<W> wallSignBlock) {
      super(new Properties().stacksTo(16), Blocks.OAK_SIGN, Blocks.OAK_WALL_SIGN);
      this.variantMaterial = material;
      this.signBlock = signBlock;
      this.wallSignBlock = wallSignBlock;
   }

   public Supplier<? extends SignBlock> getSignBlock() {
      return this.signBlock;
   }

   public Supplier<? extends WallSignBlock> getWallSignBlock() {
      return this.wallSignBlock;
   }
}
