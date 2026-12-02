package svenhjol.charm.charmony.helper;

import com.google.common.base.CaseFormat;
import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.file.FileNotFoundAction;
import com.electronwill.nightconfig.toml.TomlParser;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.FMLPaths;
import svenhjol.charm.charmony.Charmony;
import svenhjol.charm.charmony.Log;
import svenhjol.charm.charmony.annotation.Configurable;
import svenhjol.charm.charmony.annotation.Feature;
import svenhjol.charm.charmony.enums.Side;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;

public final class ConfigHelper {
    private static final Log LOGGER = new Log(Charmony.ID, "ConfigHelper");

    public static final String DEBUG_MODE = "Debug mode";
    public static final String MIXIN_DISABLE_MODE = "Mixin disable mode";

    public static boolean featureHasConfig(svenhjol.charm.charmony.Feature feature) {
        var fields = new ArrayList<>(Arrays.asList(feature.getClass().getDeclaredFields()));
        return fields.stream().anyMatch(field -> field.getDeclaredAnnotation(Configurable.class) != null);
    }

    public static boolean isModLoaded(String id) {
        var mods = ModList.get();
        return mods == null ? FMLLoader.getCurrent().getLoadingModList().getModFileById(id) != null : mods.isLoaded(id);
    }

    public static boolean isDevEnvironment() {
        return !FMLLoader.getCurrent().isProduction();
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public static boolean isFeatureEnabled(String modId, String featureName) {
        Feature annotation;

        if (featureName.contains(".")) {
            var split = featureName.split("\\.");
            if (split.length > 2) {
                LOGGER.error("Feature name can't be parsed, too many fragments");
                return false;
            }
            featureName = split[0];
        }

        try {
            var clazz = Class.forName("svenhjol." + modId + ".feature." + CaseFormat.UPPER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, featureName) + "." + featureName);
            annotation = clazz.getAnnotation(Feature.class);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Missing feature annotation: " + featureName);
        }

        var path = featureName + ".Enabled";
        var allSidesAreValid = true;
        var configExists = false;

        for (Side side : Side.values()) {
            var fileName = filename(modId, side);
            if (!configExists(fileName)) {
                continue;
            }
            
            configExists = true;
            var toml = read(fileName);
            
            if (toml.contains(path)) {
                // If the "Enabled" path can be found in the config, use its value.
                allSidesAreValid = allSidesAreValid && Boolean.TRUE.equals(toml.get(path));
            }
        }
        
        return configExists ? allSidesAreValid : annotation.enabledByDefault();
    }

    public static boolean configExists(String filename) {
        return configPath(filename).toFile().exists();
    }

    public static Path configDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    public static String filename(String modId, Side side) {
        return modId + "-" + side.getName();
    }

    public static CommentedConfig read(String filename) {
        return new TomlParser().parse(configPath(filename), FileNotFoundAction.READ_NOTHING);
    }

    private static Path configPath(String filename) {
        return configDir().resolve(filename + ".toml");
    }
}
