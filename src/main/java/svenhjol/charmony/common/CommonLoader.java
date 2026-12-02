package svenhjol.charmony.common;

import java.util.Comparator;
import java.util.Optional;
import svenhjol.charmony.base.CharmonyConfig;
import svenhjol.charmony.base.CharmonyLoader;
import svenhjol.charmony.base.DefaultFeature;
import svenhjol.charmony.iface.ICommonMod;
import svenhjol.charmony.iface.ILog;

public class CommonLoader extends CharmonyLoader<CommonFeature> {
   private final ICommonMod mod;

   public CommonLoader(ICommonMod mod) {
      this.mod = mod;
   }

   @Override
   protected ILog log() {
      return this.mod.log();
   }

   protected boolean featureSetup(CommonFeature feature) {
      feature.setMod(this.mod);
      return true;
   }

   public <T extends CommonFeature> Optional<T> get(Class<T> clazz) {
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
