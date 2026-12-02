package svenhjol.charmony.mixin.advancements;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Mixin;
import svenhjol.charmony.feature.advancements.Advancements;

@Mixin(ServerAdvancementManager.class)
public abstract class ServerAdvancementManagerMixin extends SimpleJsonResourceReloadListener {
   public ServerAdvancementManagerMixin(Gson gson, String string) {
      super(gson, string);
   }

   protected Map<ResourceLocation, JsonElement> prepare(ResourceManager resourceManager, ProfilerFiller profilerFiller) {
      Map<ResourceLocation, JsonElement> map = super.prepare(resourceManager, profilerFiller);
      HashMap<ResourceLocation, JsonElement> copy = new HashMap<>(map);
      map.forEach((key, val) -> {
         if (Advancements.shouldRemove(key)) {
            copy.remove(key);
         }
      });
      return copy;
   }
}
