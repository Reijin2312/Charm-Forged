package svenhjol.charmony.helper;

import com.moandjiezana.toml.Toml;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.loading.FMLPaths;

public class ConfigHelper {
   private static boolean hasCheckedDebugConfig = false;
   private static boolean hasCheckedCompatConfig = false;
   private static boolean cachedDebugValue = false;
   private static boolean cachedCompatValue = false;

   public static boolean isModLoaded(String modName) {
      var mods = ModList.get();
      return mods != null ? mods.isLoaded(modName) : FMLLoader.getLoadingModList().getModFileById(modName) != null;
   }

   public static boolean isDebugEnabled() {
      boolean isDevEnvironment = !FMLLoader.isProduction();
      if (isDevEnvironment) {
         return true;
      } else {
         if (!hasCheckedDebugConfig) {
            Toml toml = read(getFilename("charmony", ConfigHelper.Side.COMMON));
            String key = "Diagnostics.\"Debug mode\"";
            if (toml.contains(key)) {
               cachedDebugValue = toml.getBoolean(key);
            }

            hasCheckedDebugConfig = true;
         }

         return cachedDebugValue;
      }
   }

   public static boolean isCompatEnabled() {
      if (!hasCheckedCompatConfig) {
         Toml toml = read(getFilename("charmony", ConfigHelper.Side.COMMON));
         String key = "Diagnostics.\"Compat mode\"";
         if (toml.contains(key)) {
            cachedCompatValue = toml.getBoolean(key);
         }

         hasCheckedCompatConfig = true;
      }

      return cachedCompatValue;
   }

   public static boolean isFeatureEnabled(String filename, String featureName) {
      Toml toml = read(filename);
      String quoted = getQuotedFeatureEnabledName(featureName);
      String path = featureName + "." + quoted;
      return toml.contains(path) ? toml.getBoolean(path) : true;
   }

   public static boolean configExists(String filename) {
      return getConfigPath(filename).toFile().exists();
   }

   public static Path getConfigDir() {
      return FMLPaths.CONFIGDIR.get();
   }

   public static String getFilename(String modId, ConfigHelper.Side side) {
      return modId + "-" + side.getName();
   }

   static Toml read(String filename) {
      Toml toml = new Toml();
      Path path = getConfigPath(filename);
      File file = path.toFile();
      return !file.exists() ? toml : toml.read(file);
   }

   static Path getConfigPath(String filename) {
      return Paths.get(getConfigDir() + "/" + filename + ".toml");
   }

   static String getQuotedFeatureEnabledName(String featureName) {
      String featureEnabled = featureName + " enabled";
      return "\"" + featureEnabled + "\"";
   }

   public static enum Side {
      CLIENT,
      COMMON,
      SERVER;

      public String getName() {
         return this.name().toLowerCase(Locale.ROOT);
      }
   }
}
