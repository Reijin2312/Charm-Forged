package svenhjol.charm.gametest;

import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.telemetry.TelemetryEventSender;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

final class CharmOptionalClientChecks {
    private static CompletableFuture<Void> checks;
    private static int ticks;

    private CharmOptionalClientChecks() {}

    static boolean tick(Minecraft client) {
        if (checks == null) {
            if (client.getTelemetryManager().getOutsideSessionSender() != TelemetryEventSender.DISABLED) {
                throw new AssertionError("Silence did not disable telemetry");
            }
            var server = client.getSingleplayerServer();
            var uuid = client.player.getUUID();
            checks = server.submit(() -> {
                var player = server.getPlayerList().getPlayer(uuid);
                var level = server.overworld();
                var recipe = ResourceKey.create(Registries.RECIPE, Identifier.withDefaultNamespace("diamond_block"));
                if (level.recipeAccess().byKey(recipe).isEmpty() || !player.getRecipeBook().contains(recipe)) {
                    throw new AssertionError("Recipe unlocking did not grant the diamond block recipe on login");
                }
                var pos = player.blockPosition().east(2);
                var original = level.getBlockState(pos);
                var oldHand = player.getMainHandItem();
                var oldRespawn = player.getRespawnConfig();
                try {
                    player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                    level.setBlockAndUpdate(pos, Blocks.RESPAWN_ANCHOR.defaultBlockState()
                        .setValue(RespawnAnchorBlock.CHARGE, 1));
                    var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
                    var interaction = player.gameMode.useItemOn(player, level, ItemStack.EMPTY, InteractionHand.MAIN_HAND, hit);
                    var respawn = player.getRespawnConfig();
                    var state = level.getBlockState(pos);
                    if (respawn == null || !respawn.respawnData().pos().equals(pos)
                        || !state.is(Blocks.RESPAWN_ANCHOR) || state.getValue(RespawnAnchorBlock.CHARGE) != 1) {
                        throw new AssertionError("Using a charged anchor in the Overworld did not set spawn: "
                            + interaction + ", " + state + ", " + respawn);
                    }
                    var transition = player.findRespawnPositionAndUseSpawnBlock(true, TeleportTransition.DO_NOTHING);
                    if (transition.missingRespawnBlock() || transition.position().distanceToSqr(Vec3.atCenterOf(pos)) > 9.0
                        || level.getBlockState(pos).getValue(RespawnAnchorBlock.CHARGE) != 0) {
                        throw new AssertionError("Overworld respawn did not select the anchor and consume its charge");
                    }
                } finally {
                    player.setItemInHand(InteractionHand.MAIN_HAND, oldHand);
                    player.setRespawnPosition(oldRespawn, false);
                    level.setBlockAndUpdate(pos, original);
                }
                System.out.println("CHARM_OPTIONAL_FEATURES_PASS: recipe unlock on login, disabled telemetry, Overworld anchor");
            });
        }
        if (checks.isDone()) {
            checks.join();
            return true;
        }
        if (++ticks > 200) throw new AssertionError("Optional Charm checks timed out");
        return false;
    }
}
