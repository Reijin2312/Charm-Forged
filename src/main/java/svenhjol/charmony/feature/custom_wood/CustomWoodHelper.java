package svenhjol.charmony.feature.custom_wood;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.vehicle.Boat.Type;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.Item;
import svenhjol.charmony.item.CharmonyBoatItem;
import svenhjol.charmony.item.CharmonyHangingSignItem;
import svenhjol.charmony.item.CharmonySignItem;

public class CustomWoodHelper {
   static final Map<Type, Supplier<CharmonyBoatItem>> BOAT_ITEM = new HashMap<>();
   static final Map<Type, Supplier<CharmonyBoatItem>> CHEST_BOAT_ITEM = new HashMap<>();
   static final Map<Type, ResourceLocation> BOAT_PLANKS = new HashMap<>();
   static final Map<String, Map<String, Supplier<? extends Item>>> CREATIVE_TAB_ITEMS = new HashMap<>();
   static final List<Supplier<CharmonySignItem>> SIGN_ITEMS = new ArrayList<>();
   static final List<Supplier<CharmonyHangingSignItem>> HANGING_SIGN_ITEMS = new ArrayList<>();
   public static final String BOATS = "boats";
   public static final String CHEST_BOATS = "chest_boats";
   public static final String BUTTONS = "buttons";
   public static final String DOORS = "doors";
   public static final String FENCES = "fences";
   public static final String GATES = "gates";
   public static final String HANGING_SIGNS = "hanging_signs";
   public static final String LEAVES = "leaves";
   public static final String LOGS = "logs";
   public static final String PLANKS = "planks";
   public static final String PRESSURE_PLATES = "pressure_plates";
   public static final String SAPLINGS = "saplings";
   public static final String SIGNS = "signs";
   public static final String SLABS = "slabs";
   public static final String STAIRS = "stairs";
   public static final String STRIPPED_LOGS = "stripped_logs";
   public static final String STRIPPED_WOODS = "stripped_wood";
   public static final String TRAPDOORS = "trapdoors";
   public static final String WOODS = "woods";
   public static final List<String> BUILDING_BLOCKS = List.of(
      "buttons", "doors", "fences", "gates", "logs", "planks", "pressure_plates", "slabs", "stairs", "stripped_logs", "stripped_wood", "trapdoors", "woods"
   );

   public static void addCreativeTabItem(String modId, String group, Supplier<? extends Item> item) {
      CREATIVE_TAB_ITEMS.computeIfAbsent(modId, m -> new LinkedHashMap<>()).put(group, item);
   }

   public static Map<String, Map<String, Supplier<? extends Item>>> getCreativeTabItems() {
      return CREATIVE_TAB_ITEMS;
   }

   public static void setItemForBoat(Type type, Supplier<CharmonyBoatItem> item) {
      BOAT_ITEM.put(type, item);
   }

   public static void setItemForChestBoat(Type type, Supplier<CharmonyBoatItem> item) {
      CHEST_BOAT_ITEM.put(type, item);
   }

   public static void setPlanksForBoat(Type type, ResourceLocation id) {
      BOAT_PLANKS.put(type, id);
   }

   public static void addSignItem(Supplier<CharmonySignItem> item) {
      if (!SIGN_ITEMS.contains(item)) {
         SIGN_ITEMS.add(item);
      }
   }

   public static void addHangingSignItem(Supplier<CharmonyHangingSignItem> item) {
      if (!HANGING_SIGN_ITEMS.contains(item)) {
         HANGING_SIGN_ITEMS.add(item);
      }
   }

   @Nullable
   public static BoatItem getBoatByType(Type boatType) {
      return BOAT_ITEM.getOrDefault(boatType, () -> null).get();
   }

   @Nullable
   public static BoatItem getChestBoatByType(Type boatType) {
      return CHEST_BOAT_ITEM.getOrDefault(boatType, () -> null).get();
   }

   public static List<Supplier<CharmonySignItem>> getSignItems() {
      return SIGN_ITEMS;
   }

   public static List<Supplier<CharmonyHangingSignItem>> getHangingSignItems() {
      return HANGING_SIGN_ITEMS;
   }

   public static Map<Type, ResourceLocation> getBoatPlanks() {
      return BOAT_PLANKS;
   }
}
