package svenhjol.charmony.base;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import svenhjol.charmony.common.CommonFeature;

public abstract class CharmonyItem extends Item {
   protected final CommonFeature feature;
   protected final Properties properties;

   public CharmonyItem(CommonFeature feature, Properties properties) {
      super(properties);
      this.properties = properties;
      this.feature = feature;
   }

   public boolean isEnabled() {
      return this.feature.isEnabled();
   }
}
