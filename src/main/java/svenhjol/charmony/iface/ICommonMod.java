package svenhjol.charmony.iface;

import svenhjol.charmony.common.CommonFeature;
import svenhjol.charmony.common.CommonLoader;

public interface ICommonMod extends IMod<CommonFeature> {
   CommonLoader loader();

   ICommonRegistry registry();

   IServerNetwork network();

   IEvents events();
}
