package svenhjol.charmony.item;

import java.util.function.Supplier;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import svenhjol.charmony_api.iface.IVariantWoodMaterial;

public class CharmonyHangingSignItem extends HangingSignItem {
   protected final IVariantWoodMaterial variantMaterial;
   protected final Supplier<? extends CeilingHangingSignBlock> hangingBlock;
   protected final Supplier<? extends WallHangingSignBlock> wallSignBlock;

   public <S extends CeilingHangingSignBlock, W extends WallHangingSignBlock> CharmonyHangingSignItem(
      IVariantWoodMaterial material, Supplier<S> hangingBlock, Supplier<W> wallSignBlock
   ) {
      super(Blocks.OAK_HANGING_SIGN, Blocks.OAK_WALL_HANGING_SIGN, new Properties().stacksTo(16));
      this.variantMaterial = material;
      this.hangingBlock = hangingBlock;
      this.wallSignBlock = wallSignBlock;
   }

   public Supplier<? extends CeilingHangingSignBlock> getHangingBlock() {
      return this.hangingBlock;
   }

   public Supplier<? extends WallHangingSignBlock> getWallSignBlock() {
      return this.wallSignBlock;
   }
}
