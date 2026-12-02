package svenhjol.charm.gametest;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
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
                var level = player.serverLevel();
                level.setBlockAndUpdate(lodestone, Blocks.LODESTONE.defaultBlockState());
                level.setBlockAndUpdate(lodestone.above(), Blocks.BLUE_BANNER.defaultBlockState());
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
            if (renderHud(client).stream().anyMatch(text -> text.contains(new ItemStack(Items.BLUE_BANNER).getHoverName().getString()))) {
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
        var title = new ItemStack(Items.BLUE_BANNER).getHoverName().getString();
        var expectedCompassText = Component.translatable("gui.charm.compass.closest_waypoint",
            title, "⭐⭐⭐⭐⭐").getString();
        if (!renderHud(client).contains(expectedCompassText)) {
            throw new AssertionError("Compass HUD did not render the nearby blue waypoint: " + renderHud(client));
        }

        removed = true;
        server.execute(() -> {
            var level = server.getPlayerList().getPlayer(uuid).serverLevel();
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

    private static final class RecordingGraphics extends GuiGraphics {
        private final List<String> text = new ArrayList<>();

        private RecordingGraphics(Minecraft client) {
            super(client, client.renderBuffers().bufferSource());
        }

        @Override
        public int drawString(Font font, String value, int x, int y, int color) {
            text.add(value);
            return font.width(value);
        }

        @Override
        public int drawString(Font font, Component value, int x, int y, int color, boolean shadow) {
            return font.width(value);
        }

        @Override
        public void fill(int left, int top, int right, int bottom, int color) {}
    }
}
