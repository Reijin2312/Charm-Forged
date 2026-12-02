package svenhjol.charmony.common;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import svenhjol.charmony.iface.ICommonMod;
import svenhjol.charmony.iface.IEvents;
import svenhjol.charmony.recipe.SortingRecipeManager;
import svenhjol.charmony_api.event.*;

public class CommonEvents implements IEvents {
    public CommonEvents(ICommonMod mod) {
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener((EntityJoinLevelEvent event) -> {
            if (event.getLevel() instanceof ServerLevel level) {
                EntityJoinEvent.INSTANCE.invoke(event.getEntity(), level);
            }
        });
        gameBus.addListener((EntityLeaveLevelEvent event) -> {
            if (event.getLevel() instanceof ServerLevel level) {
                EntityLeaveEvent.INSTANCE.invoke(event.getEntity(), level);
            }
        });
        gameBus.addListener(EventPriority.LOWEST, (LivingDeathEvent event) -> {
            if (!event.getEntity().level().isClientSide) {
                EntityKilledEvent.INSTANCE.invoke(event.getEntity(), event.getSource());
            }
        });
        gameBus.addListener((PlayerEvent.PlayerLoggedInEvent event) -> PlayerLoginEvent.INSTANCE.invoke(event.getEntity()));
        gameBus.addListener((TickEvent.PlayerTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END) {
                PlayerTickEvent.INSTANCE.invoke(event.player);
            }
        });
        gameBus.addListener((AttackEntityEvent event) -> {
            var player = event.getEntity();
            if (EntityAttackEvent.INSTANCE.invoke(player, player.level(), InteractionHand.MAIN_HAND, event.getTarget(), null) != InteractionResult.PASS) {
                event.setCanceled(true);
            }
        });
        gameBus.addListener((PlayerInteractEvent.EntityInteractSpecific event) -> {
            var hit = new EntityHitResult(event.getTarget(), event.getTarget().position().add(event.getLocalPos()));
            complete(event, EntityUseEvent.INSTANCE.invoke(event.getEntity(), event.getLevel(), event.getHand(), event.getTarget(), hit));
        });
        gameBus.addListener((PlayerInteractEvent.EntityInteract event) ->
            complete(event, EntityUseEvent.INSTANCE.invoke(event.getEntity(), event.getLevel(), event.getHand(), event.getTarget(), null)));
        gameBus.addListener((PlayerInteractEvent.RightClickBlock event) ->
            complete(event, BlockUseEvent.INSTANCE.invoke(event.getEntity(), event.getLevel(), event.getHand(), event.getHitVec())));
        gameBus.addListener((PlayerInteractEvent.RightClickItem event) -> {
            var outcome = ItemUseEvent.INSTANCE.invoke(event.getEntity(), event.getLevel(), event.getHand());
            if (outcome.getResult() != InteractionResult.PASS) {
                event.getEntity().setItemInHand(event.getHand(), outcome.getObject());
                complete(event, outcome.getResult());
            }
        });
        gameBus.addListener((PlayerEvent.BreakSpeed event) ->
            event.setNewSpeed(BlockBreakSpeedEvent.INSTANCE.invoke(event.getEntity(), event.getState(), event.getNewSpeed())));
        gameBus.addListener((LevelEvent.Load event) -> {
            if (event.getLevel() instanceof ServerLevel level) {
                LevelLoadEvent.INSTANCE.invoke(level.getServer(), level);
            }
        });
        gameBus.addListener((BlockEvent.BreakEvent event) -> {
            if (event.getLevel() instanceof ServerLevel level &&
                    !BlockBreakEvent.INSTANCE.invoke(level, event.getPos(), event.getState(), event.getPlayer())) {
                event.setCanceled(true);
            }
        });
        gameBus.addListener((AddReloadListenerEvent event) -> event.addListener(new SortingRecipeManager()));
    }

    private static void complete(PlayerInteractEvent event, InteractionResult result) {
        if (result != InteractionResult.PASS) {
            event.setCancellationResult(result);
            event.setCanceled(true);
        }
    }
}
