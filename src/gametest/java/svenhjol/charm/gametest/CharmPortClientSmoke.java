package svenhjol.charm.gametest;

import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.gamerules.GameRules;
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
public final class CharmPortClientSmoke {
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
    private static boolean inventoryVerified;
    private static String worldScenarioResults;

    private CharmPortClientSmoke() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (!Boolean.getBoolean("charm.portClientSmoke")) {
            return;
        }
        var client = Minecraft.getInstance();
        if (assetResults == null) {
            if (client.getOverlay() != null) return;
            if (client.screen instanceof net.neoforged.neoforge.client.gui.LoadingErrorScreen loading) {
                var label = net.neoforged.fml.i18n.FMLTranslations.parseMessage("fml.button.continue.launch");
                var proceed = loading.children().stream()
                    .filter(net.minecraft.client.gui.components.AbstractButton.class::isInstance)
                    .map(net.minecraft.client.gui.components.AbstractButton.class::cast)
                    .filter(button -> button.getMessage().getString().equals(label))
                    .findFirst().orElseThrow(() -> new AssertionError("NeoForge reported a fatal loading issue"));
                proceed.onPress(new net.minecraft.client.input.KeyEvent(0, 0, 0));
                return;
            }
            if (client.screen instanceof AccessibilityOnboardingScreen) {
                client.setScreen(new TitleScreen());
                return;
            }
            if (!(client.screen instanceof TitleScreen)) return;
            assetResults = checkAssets(client);
            var settings = new LevelSettings("Charm client checks", GameType.CREATIVE, false, Difficulty.PEACEFUL,
                true, new GameRules(WorldDataConfiguration.DEFAULT.enabledFeatures()), WorldDataConfiguration.DEFAULT);
            var worldName = "charm-client-test-" + UUID.randomUUID();
            client.createWorldOpenFlows().createFreshLevel(worldName, settings, new WorldOptions(42, Boolean.getBoolean("charm.portWorldScenarios"), false),
                registry -> registry.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), client.screen);
            return;
        }

        if (client.level == null || client.player == null) {
            if (++joinTicks > 1800) {
                throw new AssertionError("Integrated test world did not open");
            }
            return;
        }

        if (nextMenu > 0 && !menuRendered) {
            var name = MENUS.get(nextMenu - 1);
            if (!(client.screen instanceof AbstractContainerScreen<?> screen)
                || screen.getMenu().getType() != BuiltInRegistries.MENU.getValue(id(name))) {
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
            if (Boolean.getBoolean("charm.portReiCheck") && !CharmReiClientCheck.tick(client)) {
                return;
            }
            if (Boolean.getBoolean("charm.portWorldScenarios") && worldScenarioResults == null) {
                worldScenarioResults = CharmRemainingClientChecks.tick(client);
                if (worldScenarioResults == null) return;
            }
            if (Boolean.getBoolean("charm.portOptional") && !CharmOptionalClientChecks.tick(client)) {
                return;
            }
            if (Boolean.getBoolean("charm.portAudiovisual") && !CharmAudiovisualClientChecks.tick(client)) {
                return;
            }
            var sounds = client.getSoundManager();
            if (amethystSound == null) {
                var eventSound = BuiltInRegistries.SOUND_EVENT.getValue(id("amethyst"));
                amethystSound = SimpleSoundInstance.forUI(eventSound, 1.0f);
                sounds.play(amethystSound);
            } else if (sounds.isActive(amethystSound)) {
                finish(client, "CHARM_PORT_CLIENT_PASS: rendered " + MENUS
                    + "; played amethyst; tidied inventory over network; " + assetResults
                    + (Boolean.getBoolean("charm.portReiCheck") ? "; rendered two REI categories" : "")
                    + (worldScenarioResults != null ? "; " + worldScenarioResults : ""));
            } else if (++audioTicks > 60) {
                throw new AssertionError("The amethyst note never entered playback");
            }
            return;
        }
        var name = MENUS.get(nextMenu++);
        var menu = BuiltInRegistries.MENU.getValue(id(name));
        if (menu == null) {
            throw new AssertionError("Missing Charm menu " + name);
        }
        if (name.equals("atlas")) {
            client.player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(BuiltInRegistries.ITEM.getValue(id("atlas"))));
        }
        menuRendered = false;
        menuTicks = 0;
        MenuScreens.create(menu, client, nextMenu, Component.literal("Charm test: " + name));
    }

    private static boolean checkInventoryPacket(Minecraft client) {
        if (inventoryVerified) return true;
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
        inventoryVerified = tidyPacketSent && inventory.getItem(0).is(Items.STICK)
            && inventory.getItem(9).is(Items.APPLE) && inventory.getItem(9).getCount() == 10
            && inventory.getItem(11).isEmpty();
        return inventoryVerified;
    }

    @SubscribeEvent
    public static void onScreenRendered(ScreenEvent.Render.Post event) {
        if (Boolean.getBoolean("charm.portReiCheck")) {
            CharmReiClientCheck.onScreenRendered(event.getScreen());
        }
        if (Boolean.getBoolean("charm.portClientSmoke") && nextMenu > 0
            && event.getScreen() instanceof AbstractContainerScreen<?> screen
            && screen.getMenu().getType() == BuiltInRegistries.MENU.getValue(id(MENUS.get(nextMenu - 1)))) {
            menuRendered = true;
        }
    }

    private static String checkAssets(Minecraft client) {
        var models = client.getModelManager();
        var missingItem = models.getItemModel(Charm.id("missing_model_for_smoke_test"));
        int items = 0;
        for (var entry : BuiltInRegistries.ITEM.entrySet()) {
            if (!Charm.ID.equals(entry.getKey().identifier().getNamespace())) continue;
            var stack = new ItemStack(entry.getValue());
            var model = stack.get(DataComponents.ITEM_MODEL);
            if (model == null || models.getItemModel(model) == missingItem) {
                throw new AssertionError("Missing Charm item definition " + entry.getKey().identifier());
            }
            items++;
        }
        int blocks = 0;
        for (var entry : BuiltInRegistries.BLOCK.entrySet()) {
            if (!Charm.ID.equals(entry.getKey().identifier().getNamespace())) continue;
            for (var state : entry.getValue().getStateDefinition().getPossibleStates()) {
                if (state.getRenderShape() == RenderShape.MODEL
                    && models.getBlockModelShaper().getBlockModel(state) == models.getMissingBlockStateModel()) {
                    throw new AssertionError("Missing Charm block model " + state);
                }
            }
            blocks++;
        }
        if (items == 0 || blocks == 0 || client.getSoundManager().getSoundEvent(Charm.id("amethyst")) == null) {
            throw new AssertionError("Charm assets did not load");
        }
        return items + " item models and " + blocks + " block models";
    }

    private static void finish(Minecraft client, String result) {
        try {
            Files.writeString(client.gameDirectory.toPath().resolve("charm-port-client.txt"), result);
        } catch (IOException error) {
            throw new IllegalStateException("Could not write client test result", error);
        }
        System.out.println(result);
        client.stop();
    }

    private static Identifier id(String name) {
        return Charm.id(name);
    }
}
