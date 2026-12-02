package svenhjol.charm.gametest;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import svenhjol.charm.charmony.Resolve;
import svenhjol.charm.charmony.event.HudRenderEvent;
import svenhjol.charm.feature.waypoints.WaypointsClient;

final class CharmWaypointClientCheck {
    private static BlockPos lodestone;
    private static boolean removed;
    private static boolean complete;
    private static int ticks;

    private CharmWaypointClientCheck() {}

    static boolean tick(Minecraft client) {
        if (complete) {
            return true;
        }
        var server = client.getSingleplayerServer();
        var uuid = client.player.getUUID();
        if (lodestone == null) {
            lodestone = client.player.blockPosition().east(3).below();
            server.execute(() -> {
                var player = server.getPlayerList().getPlayer(uuid);
                var level = player.level();
                level.setBlockAndUpdate(lodestone, Blocks.LODESTONE.defaultBlockState());
                level.setBlockAndUpdate(lodestone.above(), net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.withDefaultNamespace("blue_banner")).defaultBlockState());
                player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.COMPASS));
            });
            return false;
        }
        if (++ticks > 260) {
            throw new AssertionError("Waypoint or compass HUD timed out (removed=" + removed + ")");
        }

        var handler = Resolve.feature(WaypointsClient.class).handlers;
        if (removed) {
            if (handler.isPlayerInRange()) {
                return false;
            }
            if (renderHud(client).stream().anyMatch(text -> text.contains(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.withDefaultNamespace("blue_banner"))).getHoverName().getString()))) {
                throw new AssertionError("Compass still draws the cleared waypoint");
            }
            complete = true;
            System.out.println("CHARM_WAYPOINT_HUD_PASS");
            return true;
        }
        if (!client.player.getOffhandItem().is(Items.COMPASS)
            || !handler.pos().filter(lodestone::equals).isPresent()
            || !handler.color().filter(DyeColor.BLUE::equals).isPresent()) {
            return false;
        }
        var title = new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.withDefaultNamespace("blue_banner"))).getHoverName().getString();
        var expectedCompassText = Component.translatable("gui.charm.compass.closest_waypoint",
            title, "⭐⭐⭐⭐⭐").getString();
        if (!renderHud(client).contains(expectedCompassText)) {
            throw new AssertionError("Compass HUD did not render the nearby blue waypoint: " + renderHud(client));
        }

        removed = true;
        server.execute(() -> {
            var level = server.getPlayerList().getPlayer(uuid).level();
            level.removeBlock(lodestone.above(), false);
            level.removeBlock(lodestone, false);
        });
        return false;
    }

    private static List<String> renderHud(Minecraft client) {
        var graphics = new RecordingGraphics(client);
        HudRenderEvent.INSTANCE.getHandlers().forEach(handler -> handler.run(graphics, DeltaTracker.ZERO));
        return graphics.text;
    }

    private static final class RecordingGraphics extends GuiGraphicsExtractor {
        private final List<String> text = new ArrayList<>();

        private RecordingGraphics(Minecraft client) {
            super(client, new GuiRenderState(), 0, 0);
        }

        @Override
        public void text(Font font, String value, int x, int y, int color) {
            text.add(value);
        }

        @Override
        public void text(Font font, Component value, int x, int y, int color, boolean shadow) {}

        @Override
        public void fill(int left, int top, int right, int bottom, int color) {}
    }
}
