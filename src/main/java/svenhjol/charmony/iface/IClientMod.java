package svenhjol.charmony.iface;

import svenhjol.charmony.client.ClientFeature;
import svenhjol.charmony.client.ClientLoader;

public interface IClientMod extends IMod<ClientFeature> {
   ClientLoader loader();

   IClientRegistry registry();

   IClientNetwork network();

   IEvents events();
}
