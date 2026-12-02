package svenhjol.charmony.feature.advancements;

import com.google.gson.JsonObject;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SerializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;

public class ActionPerformed extends SimpleCriterionTrigger<ActionPerformed.TriggerInstance> {
   protected ActionPerformed.TriggerInstance createInstance(JsonObject jsonObject, ContextAwarePredicate predicate, DeserializationContext deserializer) {
      ResourceLocation action = new ResourceLocation(GsonHelper.getAsString(jsonObject, "action"));
      return new ActionPerformed.TriggerInstance(action, predicate);
   }

   public void trigger(ResourceLocation action, ServerPlayer player) {
      this.trigger(player, conditions -> conditions.matches(action));
   }

   public ResourceLocation getId() {
      return Advancements.ID;
   }

   public static class TriggerInstance extends AbstractCriterionTriggerInstance {
      private final ResourceLocation action;

      public TriggerInstance(ResourceLocation action, ContextAwarePredicate predicate) {
         super(Advancements.ID, predicate);
         this.action = action;
      }

      public JsonObject serializeToJson(SerializationContext context) {
         JsonObject jsonObject = super.serializeToJson(context);
         jsonObject.addProperty("action", this.action.toString());
         return jsonObject;
      }

      public boolean matches(ResourceLocation action) {
         return this.action.equals(action);
      }
   }
}
