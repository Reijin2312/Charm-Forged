package svenhjol.charmony.common;

import svenhjol.charmony.base.CharmonyConfig;
import svenhjol.charmony.iface.ICommonMod;

public class CommonConfig extends CharmonyConfig {
   public CommonConfig(ICommonMod mod) {
      super(mod.modId() + "-common", mod.log());
   }
}
