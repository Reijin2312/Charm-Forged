package svenhjol.charmony.feature.advancements;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import svenhjol.charmony.base.Mods;
import svenhjol.charmony.common.CommonFeature;
import svenhjol.charmony.helper.ApiHelper;
import svenhjol.charmony.helper.ResourceLocationHelper;
import svenhjol.charmony_api.iface.IConditionalAdvancement;
import svenhjol.charmony_api.iface.IConditionalAdvancementProvider;

public class Advancements extends CommonFeature {
   public static ResourceLocation ID = new ResourceLocation("charmony_action_performed");
   static ActionPerformed actionPerformed;
   static final List<String> FUZZY_REMOVE = new ArrayList<>();
   static final List<String> EXACT_REMOVE = new ArrayList<>();
   static final List<IConditionalAdvancement> CONDITIONS = new ArrayList<>();

   @Override
   public String description() {
      return "Filter advancements when Charmony-mod features or settings are disabled.\nDisabling this feature will cause unexpected behavior and potentially unachievable advancements.";
   }

   @Override
   public void register() {
      actionPerformed = (ActionPerformed)CriteriaTriggers.register(new ActionPerformed());
   }

   @Override
   public void runWhenEnabled() {
      ApiHelper.consume(IConditionalAdvancementProvider.class, provider -> CONDITIONS.addAll(provider.getAdvancementConditions()));
   }

   public static void handlePackReload(String reason) {
      Mods.common("charmony").log().debug(Advancements.class, "Reloading Charmony custom advancement filtering: " + reason);
      EXACT_REMOVE.clear();
      FUZZY_REMOVE.clear();

      for (IConditionalAdvancement condition : CONDITIONS) {
         if (!condition.test()) {
            condition.advancements().forEach(remove -> {
               if (!remove.contains("*") && remove.contains(":")) {
                  EXACT_REMOVE.add(remove);
               } else {
                  FUZZY_REMOVE.add(remove);
               }
            });
         }
      }
   }

   public static boolean shouldRemove(ResourceLocation id) {
      return ResourceLocationHelper.isDisabledCharmonyFeature(id) || ResourceLocationHelper.match(id, EXACT_REMOVE, FUZZY_REMOVE);
   }

   public static void trigger(ResourceLocation advancement, Player player) {
      if (!player.level().isClientSide) {
         actionPerformed.trigger(advancement, (ServerPlayer)player);
      }
   }
}
