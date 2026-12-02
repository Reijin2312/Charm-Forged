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
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;

public class GrindstoneEvents {
   private static final Map<UUID, GrindstoneEvents.GrindstoneMenuInstance> SERVER_INSTANCES = new WeakHashMap<>();
   private static final Map<UUID, GrindstoneEvents.GrindstoneMenuInstance> CLIENT_INSTANCES = new WeakHashMap<>();
   public static final GrindstoneEvents.CalculateOutputEvent CALCULATE_OUTPUT = new GrindstoneEvents.CalculateOutputEvent();
   public static final GrindstoneEvents.CanPlaceEvent CAN_PLACE = new GrindstoneEvents.CanPlaceEvent();
   public static final GrindstoneEvents.CanTakeEvent CAN_TAKE = new GrindstoneEvents.CanTakeEvent();
   public static final GrindstoneEvents.OnTakeEvent ON_TAKE = new GrindstoneEvents.OnTakeEvent();

   @Nullable
   public static GrindstoneEvents.GrindstoneMenuInstance instance(@Nullable Player player) {
      return player == null ? null : getSidedInstance(player);
   }

   public static GrindstoneEvents.GrindstoneMenuInstance create(
      GrindstoneMenu menu, Player player, Inventory inventory, Container input, Container output, ContainerLevelAccess access
   ) {
      GrindstoneEvents.GrindstoneMenuInstance instance = new GrindstoneEvents.GrindstoneMenuInstance(menu, player, inventory, input, output, access);
      putSidedInstance(player, instance);
      return instance;
   }

   public static void remove(Player player) {
      removeSidedInstance(player);
   }

   private static void putSidedInstance(Player player, GrindstoneEvents.GrindstoneMenuInstance instance) {
      UUID uuid = player.getUUID();
      if (player.level().isClientSide) {
         CLIENT_INSTANCES.put(uuid, instance);
      } else {
         SERVER_INSTANCES.put(uuid, instance);
      }
   }

   @Nullable
   private static GrindstoneEvents.GrindstoneMenuInstance getSidedInstance(Player player) {
      UUID uuid = player.getUUID();
      if (player.level().isClientSide && CLIENT_INSTANCES.containsKey(uuid)) {
         return CLIENT_INSTANCES.get(uuid);
      } else {
         return SERVER_INSTANCES.containsKey(uuid) ? SERVER_INSTANCES.get(uuid) : null;
      }
   }

   private static void removeSidedInstance(Player player) {
      UUID uuid = player.getUUID();
      if (player.level().isClientSide) {
         CLIENT_INSTANCES.remove(uuid);
      } else {
         SERVER_INSTANCES.remove(uuid);
      }
   }

   public static class CalculateOutputEvent extends CharmEvent<GrindstoneEvents.CalculateOutputEvent.Handler> {
      private CalculateOutputEvent() {
      }

      public boolean invoke(GrindstoneEvents.GrindstoneMenuInstance instance) {
         for (GrindstoneEvents.CalculateOutputEvent.Handler handler : this.getHandlers()) {
            if (handler.run(instance)) {
               return true;
            }
         }

         return false;
      }

      @FunctionalInterface
      public interface Handler {
         boolean run(GrindstoneEvents.GrindstoneMenuInstance var1);
      }
   }

   public static class CanPlaceEvent extends CharmEvent<GrindstoneEvents.CanPlaceEvent.Handler> {
      private CanPlaceEvent() {
      }

      public boolean invoke(Container container, ItemStack itemStack) {
         for (GrindstoneEvents.CanPlaceEvent.Handler handler : this.getHandlers()) {
            if (handler.run(container, itemStack)) {
               return true;
            }
         }

         return false;
      }

      @FunctionalInterface
      public interface Handler {
         boolean run(Container var1, ItemStack var2);
      }
   }

   public static class CanTakeEvent extends CharmEvent<GrindstoneEvents.CanTakeEvent.Handler> {
      private CanTakeEvent() {
      }

      public InteractionResult invoke(GrindstoneEvents.GrindstoneMenuInstance instance, Player player) {
         for (GrindstoneEvents.CanTakeEvent.Handler handler : this.getHandlers()) {
            InteractionResult result = handler.run(instance, player);
            if (result != InteractionResult.PASS) {
               return result;
            }
         }

         return InteractionResult.PASS;
      }

      @FunctionalInterface
      public interface Handler {
         InteractionResult run(GrindstoneEvents.GrindstoneMenuInstance var1, Player var2);
      }
   }

   public static class GrindstoneMenuInstance {
      public GrindstoneMenu menu;
      public Player player;
      public Inventory inventory;
      public Container input;
      public Container output;
      public ContainerLevelAccess access;

      public GrindstoneMenuInstance(GrindstoneMenu menu, Player player, Inventory inventory, Container input, Container output, ContainerLevelAccess access) {
         this.menu = menu;
         this.player = player;
         this.inventory = inventory;
         this.input = input;
         this.output = output;
         this.access = access;
      }
   }

   public static class OnTakeEvent extends CharmEvent<GrindstoneEvents.OnTakeEvent.Handler> {
      private OnTakeEvent() {
      }

      public boolean invoke(GrindstoneEvents.GrindstoneMenuInstance instance, Player player, ItemStack itemStack) {
         for (GrindstoneEvents.OnTakeEvent.Handler handler : this.getHandlers()) {
            if (handler.run(instance, player, itemStack)) {
               return true;
            }
         }

         return false;
      }

      @FunctionalInterface
      public interface Handler {
         boolean run(GrindstoneEvents.GrindstoneMenuInstance var1, Player var2, ItemStack var3);
      }
   }
}
