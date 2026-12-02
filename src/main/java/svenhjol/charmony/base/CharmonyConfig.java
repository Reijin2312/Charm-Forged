package svenhjol.charmony.base;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.toml.TomlFormat;
import com.electronwill.nightconfig.toml.TomlWriter;
import com.moandjiezana.toml.Toml;
import java.io.BufferedWriter;
import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import svenhjol.charmony.annotation.Configurable;
import svenhjol.charmony.helper.ConfigHelper;
import svenhjol.charmony.iface.IConfig;
import svenhjol.charmony.iface.ILog;

public abstract class CharmonyConfig implements IConfig {
   private final String filename;
   private final ILog log;
   private static final Map<Field, Object> DEFAULT_FIELD_VALUES = new HashMap<>();
   private boolean hasAppliedConfig = false;

   public CharmonyConfig(String filename, ILog log) {
      this.log = log;
      this.filename = filename;
   }

   public void readConfig(List<? extends DefaultFeature> features) {
      Toml toml = this.read();

      for (DefaultFeature feature : features) {
         String featureName = feature.name();
         if ((toml.isEmpty() || !featureExistsInConfig(toml, featureName)) && !feature.isEnabledByDefault()) {
            feature.setEnabledInConfig(false);
         } else {
            feature.setEnabledInConfig(!isFeatureDisabled(toml, featureName));
         }

         for (Field field : new ArrayList<>(Arrays.asList(feature.getClass().getDeclaredFields()))) {
            try {
               Configurable annotation = field.getDeclaredAnnotation(Configurable.class);
               if (annotation != null) {
                  field.setAccessible(true);
                  String fieldName = annotation.name();
                  if (fieldName.isEmpty()) {
                     fieldName = field.getName();
                  }

                  Object fieldValue = field.get(null);
                  if (!this.hasAppliedConfig) {
                     DEFAULT_FIELD_VALUES.put(field, fieldValue);
                  }

                  if (toml.contains(featureName)) {
                     Toml featureKeys = toml.getTable(featureName);
                     Map<String, Object> mappedKeys = new HashMap<>();
                     featureKeys.toMap().forEach((k, v) -> mappedKeys.put(k.replace("\"", ""), v));
                     Object configValue = mappedKeys.get(fieldName);
                     if (configValue != null) {
                        if (fieldValue instanceof Integer && configValue instanceof Double) {
                           configValue = (int)((Double)configValue).doubleValue();
                        }

                        if (fieldValue instanceof Integer && configValue instanceof Long) {
                           configValue = (int)((Long)configValue).longValue();
                        }

                        if (fieldValue instanceof Float && configValue instanceof Double) {
                           configValue = (float)((Double)configValue).doubleValue();
                        }

                        if (ConfigHelper.isDebugEnabled()) {
                           this.log.info(this.getClass(), "In feature " + featureName + ": setting `" + fieldName + "` to `" + configValue + "`");
                        }

                        field.set(null, configValue);
                     }
                  }
               }
            } catch (Exception var15) {
               this.log.warn(this.getClass(), "Failed to read config field in feature " + featureName + ": " + var15.getMessage());
            }
         }
      }

      this.hasAppliedConfig = true;
   }

   public void writeConfig(List<? extends DefaultFeature> features) {
      CommentedConfig config = TomlFormat.newConfig(LinkedHashMap::new);

      for (DefaultFeature feature : features) {
         String name = feature.name();
         if (feature.canBeDisabled()) {
            String field = name + " enabled";
            String description = feature.description();
            String configName = name + "." + field;
            config.setComment(configName, description);
            config.add(configName, feature.isEnabledInConfig());
         }

         for (Field field : new ArrayList<>(Arrays.asList(feature.getClass().getDeclaredFields()))) {
            try {
               Configurable annotation = field.getDeclaredAnnotation(Configurable.class);
               if (annotation != null) {
                  String fieldName = annotation.name();
                  String fieldDescription = annotation.description();
                  Object fieldValue = field.get(null);
                  String featureConfigName = name + "." + fieldName;
                  config.setComment(featureConfigName, fieldDescription);
                  config.add(featureConfigName, fieldValue);
               }
            } catch (Exception var14) {
               this.log.error(this.getClass(), "Failed to write config property `" + field.getName() + "` in `" + feature.name() + "`");
            }
         }
      }

      if (!config.isEmpty()) {
         this.write(config);
      }
   }

   public static Map<Field, Object> getDefaultFieldValues() {
      return DEFAULT_FIELD_VALUES;
   }

   private Toml read() {
      Toml toml = new Toml();
      Path path = this.getConfigPath();
      File file = path.toFile();
      return !file.exists() ? toml : toml.read(file);
   }

   private void write(CommentedConfig toml) {
      Path path = this.getConfigPath();

      try {
         TomlWriter tomlWriter = new TomlWriter();
         BufferedWriter buffer = Files.newBufferedWriter(path);
         tomlWriter.write(toml, buffer);
         buffer.close();
         this.log.debug(this.getClass(), "Written config to disk");
      } catch (Exception var5) {
         this.log.error(this.getClass(), "Failed to write config: " + var5.getMessage());
      }
   }

   private Path getConfigPath() {
      return ConfigHelper.getConfigDir().resolve(this.filename + ".toml");
   }

   public static boolean isFeatureDisabled(Toml toml, String featureName) {
      String quoted = getQuotedFeatureEnabledName(featureName);
      String featurePath = featureName + "." + quoted;
      return toml.contains(featurePath) && !toml.getBoolean(featurePath);
   }

   private static boolean featureExistsInConfig(Toml toml, String featureName) {
      String quoted = getQuotedFeatureEnabledName(featureName);
      String featurePath = featureName + "." + quoted;
      return toml.contains(featurePath);
   }

   private static String getQuotedFeatureEnabledName(String featureName) {
      String featureEnabled = featureName + " enabled";
      return "\"" + featureEnabled + "\"";
   }
}
