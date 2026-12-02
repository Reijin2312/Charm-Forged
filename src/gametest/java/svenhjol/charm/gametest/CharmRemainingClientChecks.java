package svenhjol.charm.gametest;

import java.lang.reflect.Method;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.util.FakePlayerFactory;
import svenhjol.charm.Charm;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import svenhjol.charm.CharmTags;
import svenhjol.charm.feature.endermite_powder.EndermitePowderEntity;

@Mod.EventBusSubscriber(modid = Charm.ID, value = Dist.CLIENT)
public final class CharmRemainingClientChecks {
    private static final Method MOVE = mouseMethod("onMove");
    private static final Method SCROLL = mouseMethod("onScroll");
    private static final BlockPos END_SOURCE = new BlockPos(1608, 100, 8);
    private static CompletableFuture<Boolean> endCheck;
    private static int endTicks;
    private static boolean menuRequested;
    private static int scrollStep;
    private static int stageTicks;
    private static boolean hoveringExpectedSlot;

    private CharmRemainingClientChecks() {}

    static String tick(Minecraft client) {
        if (!checkHoverSorting(client) || !checkEndCityPowder(client)) {
            return null;
        }
        return "End City powder; shulker and bundle mouse-wheel round-trip";
    }

    private static boolean checkEndCityPowder(Minecraft client) {
        if (endCheck != null && endCheck.isDone() && endCheck.join()) {
            return true;
        }
        if (++endTicks > 1200) {
            throw new AssertionError("End City powder test timed out waiting for the End chunk");
        }
        if (endCheck == null || endCheck.isDone()) {
            var server = client.getSingleplayerServer();
            endCheck = server.submit(() -> {
                var end = server.getLevel(Level.END);
                var chunk = new ChunkPos(END_SOURCE);
                if (!end.isPositionEntityTicking(END_SOURCE)) {
                    if (!end.getForcedChunks().contains(chunk.toLong())) {
                        end.setChunkForced(chunk.x, chunk.z, true);
                    }
                    return false;
                }
                try {
                    usePowderNearEndCity(end);
                    return true;
                } finally {
                    end.setChunkForced(chunk.x, chunk.z, false);
                }
            });
        }
        return false;
    }

    private static void usePowderNearEndCity(net.minecraft.server.level.ServerLevel end) {
        var source = END_SOURCE;
        var city = end.findNearestMapStructure(CharmTags.ENDERMITE_POWDER_LOCATED, source, 12, false);
        if (city == null) {
            throw new AssertionError("Seed 42 has no End City near " + source);
        }
        var type = end.registryAccess().registryOrThrow(Registries.STRUCTURE).get(BuiltinStructures.END_CITY);
        var start = end.getChunk(city).getStartForStructure(type);
        if (start == null || !start.isValid()) {
            throw new AssertionError("No generated End City at the located position " + city);
        }
        var player = FakePlayerFactory.get(end, new GameProfile(UUID.randomUUID(), "CharmPowderTest"));
        player.moveTo(source.getX() + 0.5, source.getY(), source.getZ() + 0.5, 0, 0);
        player.getAbilities().instabuild = false;
        var item = BuiltInRegistries.ITEM.get(new net.minecraft.resources.ResourceLocation(Charm.ID, "endermite_powder"));
        var powder = new ItemStack(item, 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, powder);
        player.gameMode.useItem(player, end, powder, InteractionHand.MAIN_HAND);

        var flight = end.getEntitiesOfClass(EndermitePowderEntity.class, new AABB(source).inflate(6));
        var coolingDown = player.getCooldowns().isOnCooldown(item);
        if (powder.getCount() != 1 || !coolingDown || flight.size() != 1) {
            throw new AssertionError("End City powder use yielded count=" + powder.getCount()
                + ", cooldown=" + coolingDown + ", projectiles=" + flight.size());
        }
        var data = flight.get(0).saveWithoutId(new CompoundTag());
        if (data.getInt("target_x") != city.getX() || data.getInt("target_z") != city.getZ()) {
            throw new AssertionError("Powder did not point to the nearest generated End City " + city + ": " + data);
        }
        System.out.println("CHARM_END_CITY_POWDER_PASS " + city);
    }

