package svenhjol.charmony.base;

import java.util.List;
import java.util.function.BooleanSupplier;

public abstract class DefaultFeature {
   private boolean enabled = true;
   private boolean enabledInConfig = true;

   public void preRegister() {
   }

   public void register() {
   }

   public void runAlways() {
   }

   public void runWhenEnabled() {
   }

   public void runWhenDisabled() {
   }

   public String name() {
      return this.getClass().getSimpleName();
   }

   public boolean isEnabled() {
      return this.enabled && this.enabledInConfig;
   }

   public boolean canBeDisabled() {
      return true;
   }

   public boolean isEnabledByDefault() {
      return true;
   }

   public boolean isEnabledInConfig() {
      return this.enabledInConfig;
   }

   public int priority() {
      return 0;
   }

   public String description() {
      return "";
   }

   public List<BooleanSupplier> checks() {
      return List.of();
   }

   public void setEnabled(boolean enabled) {
      this.enabled = enabled;
   }

   public void setEnabledInConfig(boolean enabledInConfig) {
      this.enabledInConfig = enabledInConfig;
   }

   public abstract String modId();
}
