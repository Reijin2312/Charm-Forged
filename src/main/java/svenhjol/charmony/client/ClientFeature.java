package svenhjol.charmony.client;

import svenhjol.charmony.base.DefaultFeature;
import svenhjol.charmony.common.CommonFeature;
import svenhjol.charmony.iface.IClientMod;

public abstract class ClientFeature extends DefaultFeature {
   private IClientMod mod;

   public void setMod(IClientMod mod) {
      this.mod = mod;
   }

   public IClientMod mod() {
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

   public Class<? extends CommonFeature> commonFeature() {
      return null;
   }

   @Override
   public boolean canBeDisabled() {
      return false;
   }
}
