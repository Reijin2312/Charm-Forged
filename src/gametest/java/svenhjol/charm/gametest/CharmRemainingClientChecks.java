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
import net.minecraft.core.Direction;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import svenhjol.charm.Charm;
import svenhjol.charm.charmony.event.TooltipRenderEvent;
import svenhjol.charm.feature.tooltip_improvements.client.ShulkerBoxItemTooltip;
import svenhjol.charm.feature.chairs.common.Chair;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.EventBusSubscriber;
import svenhjol.charm.feature.endermite_powder.common.Entity;
import svenhjol.charm.feature.endermite_powder.common.Tags;

@EventBusSubscriber(modid = Charm.ID, value = Dist.CLIENT)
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
    private static boolean shulkerTooltipSeen;
    private static int portableCraftingTicks;
    private static boolean craftingPacketSent;
    private static boolean portableCraftingComplete;
    private static CompletableFuture<BlockPos> chairPosition;
    private static int chairTicks;
    private static boolean chairInteractionSent;
    private static Chair chair;

    private CharmRemainingClientChecks() {}

    static String tick(Minecraft client) {
        if (!checkHoverSorting(client) || !checkEndCityPowder(client)) {
            return null;
        }
        if (!CharmWaypointClientCheck.tick(client) || !checkPortableCrafting(client) || !checkChair(client)) {
            return null;
        }
        return "End City powder, shulker and bundle mouse-wheel round-trip, waypoint compass HUD, portable crafting, and chair seating";
    }

    private static boolean checkChair(Minecraft client) {
        if (++chairTicks > 180) {
            throw new AssertionError("Chair did not synchronize seating and removal to the client");
        }
        var server = client.getSingleplayerServer();
        var uuid = client.player.getUUID();
        if (chairPosition == null) {
            chairPosition = server.submit(() -> {
                var player = server.getPlayerList().getPlayer(uuid);
                var pos = player.blockPosition().east();
                player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                player.level().setBlockAndUpdate(pos, Blocks.OAK_STAIRS.defaultBlockState());
                player.level().setBlockAndUpdate(pos.above(), Blocks.AIR.defaultBlockState());
                player.inventoryMenu.broadcastFullState();
                return pos;
            });
            return false;
        }
        if (!chairPosition.isDone()) return false;
        var pos = chairPosition.join();
        if (!chairInteractionSent) {
            if (!client.level.getBlockState(pos).is(Blocks.OAK_STAIRS) || !client.player.getMainHandItem().isEmpty()) {
                return false;
            }
            client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
            chairInteractionSent = true;
            return false;
        }
        if (chair == null) {
            if (!(client.player.getVehicle() instanceof Chair seat) || !seat.blockPosition().equals(pos)) return false;
            chair = seat;
            server.execute(() -> server.getPlayerList().getPlayer(uuid).level().destroyBlock(pos, false));
            return false;
        }
        if (client.player.isPassenger() || !chair.isRemoved() || client.level.getBlockState(pos).is(Blocks.OAK_STAIRS)) {
            return false;
        }
        System.out.println("CHARM_CHAIR_PASS");
        return true;
    }

    private static boolean checkPortableCrafting(Minecraft client) {
        if (portableCraftingComplete) return true;
        if (++portableCraftingTicks > 120) {
            throw new AssertionError("Portable crafting menu did not open over the network");
        }
        var player = client.player;
        if (portableCraftingTicks == 1) {
            svenhjol.charm.feature.crafting_from_inventory.common.Networking.C2SOpenPortableCrafting.send();
        }
        if (portableCraftingTicks <= 10) {
            if (client.gui.screen() instanceof net.minecraft.client.gui.screens.inventory.CraftingScreen) {
                throw new AssertionError("Portable crafting opened without a crafting table");
            }
            if (portableCraftingTicks == 10) {
                var server = client.getSingleplayerServer();
                var uuid = player.getUUID();
                server.execute(() -> {
                    var owner = server.getPlayerList().getPlayer(uuid);
                    owner.getInventory().setItem(20, new ItemStack(Items.CRAFTING_TABLE));
                    owner.inventoryMenu.broadcastFullState();
                });
            }
            return false;
        }
        if (!player.getInventory().getItem(20).is(Items.CRAFTING_TABLE)) return false;
        if (!craftingPacketSent) {
            craftingPacketSent = true;
            svenhjol.charm.feature.crafting_from_inventory.common.Networking.C2SOpenPortableCrafting.send();
            return false;
        }
        if (!(client.gui.screen() instanceof net.minecraft.client.gui.screens.inventory.CraftingScreen)) return false;
        player.closeContainer();
        portableCraftingComplete = true;
        System.out.println("CHARM_PORTABLE_CRAFTING_PASS");
        return true;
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
                var chunk = ChunkPos.containing(END_SOURCE);
                if (!end.isPositionEntityTicking(END_SOURCE)) {
                    end.setChunkForced(chunk.x(), chunk.z(), true);
                    return false;
                }
                try {
                    usePowderNearEndCity(end);
                    return true;
                } finally {
                    end.setChunkForced(chunk.x(), chunk.z(), false);
                }
            });
        }
        return false;
    }

    private static void usePowderNearEndCity(net.minecraft.server.level.ServerLevel end) {
        var source = END_SOURCE;
        var city = end.findNearestMapStructure(Tags.ENDERMITE_POWDER_LOCATED, source, 12, false);
        if (city == null) {
            throw new AssertionError("Seed 42 has no End City near " + source);
        }
        var type = end.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(BuiltinStructures.END_CITY).value();
        var start = end.getChunk(city).getStartForStructure(type);
        if (start == null || !start.isValid()) {
            throw new AssertionError("No generated End City at the located position " + city);
        }
        var player = FakePlayerFactory.get(end, new GameProfile(UUID.randomUUID(), "CharmPowderTest"));
        player.snapTo(source.getX() + 0.5, source.getY(), source.getZ() + 0.5, 0, 0);
        player.getAbilities().instabuild = false;
        var item = BuiltInRegistries.ITEM.getValue(Charm.id("endermite_powder"));
        var powder = new ItemStack(item, 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, powder);
        player.gameMode.useItem(player, end, powder, InteractionHand.MAIN_HAND);

        var flight = end.getEntitiesOfClass(Entity.class, new AABB(source).inflate(6));
        var coolingDown = player.getCooldowns().isOnCooldown(powder);
        if (powder.getCount() != 1 || !coolingDown || flight.size() != 1) {
            throw new AssertionError("End City powder use yielded count=" + powder.getCount()
                + ", cooldown=" + coolingDown + ", projectiles=" + flight.size());
        }
        var output = net.minecraft.world.level.storage.TagValueOutput.createWithContext(
            net.minecraft.util.ProblemReporter.DISCARDING, end.registryAccess());
        flight.getFirst().saveWithoutId(output);
        var data = output.buildResult();
        if (data.getIntOr("target_x", Integer.MIN_VALUE) != city.getX() || data.getIntOr("target_z", Integer.MIN_VALUE) != city.getZ()) {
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
            TooltipRenderEvent.INSTANCE.handle((graphics, components, x, y, stack) -> {
                if (!shulkerTooltipSeen && scrollStep == 0 && stack != null && stack.is(Items.SHULKER_BOX)
                    && components.stream().anyMatch(ShulkerBoxItemTooltip.class::isInstance)) {
                    shulkerTooltipSeen = true;
                    System.out.println("CHARM_SHULKER_TOOLTIP_PASS: hovered inventory displayed Charm item grid");
                }
            });
            stageTicks = 0;
            var server = client.getSingleplayerServer();
            var uuid = client.player.getUUID();
            server.execute(() -> {
                var player = server.getPlayerList().getPlayer(uuid);
                var items = List.of(new ItemStack(Items.APPLE, 3), new ItemStack(Items.DIAMOND, 2),
                    new ItemStack(Items.STICK, 5));
                var shulker = new ItemStack(Items.SHULKER_BOX);
                shulker.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
                var bundle = new ItemStack(Items.BUNDLE);
                bundle.set(DataComponents.BUNDLE_CONTENTS, new BundleContents(items.stream().map(net.minecraft.world.item.ItemStackTemplate::fromNonEmptyStack).toList()));
                var container = new SimpleContainer(27);
                container.setItem(0, shulker);
                container.setItem(1, bundle);
                player.openMenu(new SimpleMenuProvider((id, inventory, owner) ->
                    ChestMenu.threeRows(id, inventory, container), Component.literal("Charm hover sorting test")));
            });
            return false;
        }
        if (++stageTicks > 240) {
            throw new AssertionError("Container hover/scroll check stopped at step " + scrollStep
                + ", Charm shulker tooltip seen=" + shulkerTooltipSeen);
        }
        if (!(client.gui.screen() instanceof ContainerScreen screen)) {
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
        if (scrollStep == 0 && !shulkerTooltipSeen) return false;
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
            return stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY).items().stream().map(net.minecraft.world.item.ItemStackTemplate::create).toList();
        }
        return stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyItemCopyStream().toList();
    }

    @SubscribeEvent
    public static void onScreenRendered(ScreenEvent.Render.Post event) {
        if (menuRequested && scrollStep < 4 && event.getScreen() instanceof ContainerScreen screen) {
            hoveringExpectedSlot = screen.getSlotUnderMouse() == screen.getMenu().getSlot(scrollStep < 2 ? 0 : 1);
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
            method.invoke(client.mouseHandler, client.getWindow().handle(), x, y);
        } catch (ReflectiveOperationException error) {
            throw new AssertionError("Could not drive Minecraft mouse input", error);
        }
    }
}
