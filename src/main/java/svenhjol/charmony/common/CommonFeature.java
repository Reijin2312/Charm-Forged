package svenhjol.charmony.common;

import svenhjol.charmony.base.DefaultFeature;
import svenhjol.charmony.iface.ICommonMod;

public abstract class CommonFeature extends DefaultFeature {
   private ICommonMod mod;

   public void setMod(ICommonMod mod) {
      this.mod = mod;
   }

   public ICommonMod mod() {
      if (this.mod == null) {
         throw new RuntimeException("Feature mod not set up");
      } else {
         return this.mod;
      }
   }

   @Override
   public String modId() {
      return this.mod.modId();
   }
}
