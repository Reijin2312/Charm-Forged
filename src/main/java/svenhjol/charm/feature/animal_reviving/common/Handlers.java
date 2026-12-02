package svenhjol.charm.feature.animal_reviving.common;

import net.minecraft.core.component.DataComponents;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import svenhjol.charm.charmony.feature.FeatureHolder;
import svenhjol.charm.feature.animal_reviving.AnimalReviving;

public final class Handlers extends FeatureHolder<AnimalReviving> {
    public Handlers(AnimalReviving feature) {
        super(feature);
    }

    public InteractionResult itemUsed(Player player, Level level, InteractionHand hand) {
        InteractionHand otherHand;
        if (hand == InteractionHand.MAIN_HAND) {
            otherHand = InteractionHand.OFF_HAND;
        } else {
            otherHand = InteractionHand.MAIN_HAND;
        }

        var pos = player.blockPosition();
        var stack = player.getItemInHand(hand);
        var otherStack = player.getItemInHand(otherHand);

        if (level.isClientSide()
            || !stack.is(Items.NAME_TAG)
            || !otherStack.is(Items.TOTEM_OF_UNDYING)
            || !stack.has(feature().registers.data())
        ) {
            return InteractionResult.PASS;
        }

        var data = stack.get(feature().registers.data());
        if (data != null) {
            var tag = data.copy();
            tag.remove(net.minecraft.world.entity.Entity.TAG_UUID);
            if (EntityType.loadEntityRecursive(tag, level, new net.minecraft.world.entity.EntitySpawnRequest(EntitySpawnReason.TRIGGERED, false), entity -> entity) instanceof LivingEntity revived) {
                revived.setHealth(revived.getMaxHealth());
                revived.setPosRaw(pos.getX(), pos.getY(), pos.getZ());

                if (revived instanceof TamableAnimal animal) {
                    animal.setOwner(player);
                }

                level.addFreshEntity(revived);
                level.playSound(null, pos, SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0f, 1.0f);
                level.broadcastEntityEvent(revived, (byte)35);

                revived.snapTo(player.position());

                if (!player.getAbilities().instabuild) {
                    otherStack.shrink(otherStack.getCount());
                }

                stack.shrink(stack.getCount());

                feature().advancements.revivedAnimal(player);
                return InteractionResult.CONSUME.heldItemTransformedTo(stack);
            }
        }

        return InteractionResult.PASS;
    }

    public void entityKilled(LivingEntity entity, DamageSource source) {
        if (entity instanceof OwnableEntity animal
            && entity.hasCustomName()
            && animal.getOwnerReference() != null
            && !entity.level().isClientSide())
        {
            var level = entity.level();
            var pos = entity.blockPosition();

            // It's possible to dupe saddles. Set inventory slot 0 to empty.
            if (entity instanceof AbstractHorse abstractHorse) {
                var originalItem = abstractHorse.inventory.getItem(0);
                log().dev("Replacing horse inventory item " + originalItem + " with empty stack");
                abstractHorse.inventory.setItem(0, ItemStack.EMPTY);
            }

            var stack = new ItemStack(Items.NAME_TAG);
            stack.set(DataComponents.CUSTOM_NAME, entity.getDisplayName());

            var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, entity.registryAccess());
            if (!entity.save(output)) {
                return;
            }
            stack.set(feature().registers.data(), Data.of(output.buildResult()));

            level.addFreshEntity(new ItemEntity(level, pos.getX() + 0.5d, pos.getY() + 0.5d, pos.getZ() + 0.5d, stack));
        }
    }
}
