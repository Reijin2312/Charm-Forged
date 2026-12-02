package svenhjol.charmony.helper;

import java.util.List;
import net.minecraft.resources.ResourceLocation;
import svenhjol.charmony.base.Mods;
import svenhjol.charmony.common.CommonLoader;
import svenhjol.charmony.iface.ILog;

public class ResourceLocationHelper {
   public static boolean isDisabledCharmonyFeature(ResourceLocation res) {
      ILog log = Mods.common("charmony").log();
      String namespace = res.getNamespace();
      String path = res.getPath();
      if (!namespace.equals("minecraft") && Mods.hasCommon(namespace)) {
         String featureName = TextHelper.snakeToUpperCamel(path.split("/")[0]);
         CommonLoader loader = Mods.common(namespace).loader();
         if (!loader.isEnabled(featureName)) {
            log.debug(ResourceLocationHelper.class, "Feature " + featureName + " not enabled for " + res);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean match(ResourceLocation res, List<String> exactMatches, List<String> fuzzyMatches) {
      ILog log = Mods.common("charmony").log();
      String id = res.toString();
      String path;
      if (id.contains(":")) {
         path = id.split(":")[1];
      } else {
         path = id;
      }

      if (exactMatches.contains(id)) {
         log.debug(ResourceLocationHelper.class, "Removed " + id + ": exact id match was found");
         return true;
      } else {
         for (String str : fuzzyMatches) {
            String pattern = TextHelper.createRegexFromGlob(str);
            if (id.matches(pattern) || !str.contains(":") && path.matches(pattern)) {
               log.debug(ResourceLocationHelper.class, "Removed " + id + ": fuzzy match was found (" + str + ")");
               return true;
            }
         }

         return false;
      }
   }
}
