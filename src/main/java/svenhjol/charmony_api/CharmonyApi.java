package svenhjol.charmony_api;

import java.lang.reflect.Method;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CharmonyApi {
   private static final Logger LOGGER = LogManager.getLogger("CharmonyAPI");
   private static final String API_HELPER = "svenhjol.charmony.helper.ApiHelper";

   public static void registerProvider(Object provider) {
      call("svenhjol.charmony.helper.ApiHelper", "registerProvider", List.of(provider), List.of(Object.class));
   }

   public static <T> T call(String className, String targetMethod) {
      return call(className, targetMethod, List.of(), List.of());
   }

   public static <T> T call(String targetClass, String targetMethod, List<Object> args, List<Class<?>> types) {
      try {
         Class<?> clazz = Class.forName(targetClass);
         Method method = clazz.getMethod(targetMethod, types.toArray(new Class[0]));
         return (T)method.invoke(null, args.toArray(new Object[0]));
      } catch (Exception var6) {
         LOGGER.debug("Call failed. targetClass: " + targetClass + ", targetMethod: " + targetMethod);
         return null;
      }
   }
}
