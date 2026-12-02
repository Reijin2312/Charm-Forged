package svenhjol.charmony.client;

import java.util.Comparator;
import java.util.Optional;
import svenhjol.charmony.base.CharmonyConfig;
import svenhjol.charmony.base.CharmonyLoader;
import svenhjol.charmony.base.DefaultFeature;
import svenhjol.charmony.base.Mods;
import svenhjol.charmony.common.CommonFeature;
import svenhjol.charmony.iface.IClientMod;
import svenhjol.charmony.iface.ILog;

public class ClientLoader extends CharmonyLoader<ClientFeature> {
   private final IClientMod mod;

   public ClientLoader(IClientMod mod) {
      this.mod = mod;
   }

   @Override
   protected ILog log() {
      return this.mod.log();
   }

   protected boolean featureSetup(ClientFeature feature) {
      feature.setMod(this.mod);
      Class<? extends CommonFeature> common = feature.commonFeature();
      if (common != null && Mods.hasCommon(this.mod.modId())) {
         Mods.common(this.mod.modId()).loader().get(common).ifPresent(f -> feature.setEnabled(f.isEnabled()));
      }

      return true;
   }

   public <T extends ClientFeature> Optional<T> get(Class<T> clazz) {
      return (Optional<T>)this.features.stream().filter(m -> m.getClass().equals(clazz)).findFirst();
   }

   @Override
   protected void configure() {
      CharmonyConfig config = this.mod.config();
      this.features.sort(Comparator.comparing(DefaultFeature::name));
      config.readConfig(this.getFeatures());
      config.writeConfig(this.getFeatures());
   }

   @Override
   protected void preRegister() {
      this.features.sort(Comparator.comparing(DefaultFeature::priority).reversed());
      this.features.forEach(DefaultFeature::preRegister);
   }

   @Override
   protected void register() {
      this.features.forEach(DefaultFeature::register);
   }
}
