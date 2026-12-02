package svenhjol.charmony.mixin.advancements;

import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.advancements.AdvancementList;
import net.minecraft.advancements.Advancement.Builder;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import svenhjol.charmony.feature.advancements.Advancements;

@Mixin(AdvancementList.class)
public class AdvancementTreeMixin {
   @Redirect(
      method = "add",
      at = @At(value = "INVOKE", target = "Lcom/google/common/collect/Maps;newHashMap(Ljava/util/Map;)Ljava/util/HashMap;", remap = false)
   )
   private HashMap<ResourceLocation, Builder> hookAdd(Map<ResourceLocation, Builder> map) {
      Map<ResourceLocation, Builder> newMap = new HashMap<>();
      map.forEach((id, builder) -> {
         if (!Advancements.shouldRemove(id)) {
            newMap.put(id, builder);
         }
      });
      return Maps.newHashMap(newMap);
   }
}
