package svenhjol.charmony.base;

import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import svenhjol.charmony.common.CommonFeature;

public abstract class CharmonyBlockWithEntity extends BaseEntityBlock {
   protected final CommonFeature feature;

   public CharmonyBlockWithEntity(CommonFeature feature, Properties properties) {
      super(properties);
      this.feature = feature;
   }

   public boolean isEnabled() {
      return this.feature.isEnabled();
   }

   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }
}
