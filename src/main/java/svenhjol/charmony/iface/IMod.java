package svenhjol.charmony.iface;

import java.util.List;
import net.minecraft.resources.ResourceLocation;
import svenhjol.charmony.base.CharmonyConfig;
import svenhjol.charmony.base.DefaultFeature;

public interface IMod<T extends DefaultFeature> {
   String modId();

   ResourceLocation id(String var1);

   ILog log();

   CharmonyConfig config();

   List<Class<? extends T>> features();
}
