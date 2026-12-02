package svenhjol.charmony_api.event;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import javax.annotation.Nullable;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;

public class SmithingTableEvents {
   static final Map<UUID, SmithingTableEvents.SmithingTableInstance> SERVER_INSTANCES = new WeakHashMap<>();
   static final Map<UUID, SmithingTableEvents.SmithingTableInstance> CLIENT_INSTANCES = new WeakHashMap<>();
   public static final SmithingTableEvents.ValidateTemplateEvent VALIDATE_TEMPLATE = new SmithingTableEvents.ValidateTemplateEvent();
   public static final SmithingTableEvents.CanPlaceEvent CAN_PLACE = new SmithingTableEvents.CanPlaceEvent();
   public static final SmithingTableEvents.CalculateOutputEvent CALCULATE_OUTPUT = new SmithingTableEvents.CalculateOutputEvent();
   public static final SmithingTableEvents.CanTakeEvent CAN_TAKE = new SmithingTableEvents.CanTakeEvent();
   public static final SmithingTableEvents.OnTakeEvent ON_TAKE = new SmithingTableEvents.OnTakeEvent();

   @Nullable
   public static SmithingTableEvents.SmithingTableInstance instance(@Nullable Player player) {
      return player == null ? null : getSidedInstance(player);
   }

   public static SmithingTableEvents.SmithingTableInstance create(
      SmithingMenu menu, Player player, Inventory inventory, Container input, ResultContainer output, ContainerLevelAccess access
   ) {
      SmithingTableEvents.SmithingTableInstance instance = new SmithingTableEvents.SmithingTableInstance(menu, player, inventory, input, output, access);
      putSidedInstance(player, instance);
      return instance;
   }

   public static void remove(Player player) {
      removeSidedInstance(player);
   }

   static void putSidedInstance(Player player, SmithingTableEvents.SmithingTableInstance instance) {
      UUID uuid = player.getUUID();
      if (player.level().isClientSide) {
         CLIENT_INSTANCES.put(uuid, instance);
      } else {
         SERVER_INSTANCES.put(uuid, instance);
      }
   }

   @Nullable
   static SmithingTableEvents.SmithingTableInstance getSidedInstance(Player player) {
      UUID uuid = player.getUUID();
      if (player.level().isClientSide && CLIENT_INSTANCES.containsKey(uuid)) {
         return CLIENT_INSTANCES.get(uuid);
      } else {
         return SERVER_INSTANCES.containsKey(uuid) ? SERVER_INSTANCES.get(uuid) : null;
      }
   }

   static void removeSidedInstance(Player player) {
      UUID uuid = player.getUUID();
      if (player.level().isClientSide) {
         CLIENT_INSTANCES.remove(uuid);
      } else {
         SERVER_INSTANCES.remove(uuid);
      }
   }

   public static class CalculateOutputEvent extends CharmEvent<SmithingTableEvents.CalculateOutputEvent.Handler> {
      private CalculateOutputEvent() {
      }

      public boolean invoke(SmithingTableEvents.SmithingTableInstance instance) {
         for (SmithingTableEvents.CalculateOutputEvent.Handler handler : this.getHandlers()) {
            if (handler.run(instance)) {
               return true;
            }
         }

         return false;
      }

      @FunctionalInterface
      public interface Handler {
         boolean run(SmithingTableEvents.SmithingTableInstance var1);
      }
   }

   public static class CanPlaceEvent extends CharmEvent<SmithingTableEvents.CanPlaceEvent.Handler> {
      private CanPlaceEvent() {
      }

      public boolean invoke(ItemStack template, Integer slot, ItemStack stack) {
         for (SmithingTableEvents.CanPlaceEvent.Handler handler : this.getHandlers()) {
            if (handler.run(template, slot, stack)) {
               return true;
            }
         }

         return false;
      }

      @FunctionalInterface
      public interface Handler {
         boolean run(ItemStack var1, Integer var2, ItemStack var3);
      }
   }

   public static class CanTakeEvent extends CharmEvent<SmithingTableEvents.CanTakeEvent.Handler> {
      private CanTakeEvent() {
      }

      public InteractionResult invoke(SmithingTableEvents.SmithingTableInstance instance, Player player) {
         for (SmithingTableEvents.CanTakeEvent.Handler handler : this.getHandlers()) {
            InteractionResult result = handler.run(instance, player);
            if (result != InteractionResult.PASS) {
               return result;
            }
         }

         return InteractionResult.PASS;
      }

      @FunctionalInterface
      public interface Handler {
         InteractionResult run(SmithingTableEvents.SmithingTableInstance var1, Player var2);
      }
   }

   public static class OnTakeEvent extends CharmEvent<SmithingTableEvents.OnTakeEvent.Handler> {
      private OnTakeEvent() {
      }

      public boolean invoke(SmithingTableEvents.SmithingTableInstance instance, Player player, ItemStack stack) {
         for (SmithingTableEvents.OnTakeEvent.Handler handler : this.getHandlers()) {
            if (handler.run(instance, player, stack)) {
               return true;
            }
         }

         return false;
      }

      @FunctionalInterface
      public interface Handler {
         boolean run(SmithingTableEvents.SmithingTableInstance var1, Player var2, ItemStack var3);
      }
   }

   public static class SmithingTableInstance {
      public SmithingMenu menu;
      public Player player;
      public Container input;
      public ResultContainer output;
      public Inventory inventory;
      public ContainerLevelAccess access;

      public SmithingTableInstance(SmithingMenu menu, Player player, Inventory inventory, Container input, ResultContainer output, ContainerLevelAccess access) {
         this.menu = menu;
         this.player = player;
         this.input = input;
         this.output = output;
         this.inventory = inventory;
         this.access = access;
      }
   }

   public static class ValidateTemplateEvent extends CharmEvent<SmithingTableEvents.ValidateTemplateEvent.Handler> {
      private ValidateTemplateEvent() {
      }

      public boolean invoke(ItemStack stack) {
         for (SmithingTableEvents.ValidateTemplateEvent.Handler handler : this.getHandlers()) {
            if (handler.run(stack)) {
               return true;
            }
         }

         return false;
      }

      @FunctionalInterface
      public interface Handler {
         boolean run(ItemStack var1);
      }
   }
}
