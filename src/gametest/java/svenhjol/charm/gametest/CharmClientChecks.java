package svenhjol.charm.gametest;

import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import svenhjol.charm.Charm;
import svenhjol.charm.feature.item_tidying.common.Networking;
import svenhjol.charm.feature.item_tidying.common.TidyType;

@EventBusSubscriber(modid = Charm.ID, value = Dist.CLIENT)
public final class CharmClientChecks {
    private static final List<String> MENUS = List.of("atlas", "kiln", "woodcutter");
    private static String assetResults;
    private static int nextMenu;
    private static int joinTicks;
    private static boolean menuRendered;
    private static int menuTicks;
    private static SimpleSoundInstance amethystSound;
    private static int audioTicks;
    private static int networkTicks;
    private static boolean inventoryPrepared;
    private static boolean tidyPacketSent;

    private CharmClientChecks() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (!Boolean.getBoolean("charm.clientChecks")) {
            return;
        }
        var client = Minecraft.getInstance();
        if (assetResults == null) {
            if (client.screen == null || client.getOverlay() != null) {
                return;
            }
            assetResults = Boolean.getBoolean("charm.remainingChecks") ? "remaining scenarios" : checkAssets(client);
            var settings = new LevelSettings("Charm client checks", GameType.CREATIVE, false, Difficulty.PEACEFUL,
                true, new GameRules(), WorldDataConfiguration.DEFAULT);
            var worldName = "charm-client-test-" + UUID.randomUUID();
            client.createWorldOpenFlows().createFreshLevel(worldName, settings, new WorldOptions(42, Boolean.getBoolean("charm.remainingChecks"), false),
                registry -> registry.registryOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).createWorldDimensions(), client.screen);
            return;
        }

        if (client.level == null || client.player == null) {
            if (++joinTicks > 1800) {
                throw new AssertionError("Integrated test world did not open");
            }
            return;
        }

        if (Boolean.getBoolean("charm.remainingChecks")) {
            var result = CharmRemainingClientChecks.tick(client);
            if (result != null) {
                finish(client, "CHARM_REMAINING_CHECKS_PASS: " + result);
            }
            return;
        }

        if (nextMenu > 0 && !menuRendered) {
            var name = MENUS.get(nextMenu - 1);
            if (!(client.screen instanceof AbstractContainerScreen<?> screen)
                || screen.getMenu().getType() != BuiltInRegistries.MENU.get(id(name))) {
                throw new AssertionError("Wrong screen for Charm menu " + name);
            }
            if (++menuTicks > 120) {
                throw new AssertionError("Screen did not render for " + name);
            }
            return;
        }

        if (nextMenu == MENUS.size()) {
            if (!checkInventoryPacket(client)) {
                return;
            }
            var sounds = client.getSoundManager();
            if (amethystSound == null) {
                var eventSound = BuiltInRegistries.SOUND_EVENT.get(id("amethyst"));
                amethystSound = SimpleSoundInstance.forUI(eventSound, 1.0f);
                sounds.play(amethystSound);
            } else if (sounds.isActive(amethystSound)) {
                finish(client, "CHARM_CLIENT_CHECKS_PASS: rendered " + MENUS
                    + "; played amethyst; tidied inventory over network; " + assetResults);
            } else if (++audioTicks > 60) {
                throw new AssertionError("The amethyst note never entered playback");
            }
            return;
        }
        var name = MENUS.get(nextMenu++);
        var menu = BuiltInRegistries.MENU.get(id(name));
        if (menu == null) {
            throw new AssertionError("Missing Charm menu " + name);
        }
        if (name.equals("atlas")) {
            client.player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(BuiltInRegistries.ITEM.get(id("atlas"))));
        }
        menuRendered = false;
        menuTicks = 0;
        MenuScreens.create(menu, client, nextMenu, Component.literal("Charm test: " + name));
    }

    private static boolean checkInventoryPacket(Minecraft client) {
        if (!inventoryPrepared) {
            inventoryPrepared = true;
            client.setScreen(null);
            client.player.containerMenu = client.player.inventoryMenu;
            var server = client.getSingleplayerServer();
            var uuid = client.player.getUUID();
            server.execute(() -> {
                var player = server.getPlayerList().getPlayer(uuid);
                player.getInventory().setItem(0, new ItemStack(Items.STICK, 1));
                player.getInventory().setItem(9, new ItemStack(Items.APPLE, 7));
                player.getInventory().setItem(11, new ItemStack(Items.APPLE, 3));
                player.inventoryMenu.broadcastFullState();
            });
            return false;
        }
        var inventory = client.player.getInventory();
        if (++networkTicks > 120) {
            throw new AssertionError("Tidying packet did not round-trip (sent=" + tidyPacketSent
                + ", hotbar=" + inventory.getItem(0) + ", slot 9=" + inventory.getItem(9)
                + ", slot 11=" + inventory.getItem(11) + ")");
        }
        if (!tidyPacketSent && inventory.getItem(11).getCount() == 3 && inventory.getItem(9).getCount() == 7) {
            Networking.C2STidyInventory.send(TidyType.PLAYER);
            tidyPacketSent = true;
            return false;
        }
        return tidyPacketSent && inventory.getItem(0).is(Items.STICK)
            && inventory.getItem(9).is(Items.APPLE) && inventory.getItem(9).getCount() == 10
            && inventory.getItem(11).isEmpty();
    }

    @SubscribeEvent
    public static void onScreenRendered(ScreenEvent.Render.Post event) {
        if (Boolean.getBoolean("charm.remainingChecks")) {
            CharmReiClientCheck.onScreenRendered(event.getScreen());
        }
        if (Boolean.getBoolean("charm.clientChecks") && nextMenu > 0
            && event.getScreen() instanceof AbstractContainerScreen<?> screen
            && screen.getMenu().getType() == BuiltInRegistries.MENU.get(id(MENUS.get(nextMenu - 1)))) {
            menuRendered = true;
        }
    }

    private static String checkAssets(Minecraft client) {
        var missing = client.getModelManager().getMissingModel();
        var itemIds = BuiltInRegistries.ITEM.keySet().stream()
            .filter(key -> Charm.ID.equals(key.getNamespace())).sorted().toList();
        var blockIds = BuiltInRegistries.BLOCK.keySet().stream()
            .filter(key -> Charm.ID.equals(key.getNamespace())).sorted().toList();
        if (itemIds.isEmpty() || blockIds.isEmpty()) {
            throw new AssertionError("Charm item or block registry is empty");
        }
        for (var key : itemIds) {
            var item = BuiltInRegistries.ITEM.get(key);
            var model = client.getItemRenderer().getModel(new ItemStack(item), null, null, 0);
            if (model == missing) {
                throw new AssertionError("Missing baked item model for " + key);
            }
        }
        for (var key : blockIds) {
            var block = BuiltInRegistries.BLOCK.get(key);
            for (var state : block.getStateDefinition().getPossibleStates()) {
                if (state.getRenderShape() == RenderShape.MODEL && client.getBlockRenderer().getBlockModel(state) == missing) {
                    throw new AssertionError("Missing baked model for " + state);
                }
            }
        }

        var chestAtlas = client.getTextureAtlas(Sheets.CHEST_SHEET);
        var chestTextures = client.getResourceManager().listResources("textures/entity/chest",
            key -> Charm.ID.equals(key.getNamespace()) && key.getPath().endsWith(".png")).keySet();
        if (chestTextures.isEmpty()) {
            throw new AssertionError("Charm chest textures are missing");
        }
        for (var key : chestTextures) {
            var path = key.getPath();
            var spriteId = id(path.substring("textures/".length(), path.length() - ".png".length()));
            if (!chestAtlas.apply(spriteId).contents().name().equals(spriteId)) {
                throw new AssertionError("Chest sprite was not stitched: " + spriteId);
            }
        }

        int sounds = 0;
        for (var key : client.getSoundManager().getAvailableSounds()) {
            if (!key.getNamespace().equals(Charm.ID)) {
                continue;
            }
            var eventSounds = client.getSoundManager().getSoundEvent(key);
            var sound = eventSounds.getSound(RandomSource.create(42));
            if (client.getResourceManager().getResource(sound.getPath()).isEmpty()) {
                throw new AssertionError("Missing audio resource for " + key);
            }
            sounds++;
        }
        if (sounds < 10 || client.getSoundManager().getSoundEvent(id("amethyst")) == null) {
            throw new AssertionError("Charm sound definitions were not loaded");
        }
        return itemIds.size() + " items, " + blockIds.size()
            + " blocks, " + chestTextures.size() + " stitched chest sprites, " + sounds + " sound events";
    }

    private static void finish(Minecraft client, String result) {
        try {
            Files.writeString(client.gameDirectory.toPath().resolve("charm-client-checks.txt"), result);
        } catch (IOException error) {
            throw new IllegalStateException("Could not write client test result", error);
        }
        System.out.println(result);
        client.stop();
    }

    private static ResourceLocation id(String name) {
        return Charm.id(name);
    }
}
