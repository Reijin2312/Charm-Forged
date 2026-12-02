package svenhjol.charm.feature.core.custom_advancements.common;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

public final class ActionPerformed extends SimpleCriterionTrigger<ActionPerformed.TriggerInstance> {
    public void trigger(Identifier action, ServerPlayer player) {
        this.trigger(player, conditions -> conditions.matches(action));
    }

    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public record TriggerInstance(Identifier action, Optional<Holder<LootItemCondition>> player)
        implements SimpleInstance {

        /**
         * @see net.minecraft.advancements.criterion.LootTableTrigger
         * Similar implementation with player.
         */
        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Identifier.CODEC.fieldOf("action")
                .forGetter(TriggerInstance::action),
            LootItemCondition.CODEC.optionalFieldOf("player")
                .forGetter(TriggerInstance::player)
        ).apply(instance, TriggerInstance::new));

        public boolean matches(Identifier action) {
            return this.action.equals(action);
        }

        @Override
        public Optional<Holder<LootItemCondition>> player() {
            return this.player;
        }
    }
}
