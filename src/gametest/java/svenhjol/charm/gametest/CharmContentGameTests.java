package svenhjol.charm.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import svenhjol.charm.Charm;

@GameTestHolder(Charm.ID)
@PrefixGameTestTemplate(false)
public final class CharmContentGameTests {
    private static final BlockPos CENTER = new BlockPos(1, 1, 1);

    private CharmContentGameTests() {}

    @GameTest(template = "empty")
    public static void allRegisteredItemsRoundTripThroughWorldStorage(GameTestHelper helper) {
        var ids = BuiltInRegistries.ITEM.keySet().stream()
            .filter(id -> id.getNamespace().equals(Charm.ID)).sorted().toList();
        helper.assertFalse(ids.isEmpty(), "Charm item registry is empty");

        for (var id : ids) {
            var original = new ItemStack(BuiltInRegistries.ITEM.get(id));
            var registries = helper.getLevel().registryAccess();
            var restored = ItemStack.parse(registries, original.save(registries)).orElseThrow();
            helper.assertTrue(ItemStack.matches(original, restored), "Item failed serialization: " + id);
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void allRegisteredBlocksCanBePlacedInWorld(GameTestHelper helper) {
        var ids = BuiltInRegistries.BLOCK.keySet().stream()
            .filter(id -> id.getNamespace().equals(Charm.ID)).sorted().toList();
        helper.assertFalse(ids.isEmpty(), "Charm block registry is empty");
        helper.setBlock(CENTER.below(), Blocks.STONE);
        helper.setBlock(CENTER.north(), Blocks.STONE);
        helper.setBlock(CENTER.south(), Blocks.STONE);
        var level = helper.getLevel();
        var pos = helper.absolutePos(CENTER);

        for (var id : ids) {
            var block = BuiltInRegistries.BLOCK.get(id);
            level.setBlock(pos, block.defaultBlockState(), Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_CLIENTS);
            helper.assertBlockPresent(block, CENTER);
            var entity = level.getBlockEntity(pos);
            if (entity != null) {
                helper.assertTrue(entity.getType().isValid(level.getBlockState(pos)),
                    "Incompatible block entity for " + id);
            }
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_CLIENTS);
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void azaleaBarrelKeepsInventoryAndDropsItsOwnItem(GameTestHelper helper) {
        var barrel = block("azalea_barrel");
        helper.setBlock(CENTER, barrel);
        var level = helper.getLevel();
        var pos = helper.absolutePos(CENTER);
        var entity = level.getBlockEntity(pos);
        if (!(entity instanceof Container inventory)) {
            helper.fail("Azalea barrel has no inventory");
            return;
        }

        inventory.setItem(4, new ItemStack(Items.COPPER_INGOT, 7));
        var stored = entity.saveWithoutMetadata(level.registryAccess());
        helper.setBlock(CENTER, Blocks.AIR);
        helper.setBlock(CENTER, barrel);
        var restored = level.getBlockEntity(pos);
        restored.loadWithComponents(stored, level.registryAccess());
        var item = ((Container) restored).getItem(4);
        helper.assertTrue(item.is(Items.COPPER_INGOT) && item.getCount() == 7, "Barrel inventory was not restored");

        var drops = Block.getDrops(level.getBlockState(pos), level, pos, restored, null, new ItemStack(Items.IRON_AXE));
        helper.assertTrue(drops.size() == 1 && drops.getFirst().is(barrel.asItem()), "Azalea barrel loot changed");
        helper.succeed();
    }

    @GameTest(template = "arena", timeoutTicks = 80)
    public static void redstoneSandFallsAndPowersItsLandingSpot(GameTestHelper helper) {
        var sand = block("redstone_sand");
        helper.setBlock(CENTER.below(), Blocks.STONE);
        helper.setBlock(CENTER.above(3), sand);
        helper.succeedWhen(() -> {
            helper.assertBlockPresent(sand, CENTER);
            helper.assertRedstoneSignal(CENTER, Direction.EAST, strength -> strength == 15,
                () -> "Settled redstone sand did not emit full power");
        });
    }

    @GameTest(template = "empty")
    public static void pairedDoorsOpenAndCloseFromOneInteraction(GameTestHelper helper) {
        var other = CENTER.east();
        var left = Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.NORTH);
        var right = left.setValue(DoorBlock.HINGE, DoorHingeSide.RIGHT);
        helper.setBlock(CENTER.below(), Blocks.STONE);
        helper.setBlock(other.below(), Blocks.STONE);
        helper.setBlock(CENTER, left);
        helper.setBlock(CENTER.above(), left.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        helper.setBlock(other, right);
        helper.setBlock(other.above(), right.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));

        helper.useBlock(CENTER);
        helper.assertBlockProperty(CENTER, DoorBlock.OPEN, true);
        helper.assertBlockProperty(other, DoorBlock.OPEN, true);
        helper.useBlock(CENTER);
        helper.assertBlockProperty(CENTER, DoorBlock.OPEN, false);
        helper.assertBlockProperty(other, DoorBlock.OPEN, false);
        helper.succeed();
    }

    private static Block block(String id) {
        return BuiltInRegistries.BLOCK.get(Charm.id(id));
    }
}
