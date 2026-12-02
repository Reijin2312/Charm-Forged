package svenhjol.charmony.base;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import svenhjol.charmony.iface.IClientMod;
import svenhjol.charmony.iface.ICommonMod;

public class Mods {
   static final Map<String, ICommonMod> COMMON_MODS = new LinkedHashMap<>();
   static final Map<String, IClientMod> CLIENT_MODS = new LinkedHashMap<>();

   public static boolean hasCommon(String modId) {
      return COMMON_MODS.containsKey(modId);
   }

   public static boolean hasClient(String modId) {
      return CLIENT_MODS.containsKey(modId);
   }

   public static ICommonMod common(String modId) {
      if (!COMMON_MODS.containsKey(modId)) {
         throw new RuntimeException("Common mod " + modId + " has not been initialised!");
      } else {
         return COMMON_MODS.get(modId);
      }
   }

   public static ICommonMod common(String modId, Supplier<ICommonMod> mod) {
      if (COMMON_MODS.containsKey(modId)) {
         return COMMON_MODS.get(modId);
      } else {
         ICommonMod instance = mod.get();
         COMMON_MODS.put(modId, instance);
         return instance;
      }
   }

   public static Optional<ICommonMod> optionalCommon(String modId) {
      return hasCommon(modId) ? Optional.of(common(modId)) : Optional.empty();
   }

   public static IClientMod client(String modId) {
      if (!CLIENT_MODS.containsKey(modId)) {
         throw new RuntimeException("Client mod " + modId + " has not been initialised!");
      } else {
         return CLIENT_MODS.get(modId);
      }
   }

   public static IClientMod client(String modId, Supplier<IClientMod> mod) {
      if (CLIENT_MODS.containsKey(modId)) {
         return CLIENT_MODS.get(modId);
      } else {
         IClientMod instance = mod.get();
         CLIENT_MODS.put(modId, instance);
         return instance;
      }
   }

   public static Optional<IClientMod> optionalClient(String modId) {
      return hasClient(modId) ? Optional.of(client(modId)) : Optional.empty();
   }
}