    private static boolean checkHoverSorting(Minecraft client) {
        if (scrollStep == 5) {
            return true;
        }
        if (!menuRequested) {
            menuRequested = true;
            stageTicks = 0;
            var server = client.getSingleplayerServer();
            var uuid = client.player.getUUID();
            server.execute(() -> {
                var player = server.getPlayerList().getPlayer(uuid);
                var items = List.of(new ItemStack(Items.APPLE, 3), new ItemStack(Items.DIAMOND, 2),
                    new ItemStack(Items.STICK, 5));
                var contents = NonNullList.withSize(27, ItemStack.EMPTY);
                for (int i = 0; i < items.size(); i++) {
                    contents.set(i, items.get(i).copy());
                }
                var shulker = new ItemStack(Items.SHULKER_BOX);
                BlockItem.setBlockEntityData(shulker, BlockEntityType.SHULKER_BOX,
                    ContainerHelper.saveAllItems(new CompoundTag(), contents));
                var bundle = new ItemStack(Items.BUNDLE);
                var list = new ListTag();
                for (var item : items) {
                    list.add(item.save(new CompoundTag()));
                }
                bundle.getOrCreateTag().put(BundleItem.TAG_ITEMS, list);
                var container = new SimpleContainer(27);
                container.setItem(0, shulker);
                container.setItem(1, bundle);
                player.openMenu(new SimpleMenuProvider((id, inventory, owner) ->
                    ChestMenu.threeRows(id, inventory, container), Component.literal("Charm hover sorting test")));
            });
            return false;
        }
        if (++stageTicks > 240) {
            throw new AssertionError("Mouse wheel did not rotate and synchronize the expected container item at step " + scrollStep);
        }
        if (!(client.screen instanceof ContainerScreen screen)) {
            return false;
        }
        var slot = screen.getMenu().getSlot(scrollStep < 2 ? 0 : 1);
        var expected = scrollStep == 1 || scrollStep == 3
            ? List.of(Items.STICK, Items.APPLE, Items.DIAMOND)
            : List.of(Items.APPLE, Items.DIAMOND, Items.STICK);
        if (!matchesContents(slot.getItem(), expected)
            || (scrollStep == 2 && !matchesContents(screen.getMenu().getSlot(0).getItem(), expected))) {
            return false;
        }

        if (scrollStep == 4) {
            scrollStep++;
            client.player.closeContainer();
            System.out.println("CHARM_HOVER_SORTING_PASS");
            return true;
        }
        if (!hoveringExpectedSlot) {
            var window = client.getWindow();
            var x = (screen.getGuiLeft() + slot.x + 8.0) * window.getScreenWidth() / window.getGuiScaledWidth();
            var y = (screen.getGuiTop() + slot.y + 8.0) * window.getScreenHeight() / window.getGuiScaledHeight();
            mouseInput(MOVE, client, x, y);
            return false;
        }
        mouseInput(SCROLL, client, 0, scrollStep % 2 == 0 ? 1 : -1);
        hoveringExpectedSlot = false;
        scrollStep++;
        return false;
    }

    private static boolean matchesContents(ItemStack stack, List<net.minecraft.world.item.Item> expected) {
        var contents = contents(stack);
        var counts = expected.get(0) == Items.STICK ? List.of(5, 3, 2) : List.of(3, 2, 5);
        return contents.stream().map(ItemStack::getItem).toList().equals(expected)
            && contents.stream().map(ItemStack::getCount).toList().equals(counts);
    }

    private static List<ItemStack> contents(ItemStack stack) {
        if (stack.is(Items.BUNDLE)) {
            return BundleItem.getContents(stack).toList();
        }
        var tag = BlockItem.getBlockEntityData(stack);
        var items = NonNullList.withSize(27, ItemStack.EMPTY);
        if (tag != null) {
            ContainerHelper.loadAllItems(tag, items);
        }
        return items.stream().filter(item -> !item.isEmpty()).toList();
    }

    @SubscribeEvent
    public static void onScreenRendered(ScreenEvent.Render.Post event) {
        if (menuRequested && scrollStep < 4 && event.getScreen() instanceof ContainerScreen screen) {
            hoveringExpectedSlot = screen.hoveredSlot == screen.getMenu().getSlot(scrollStep < 2 ? 0 : 1);
        }
    }

    private static Method mouseMethod(String name) {
        try {
            var method = MouseHandler.class.getDeclaredMethod(name, long.class, double.class, double.class);
            method.setAccessible(true);
            return method;
        } catch (ReflectiveOperationException error) {
            throw new AssertionError("Minecraft mouse callback " + name + " is unavailable", error);
        }
    }

    private static void mouseInput(Method method, Minecraft client, double x, double y) {
        try {
            method.invoke(client.mouseHandler, client.getWindow().getWindow(), x, y);
        } catch (ReflectiveOperationException error) {
            throw new AssertionError("Could not drive Minecraft mouse input", error);
        }
    }
}
