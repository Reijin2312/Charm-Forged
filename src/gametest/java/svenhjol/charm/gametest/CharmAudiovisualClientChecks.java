package svenhjol.charm.gametest;

import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.data.AtlasIds;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import svenhjol.charm.Charm;

final class CharmAudiovisualClientChecks {
    private static final List<String> ANIMATED_SPRITES = List.of(
        "arcane_purpur_block", "arcane_purpur_glyph_block", "chiseled_arcane_purpur_block",
        "chiseled_arcane_purpur_glyph_block", "brain_sea_lantern", "bubble_sea_lantern",
        "fire_sea_lantern", "horn_sea_lantern", "tube_sea_lantern", "kiln_front_on");
    private static CompletableFuture<Void> spyglassPrepared;
    private static CompletableFuture<Void> scopeCapture;
    private static int scopeTicks;
    private static int scopedTicks;
    private static boolean spyglassUsed;
    private static boolean scopeVerified;

    private static CompletableFuture<BlockPos> jukebox;
    private static SimpleSoundInstance backgroundMusic;
    private static int jukeboxTicks;
    private static boolean discInserted;
    private static boolean jukeboxVerified;

    private CharmAudiovisualClientChecks() {}

    static boolean tick(Minecraft client) {
        return checkScope(client) && checkJukebox(client);
    }

    private static boolean checkScope(Minecraft client) {
        if (scopeVerified) return true;
        if (++scopeTicks > 180) throw new AssertionError("Spyglass screenshot timed out");

        var server = client.getSingleplayerServer();
        var player = client.player;
        var uuid = player.getUUID();
        if (spyglassPrepared == null) {
            checkAnimatedSprites(client);
            spyglassPrepared = server.submit(() -> {
                var owner = server.getPlayerList().getPlayer(uuid);
                owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SPYGLASS));
                owner.inventoryMenu.broadcastFullState();
                return null;
            });
            return false;
        }
        if (!spyglassPrepared.isDone()) return false;
        spyglassPrepared.join();
        player.setXRot(-80);
        if (!spyglassUsed && player.getMainHandItem().is(Items.SPYGLASS)) {
            client.options.keyUse.setDown(true);
            client.gameMode.useItem(player, InteractionHand.MAIN_HAND);
            spyglassUsed = true;
        }
        if (scopeCapture != null) {
            if (!scopeCapture.isDone()) return false;
            scopeCapture.join();
            client.options.keyUse.setDown(false);
            client.gameMode.releaseUsingItem(player);
            scopeVerified = true;
            return true;
        }
        if (player.isScoping() && ++scopedTicks == 8) {
            client.gui.toastManager().clear();
            client.gui.hud.getChat().clearMessages(false);
        }
        if (scopedTicks == 10 && scopeCapture == null) {
            scopeCapture = new CompletableFuture<>();
            captureScope(client, Boolean.getBoolean("charm.portOptional"), scopeCapture);
        }
        return false;
    }

    private static void captureScope(Minecraft client, boolean expectVanillaBorder, CompletableFuture<Void> result) {
        Screenshot.takeScreenshot(client.gameRenderer.mainRenderTarget(), image -> {
            try (image) {
                int width = image.getWidth();
                int height = image.getHeight();
                var directory = client.gameDirectory.toPath().resolve("charm-visuals");
                Files.createDirectories(directory);
                var filename = expectVanillaBorder ? "spyglass-vanilla-border.png" : "spyglass-charm.png";
                image.writeToFile(directory.resolve(filename));
                int blackEdges = 0;
                for (int step = 0; step < 20; step++) {
                    int y = height / 3 + step * height / 100;
                    if (isDark(image.getPixel(width / 30, y))) blackEdges++;
                    if (isDark(image.getPixel(width - width / 30 - 1, y))) blackEdges++;
                }
                int center = image.getPixel(width / 2, height / 3);
                if (isDark(center) || (expectVanillaBorder ? blackEdges < 36 : blackEdges > 4)) {
                    throw new AssertionError("Unexpected spyglass overlay: vanilla=" + expectVanillaBorder
                        + ", dark edge samples=" + blackEdges + "/40, center=" + Integer.toHexString(center));
                }
                System.out.println("CHARM_SPYGLASS_PASS " + filename + " dark edges=" + blackEdges + "/40");
                result.complete(null);
            } catch (IOException | RuntimeException | AssertionError error) {
                result.completeExceptionally(error);
            }
        });
    }

    private static void checkAnimatedSprites(Minecraft client) {
        var atlas = client.getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS);
        for (var name : ANIMATED_SPRITES) {
            var id = Charm.id("block/" + name);
            var sprite = atlas.getSprite(id);
            if (!sprite.contents().name().equals(id) || !sprite.contents().isAnimated()) {
                throw new AssertionError("Missing animated block sprite " + id);
            }
        }
        System.out.println("CHARM_ANIMATED_SPRITES_PASS: " + ANIMATED_SPRITES.size() + " loaded block animations");
    }

    private static boolean isDark(int argb) {
        return ((argb >> 16) & 255) < 20 && ((argb >> 8) & 255) < 20 && (argb & 255) < 20;
    }

    private static boolean checkJukebox(Minecraft client) {
        if (jukeboxVerified) return true;
        if (++jukeboxTicks > 220) throw new AssertionError("Jukebox did not play a disc and suppress background music");

        var server = client.getSingleplayerServer();
        var player = client.player;
        var uuid = player.getUUID();
        var sounds = client.getSoundManager();
        if (jukebox == null) {
            jukebox = server.submit(() -> {
                var owner = server.getPlayerList().getPlayer(uuid);
                var pos = owner.blockPosition().west();
                server.overworld().setBlockAndUpdate(pos, Blocks.JUKEBOX.defaultBlockState());
                owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.MUSIC_DISC_CAT));
                owner.inventoryMenu.broadcastFullState();
                return pos;
            });
            return false;
        }
        if (!jukebox.isDone()) return false;
        var pos = jukebox.join();
        if (!client.level.getBlockState(pos).is(Blocks.JUKEBOX)) return false;
        if (backgroundMusic == null) {
            backgroundMusic = SimpleSoundInstance.forMusic(SoundEvents.MUSIC_MENU.value());
            sounds.play(backgroundMusic);
            return false;
        }
        if (!discInserted) {
            if (!sounds.isActive(backgroundMusic) || !player.getMainHandItem().is(Items.MUSIC_DISC_CAT)) return false;
            client.gameMode.useItemOn(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
            discInserted = true;
            return false;
        }
        if (sounds.isActive(backgroundMusic)
            || !client.level.getBlockState(pos).getValue(JukeboxBlock.HAS_RECORD)
            || sounds.soundEngine.instanceBySource.get(SoundSource.RECORDS).stream().noneMatch(sounds::isActive)) {
            return false;
        }
        jukeboxVerified = true;
        System.out.println("CHARM_JUKEBOX_PASS: playing disc suppressed active background music");
        return true;
    }
}
