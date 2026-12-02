package svenhjol.charmony_api.event;

import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootDataManager;
import net.minecraft.world.level.storage.loot.LootPool.Builder;

public class LootTableModifyEvent extends CharmEvent<LootTableModifyEvent.Handler> {
   public static final LootTableModifyEvent INSTANCE = new LootTableModifyEvent();

   private LootTableModifyEvent() {
   }

   public void invoke(LootDataManager manager, ResourceLocation tableId, Consumer<Builder> consumer) {
      for (LootTableModifyEvent.Handler handler : this.getHandlers()) {
         handler.run(manager, tableId).ifPresent(consumer);
      }
   }

   @FunctionalInterface
   public interface Handler {
      Optional<Builder> run(LootDataManager var1, ResourceLocation var2);
   }
}
