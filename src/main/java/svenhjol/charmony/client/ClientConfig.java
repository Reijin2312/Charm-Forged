package svenhjol.charmony.client;

import svenhjol.charmony.base.CharmonyConfig;
import svenhjol.charmony.iface.IClientMod;

public class ClientConfig extends CharmonyConfig {
   public ClientConfig(IClientMod mod) {
      super(mod.modId() + "-client", mod.log());
   }
}
