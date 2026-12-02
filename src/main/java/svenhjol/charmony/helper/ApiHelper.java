package svenhjol.charmony.helper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import svenhjol.charmony.base.Mods;
import svenhjol.charmony.iface.ILog;

public class ApiHelper {
   private static final Map<Class<?>, List<Consumer<Object>>> CONSUMERS = new HashMap<>();
   private static final Map<Class<?>, List<Object>> PROVIDERS = new HashMap<>();
   private static final Map<Consumer<?>, List<Object>> CONSUMED_PROVIDERS = new HashMap<>();

   public static void registerProvider(Object provider) {
      ILog log = Mods.common("charmony").log();
      Class<?>[] interfaces = provider.getClass().getInterfaces();

      for (Class<?> iface : interfaces) {
         PROVIDERS.computeIfAbsent(iface, a -> new ArrayList<>());
         PROVIDERS.get(iface).add(provider);
         if (CONSUMERS.containsKey(iface)) {
            for (Consumer<Object> consumer : CONSUMERS.get(iface)) {
               String providerName = provider.getClass().getSimpleName() + ":" + iface.getSimpleName();
               String consumerName = consumer.toString();
               if (CONSUMED_PROVIDERS.containsKey(consumer) && CONSUMED_PROVIDERS.get(consumer).contains(provider)) {
                  log.debug(ApiHelper.class, "registerProvider(): " + providerName + " already consumed by " + consumerName + ", ignoring.");
               } else {
                  log.debug(ApiHelper.class, "registerProvider(): " + providerName + " consumed by " + consumerName);
                  consumer.accept(provider);
                  CONSUMED_PROVIDERS.computeIfAbsent(consumer, a -> new ArrayList<>()).add(provider);
               }
            }
         }
      }
   }

   public static <T> void consume(Class<T> iface, Consumer<T> consumer) {
      ILog log = Mods.common("charmony").log();
      CONSUMERS.computeIfAbsent(iface, a -> new ArrayList<>());
      Consumer<Object> adapter = provider -> consumer.accept(iface.cast(provider));
      CONSUMERS.get(iface).add(adapter);
      if (PROVIDERS.containsKey(iface)) {
         for (Object provider : PROVIDERS.get(iface)) {
            String providerName = provider.getClass().getSimpleName() + ":" + iface.getSimpleName();
            String consumerName = consumer.toString();
            if (CONSUMED_PROVIDERS.containsKey(adapter) && CONSUMED_PROVIDERS.get(adapter).contains(provider)) {
               log.debug(ApiHelper.class, "consume(): " + providerName + " already consumed by " + consumerName + ", ignoring.");
            } else {
               log.debug(ApiHelper.class, "consume(): " + providerName + " consumed by " + consumerName);
               adapter.accept(provider);
               CONSUMED_PROVIDERS.computeIfAbsent(adapter, a -> new ArrayList<>()).add(provider);
            }
         }
      }
   }
}
