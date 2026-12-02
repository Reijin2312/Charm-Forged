package svenhjol.charmony.base;

import java.util.LinkedList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.stream.Collectors;
import net.minecraft.resources.ResourceLocation;
import svenhjol.charmony.helper.ConfigHelper;
import svenhjol.charmony.helper.TextHelper;
import svenhjol.charmony.iface.ILoader;
import svenhjol.charmony.iface.ILog;

public abstract class CharmonyLoader<T extends DefaultFeature> implements ILoader {
   protected final LinkedList<T> features = new LinkedList<>();

   public void init(List<Class<? extends T>> classes) {
      this.classLoader(classes);
      this.configure();
      this.check();
      this.preRegister();
      this.register();
      this.postRegister();
   }

   public void run() {
      for (T feature : this.getEnabledFeatures()) {
         this.log().info(this.getClass(), "Running " + feature.name());
         feature.runWhenEnabled();
      }

      for (T feature : this.getDisabledFeatures()) {
         this.log().debug(this.getClass(), "Running disabled tasks for " + feature.name());
         feature.runWhenDisabled();
      }

      for (T feature : this.getFeatures()) {
         feature.runAlways();
      }
   }

   public boolean isEnabled(Class<? extends T> feature) {
      return this.getFeatures().stream().anyMatch(m -> m.getClass().equals(feature) && m.isEnabled());
   }

   public boolean isEnabled(String name) {
      return this.getFeatures().stream().anyMatch(m -> m.name().equals(name) && m.isEnabled());
   }

   public boolean isEnabled(ResourceLocation id) {
      String namespace = id.getNamespace();
      String path = id.getPath();
      return Mods.hasCommon(namespace) ? Mods.common(namespace).loader().isEnabled(TextHelper.snakeToUpperCamel(path)) : false;
   }

   public List<T> getFeatures() {
      return this.features;
   }

   public List<T> getEnabledFeatures() {
      return this.features.stream().filter(DefaultFeature::isEnabled).collect(Collectors.toList());
   }

   public List<T> getDisabledFeatures() {
      return this.features.stream().filter(m -> !m.isEnabled()).collect(Collectors.toList());
   }

   protected void classLoader(List<Class<? extends T>> classes) {
      if (classes.isEmpty()) {
         this.log().warn(this.getClass(), "No classes to load for " + this.getClass());
      } else {
         int size = classes.size();
         this.log().info(this.getClass(), size + " class" + (size > 1 ? "es" : "") + " to load for " + this.getClass());

         for (Class<? extends T> clazz : classes) {
            try {
               T feature = (T)clazz.getDeclaredConstructor().newInstance();
               boolean result = this.featureSetup(feature);
               if (!result) {
                  String message = "Failed to initialize feature: " + feature.getClass();
                  this.log().error(this.getClass(), message);
                  throw new RuntimeException(message);
               }

               this.getFeatures().add(feature);
            } catch (Exception var7) {
               Throwable cause = var7.getCause();
               String message = cause != null ? cause.getMessage() : var7.getMessage();
               this.log().error(this.getClass(), "Failed to initialize feature " + clazz + ": " + message);
               throw new RuntimeException(message);
            }
         }
      }
   }

   protected boolean featureSetup(T feature) {
      return true;
   }

   protected void configure() {
   }

   protected void check() {
      boolean debug = ConfigHelper.isDebugEnabled();

      for (T feature : this.getFeatures()) {
         boolean enabledInConfig = feature.isEnabledInConfig();
         boolean passedCheck = feature.isEnabled() && (feature.checks().isEmpty() || feature.checks().stream().allMatch(BooleanSupplier::getAsBoolean));
         feature.setEnabled(enabledInConfig && passedCheck);
         if (!enabledInConfig) {
            if (debug) {
               this.log().warn(this.getClass(), "Disabled in configuration: " + feature.name());
            }
         } else if (!passedCheck) {
            if (debug) {
               this.log().warn(this.getClass(), "Failed check: " + feature.name());
            }
         } else if (!feature.isEnabled()) {
            if (debug) {
               this.log().warn(this.getClass(), "Disabled automatically: " + feature.name());
            }
         } else {
            this.log().info(this.getClass(), "Enabled " + feature.name());
         }
      }
   }

   protected void preRegister() {
   }

   protected void register() {
   }

   protected void postRegister() {
   }

   protected abstract ILog log();
}
