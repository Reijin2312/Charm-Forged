package svenhjol.charm.charmony.common;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import svenhjol.charm.charmony.event.*;

public final class CommonEvents {
    private static boolean initialized;
    private final CommonRegistry registry;

    public CommonEvents(CommonLoader loader) {
        registry = loader.registry();
        NeoForge.EVENT_BUS.addListener(this::registerBrewingRecipes);
        if (!initialized) {
            registerListeners();
            initialized = true;
        }
    }

    private static void registerListeners() {
        var bus = NeoForge.EVENT_BUS;
        bus.addListener(CommonEvents::attackEntity);
        bus.addListener(CommonEvents::updateAnvil);
        bus.addListener(EventPriority.LOWEST, CommonEvents::breakBlock);
        bus.addListener(EventPriority.LOWEST, CommonEvents::livingDeath);
        bus.addListener(CommonEvents::modifyLootTable);
        bus.addListener(CommonEvents::joinLevel);
        bus.addListener(CommonEvents::leaveLevel);
        bus.addListener(CommonEvents::loadLevel);
        bus.addListener(CommonEvents::useBlock);
        bus.addListener(CommonEvents::useItem);
        bus.addListener(CommonEvents::useEntity);
    }

    public String id() {
        return registry.id();
    }

    private void registerBrewingRecipes(RegisterBrewingRecipesEvent event) {
        for (var mix : registry.potionMixes()) {
            event.getBuilder().addMix(mix.input().get(), mix.reagent().get(), mix.output().get());
        }
    }

    private static void updateAnvil(net.neoforged.neoforge.event.AnvilUpdateEvent event) {
        AnvilUpdateEvent.INSTANCE.invoke(event.getPlayer(), event.getLeft(), event.getRight(), event.getXpCost())
            .ifPresent(recipe -> {
                if (recipe.output.isEmpty()) {
                    event.setCanceled(true);
                } else {
                    event.setOutput(recipe.output);
                    event.setXpCost(recipe.experienceCost);
                    event.setMaterialCost(recipe.materialCost);
                }
            });
    }

    private static void attackEntity(AttackEntityEvent event) {
        var player = event.getEntity();
        if (EntityAttackEvent.INSTANCE.invoke(player, player.level(), InteractionHand.MAIN_HAND, event.getTarget(), null) != InteractionResult.PASS) {
            event.setCanceled(true);
        }
    }

    private static void breakBlock(net.neoforged.neoforge.event.level.block.BreakBlockEvent event) {
        if (!BlockBreakEvent.INSTANCE.invoke(event.getPlayer().level(), event.getPos(), event.getState(), event.getPlayer())) {
            event.setCanceled(true);
        }
    }

    private static void livingDeath(LivingDeathEvent event) {
        if (!event.getEntity().level().isClientSide()) {
            EntityKilledEvent.INSTANCE.invoke(event.getEntity(), event.getSource());
        }
    }

    private static void modifyLootTable(LootTableLoadEvent event) {
        LootTableModifyEvent.INSTANCE.invoke(ResourceKey.create(Registries.LOOT_TABLE, event.getName()), event.getTable());
    }

    private static void joinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel level) {
            EntityJoinEvent.INSTANCE.invoke(event.getEntity(), level);
        }
    }

    private static void leaveLevel(EntityLeaveLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel level) {
            EntityLeaveEvent.INSTANCE.invoke(event.getEntity(), level);
        }
    }

    private static void loadLevel(LevelEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel level) {
            LevelLoadEvent.INSTANCE.invoke(level.getServer(), level);
        }
    }

    private static void useBlock(PlayerInteractEvent.RightClickBlock event) {
        var result = BlockUseEvent.INSTANCE.invoke(event.getEntity(), event.getLevel(), event.getHand(), event.getHitVec());
        if (result != InteractionResult.PASS) {
            event.setCancellationResult(result);
            event.setCanceled(true);
        }
    }

    private static void useItem(PlayerInteractEvent.RightClickItem event) {
        var result = ItemUseEvent.INSTANCE.invoke(event.getEntity(), event.getLevel(), event.getHand());
        if (result != InteractionResult.PASS) {
            if (result instanceof InteractionResult.Success success && success.heldItemTransformedTo() != null) {
                event.getEntity().setItemInHand(event.getHand(), success.heldItemTransformedTo());
            }
            event.setCancellationResult(result);
            event.setCanceled(true);
        }
    }

    private static void useEntity(PlayerInteractEvent.EntityInteractSpecific event) {
        var hit = new EntityHitResult(event.getTarget(), event.getTarget().position().add(event.getLocalPos()));
        var result = EntityUseEvent.INSTANCE.invoke(event.getEntity(), event.getLevel(), event.getHand(), event.getTarget(), hit);
        if (result != InteractionResult.PASS) {
            event.setCancellationResult(result);
            event.setCanceled(true);
        }
    }

    public static float handleBlockBreakSpeed(Player player, BlockState state, float originalSpeed) {
        return BlockBreakSpeedEvent.INSTANCE.invoke(player, state, originalSpeed);
    }

    public static void handleEntityTick(LivingEntity entity) {
        EntityTickEvent.INSTANCE.invoke(entity);
    }

    public static void handlePlayerLogin(Player player) {
        PlayerLoginEvent.INSTANCE.invoke(player);
    }

    public static void handlePlayerTick(Player player) {
        PlayerTickEvent.INSTANCE.invoke(player);
    }
}
