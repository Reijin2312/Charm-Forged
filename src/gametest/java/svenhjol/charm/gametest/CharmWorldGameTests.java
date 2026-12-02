package svenhjol.charm.gametest;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import svenhjol.charm.Charm;
import svenhjol.charm.charmony.Resolve;
import svenhjol.charm.feature.mooblooms.common.Moobloom;
import svenhjol.charm.feature.waypoints.Waypoints;

@GameTestHolder(Charm.ID)
@PrefixGameTestTemplate(false)
public final class CharmWorldGameTests {
    private static final BlockPos CENTER = new BlockPos(1, 1, 1);

    private CharmWorldGameTests() {}

    @GameTest(template = "arena")
    public static void shovelAndHoeConvertDirtBothWays(GameTestHelper helper) {
        helper.setBlock(CENTER, Blocks.DIRT);
        var level = helper.getLevel();
        var pos = helper.absolutePos(CENTER);
        var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "CharmPathTest"));
        player.setPos(pos.getX(), pos.getY() + 1, pos.getZ());

        for (var tool : List.of(Items.IRON_SHOVEL, Items.IRON_HOE)) {
            var stack = new ItemStack(tool);
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            player.gameMode.useItemOn(player, level, stack, InteractionHand.MAIN_HAND, hit);
            helper.assertBlockPresent(tool == Items.IRON_SHOVEL ? Blocks.DIRT_PATH : Blocks.DIRT, CENTER);
            helper.assertTrue(stack.getDamageValue() == 1, "Path conversion did not use tool durability");
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void torchflowerLightsItsOwnBlock(GameTestHelper helper) {
        helper.setBlock(CENTER.below(), Blocks.DIRT);
        helper.setBlock(CENTER, Blocks.TORCHFLOWER);
        var pos = helper.absolutePos(CENTER);
        var level = helper.getLevel();
        helper.assertTrue(level.getBlockState(pos).getLightEmission(level, pos) > 0, "Torchflower emitted no light");
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void tameWolfIgnoresPlayerDamageButWildWolfDoesNot(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var source = helper.getLevel().damageSources().playerAttack(player);
        var pet = helper.spawn(EntityType.WOLF, CENTER);
        pet.tame(player);
        var health = pet.getHealth();
        pet.hurt(source, 2.0f);
        helper.assertTrue(pet.getHealth() == health, "A player damaged a tame wolf");

        var wild = helper.spawn(EntityType.WOLF, CENTER.east(3));
        health = wild.getHealth();
        wild.hurt(source, 2.0f);
        helper.assertTrue(wild.getHealth() < health, "Player damage was incorrectly blocked for a wild wolf");
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void allRegisteredEntityTypesSpawnAndRestore(GameTestHelper helper) {
        var ids = BuiltInRegistries.ENTITY_TYPE.keySet().stream()
            .filter(id -> id.getNamespace().equals(Charm.ID)).sorted().toList();
        helper.assertFalse(ids.isEmpty(), "Charm entity registry is empty");
        var level = helper.getLevel();

        for (var id : ids) {
            var type = BuiltInRegistries.ENTITY_TYPE.get(id);
            var original = helper.spawn(type, CENTER);
            var saved = original.saveWithoutId(new CompoundTag());
            original.discard();
            var restored = type.create(level);
            helper.assertTrue(restored != null, "Could not recreate " + id);
            restored.load(saved);
            helper.assertTrue(level.addFreshEntity(restored), "Could not restore " + id + " to the world");
            helper.assertTrue(restored.getType() == type, "Wrong restored entity type for " + id);
            restored.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void ebonyFeatureGrowsTrunkAndCanopy(GameTestHelper helper) {
        var root = new BlockPos(4, 1, 4);
        helper.setBlock(root.below(), Blocks.DIRT);
        var level = helper.getLevel();
        var pos = helper.absolutePos(root);
        var feature = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).get(Charm.id("ebony_tree"));
        helper.assertTrue(feature != null, "Ebony configured feature is missing");
        helper.assertTrue(feature.place(level, level.getChunkSource().getGenerator(), RandomSource.create(42), pos),
            "Ebony feature did not place on dirt");
        helper.assertBlockPresent(BuiltInRegistries.BLOCK.get(Charm.id("ebony_log")), root);
        var leaves = BuiltInRegistries.BLOCK.get(Charm.id("ebony_leaves"));
        helper.assertTrue(BlockPos.betweenClosedStream(pos.offset(-2, 2, -2), pos.offset(2, 8, 2))
            .anyMatch(candidate -> level.getBlockState(candidate).is(leaves)), "Ebony tree has no canopy");
        helper.succeed();
    }

    @GameTest(template = "arena", timeoutTicks = 80)
    public static void copperPistonPushesARealBlock(GameTestHelper helper) {
        var pos = new BlockPos(4, 1, 4);
        var piston = BuiltInRegistries.BLOCK.get(Charm.id("copper_piston"));
        helper.setBlock(pos, piston.defaultBlockState().setValue(PistonBaseBlock.FACING, Direction.EAST));
        helper.setBlock(pos.east(), Blocks.STONE);
        helper.setBlock(pos.west(), Blocks.REDSTONE_BLOCK);
        helper.succeedWhen(() -> {
            helper.assertBlockProperty(pos, PistonBaseBlock.EXTENDED, true);
            helper.assertBlockPresent(Blocks.STONE, pos.east(2));
        });
    }

    @GameTest(template = "arena")
    public static void skeletonSpawnerDropsBonesWhenMinedInPeaceful(GameTestHelper helper) {
        assertSpawnerDrops(helper, EntityType.SKELETON, Items.BONE, 64);
    }

    @GameTest(template = "arena")
    public static void silverfishSpawnerDropsExactlyTwoStacksOfGunpowder(GameTestHelper helper) {
        assertSpawnerDrops(helper, EntityType.SILVERFISH, Items.GUNPOWDER, 128);
    }

    private static void assertSpawnerDrops(GameTestHelper helper, EntityType<?> type, Item drop, int amount) {
        var pos = new BlockPos(4, 1, 4);
        var level = helper.getLevel();
        var server = level.getServer();
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "CharmSpawnerTest"));
        var absolute = helper.absolutePos(pos);
        player.setPos(absolute.getX() + 1, absolute.getY(), absolute.getZ());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_PICKAXE));

        var previous = level.getDifficulty();
        server.setDifficulty(Difficulty.PEACEFUL, true);
        try {
            helper.setBlock(pos, Blocks.SPAWNER);
            var spawner = (SpawnerBlockEntity) level.getBlockEntity(absolute);
            spawner.setEntityId(type, level.getRandom());
            helper.assertTrue(player.gameMode.destroyBlock(absolute), "Player could not mine the spawner for " + type);
            helper.assertItemEntityCountIs(drop, pos, 2.0, amount);
        } finally {
            server.setDifficulty(previous, true);
        }
        helper.succeed();
    }

    @GameTest(template = "arena", timeoutTicks = 80)
    public static void pistonBurysAnItemInSuspiciousSand(GameTestHelper helper) {
        var piston = new BlockPos(4, 1, 4);
        var target = piston.east(2);
        helper.setBlock(target.below(), Blocks.STONE);
        helper.setBlock(target, Blocks.SAND);
        helper.setBlock(piston, Blocks.PISTON.defaultBlockState()
            .setValue(PistonBaseBlock.FACING, Direction.EAST));
        var offered = helper.spawnItem(Items.EMERALD, 5.5f, 1.3f, 4.5f);
        offered.setItem(new ItemStack(Items.EMERALD, 2));
        offered.setNoGravity(true);
        offered.setDeltaMovement(Vec3.ZERO);
        helper.setBlock(piston.west(), Blocks.REDSTONE_BLOCK);

        helper.succeedWhen(() -> {
            helper.assertBlockPresent(Blocks.SUSPICIOUS_SAND, target);
            var brushable = (BrushableBlockEntity) helper.getBlockEntity(target);
            helper.assertTrue(brushable.item.is(Items.EMERALD) && brushable.item.getCount() == 2, "Wrong buried stack");
            helper.assertTrue(offered.isRemoved(), "Piston did not consume the buried item entity");
        });
    }

    @GameTest(template = "arena")
    public static void playerPressurePlateIgnoresPigAndPowersForPlayer(GameTestHelper helper) {
        helper.setBlock(CENTER.below(), Blocks.STONE);
        helper.setBlock(CENTER, BuiltInRegistries.BLOCK.get(Charm.id("player_pressure_plate")));
        var level = helper.getLevel();
        var pos = helper.absolutePos(CENTER);
        var state = level.getBlockState(pos);
        var pig = helper.spawn(EntityType.PIG, CENTER);
        state.entityInside(level, pos, pig);
        helper.assertRedstoneSignal(CENTER, Direction.UP, strength -> strength == 0, () -> "Pig powered the player plate");

        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "CharmPlateTest"));
        player.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        level.addNewPlayer(player);
        try {
            state.entityInside(level, pos, player);
            helper.assertRedstoneSignal(CENTER, Direction.UP, strength -> strength == 15, () -> "Player did not power the plate");
        } finally {
            level.removePlayerImmediately(player, Entity.RemovalReason.DISCARDED);
        }
        helper.succeed();
    }

    @GameTest(template = "arena", batch = "campfireRegeneration", timeoutTicks = 320)
    public static void litCampfireGrantsRegenerationToNearbyPlayer(GameTestHelper helper) {
        var fire = new BlockPos(4, 1, 4);
        helper.setBlock(fire.below(), Blocks.STONE);
        helper.setBlock(fire, Blocks.CAMPFIRE);
        var level = helper.getLevel();
        var playerPosition = helper.absolutePos(fire.east());
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "CharmFireTest"));
        player.setPos(playerPosition.getX() + 0.5, playerPosition.getY(), playerPosition.getZ() + 0.5);
        player.setNoGravity(true);
        var server = level.getServer();
        var previousDifficulty = server.getWorldData().getDifficulty();
        server.setDifficulty(Difficulty.PEACEFUL, true);
        level.addNewPlayer(player);
        helper.runAfterDelay(260, () -> {
            if (!player.isRemoved()) {
                level.removePlayerImmediately(player, Entity.RemovalReason.DISCARDED);
                server.setDifficulty(previousDifficulty, true);
                helper.fail("Lit campfire did not grant Regeneration");
            }
        });
        helper.succeedWhen(() -> {
            helper.assertTrue(player.hasEffect(MobEffects.REGENERATION),
                "Waiting for campfire Regeneration");
            level.removePlayerImmediately(player, Entity.RemovalReason.DISCARDED);
            server.setDifficulty(previousDifficulty, true);
        });
    }

    @GameTest(template = "arena", timeoutTicks = 240)
    public static void regenerationBeaconHealsNearbyAnimals(GameTestHelper helper) {
        var beaconPos = new BlockPos(4, 4, 4);
        for (int layer = 1; layer <= 4; layer++) {
            for (int x = -layer; x <= layer; x++) {
                for (int z = -layer; z <= layer; z++) {
                    helper.setBlock(beaconPos.offset(x, -layer, z), Blocks.IRON_BLOCK);
                }
            }
        }
        helper.setBlock(beaconPos, Blocks.BEACON);
        var level = helper.getLevel();
        var beacon = (BeaconBlockEntity) helper.getBlockEntity(beaconPos);
        var settings = beacon.saveWithoutMetadata(level.registryAccess());
        settings.putString("primary_effect", "minecraft:speed");
        settings.putString("secondary_effect", "minecraft:regeneration");
        beacon.loadWithComponents(settings, level.registryAccess());
        var cow = helper.spawnWithNoFreeWill(EntityType.COW, beaconPos.east(3));
        cow.setHealth(6.0f);
        helper.succeedWhen(() -> {
            helper.assertTrue(cow.hasEffect(MobEffects.REGENERATION),
                "Animal did not receive Regeneration from the beacon");
            helper.assertTrue(cow.getHealth() > 6.0f, "Regeneration did not heal the animal");
        });
    }

    @GameTest(template = "arena")
    public static void cryingObsidianFrameLightsAsNetherPortal(GameTestHelper helper) {
        var bottom = new BlockPos(3, 1, 4);
        for (int x = 0; x < 4; x++) {
            for (int y = 0; y < 5; y++) {
                if (x == 0 || x == 3 || y == 0 || y == 4) {
                    helper.setBlock(bottom.offset(x, y, 0), Blocks.CRYING_OBSIDIAN);
                }
            }
        }

        var level = helper.getLevel();
        var support = helper.absolutePos(bottom.east());
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "CharmPortalTest"));
        player.setPos(support.getX(), support.getY(), support.getZ() - 2);
        var lighter = new ItemStack(Items.FLINT_AND_STEEL);
        player.setItemInHand(InteractionHand.MAIN_HAND, lighter);
        player.gameMode.useItemOn(player, level, lighter, InteractionHand.MAIN_HAND,
            new BlockHitResult(Vec3.atCenterOf(support), Direction.UP, support, false));
        helper.assertBlockPresent(Blocks.NETHER_PORTAL, bottom.east().above());
        helper.assertBlockPresent(Blocks.NETHER_PORTAL, bottom.east(2).above(3));
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void hoeHarvestsMatureWheatAndReplantsIt(GameTestHelper helper) {
        helper.setBlock(CENTER.below(), Blocks.FARMLAND);
        var wheat = Blocks.WHEAT.defaultBlockState();
        helper.setBlock(CENTER, wheat.setValue(CropBlock.AGE, 7));
        var level = helper.getLevel();
        var pos = helper.absolutePos(CENTER);
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "CharmHarvestTest"));
        player.setPos(pos.getX(), pos.getY(), pos.getZ() - 1);
        var hoe = new ItemStack(Items.IRON_HOE);
        player.setItemInHand(InteractionHand.MAIN_HAND, hoe);
        var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);

        player.gameMode.useItemOn(player, level, hoe, InteractionHand.MAIN_HAND, hit);
        helper.assertBlockPresent(Blocks.WHEAT, CENTER);
        helper.assertBlockProperty(CENTER, CropBlock.AGE, 0);
        helper.assertItemEntityCountIs(Items.WHEAT, CENTER, 2.0, 1);
        helper.assertTrue(hoe.getDamageValue() == 1, "Harvesting mature wheat did not cost durability");
        player.gameMode.useItemOn(player, level, hoe, InteractionHand.MAIN_HAND, hit);
        helper.assertTrue(hoe.getDamageValue() == 1, "An immature crop used durability");
        helper.assertItemEntityCountIs(Items.WHEAT, CENTER, 2.0, 1);
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void waypointReadsBannerOnLodestone(GameTestHelper helper) {
        var lodestone = new BlockPos(4, 1, 4);
        helper.setBlock(lodestone, Blocks.LODESTONE);
        helper.setBlock(lodestone.above(), Blocks.RED_BANNER);
        var feature = Resolve.feature(Waypoints.class);
        var level = helper.getLevel();
        var pos = helper.absolutePos(lodestone);
        helper.succeedWhen(() -> {
            var data = feature.handlers.closestWaypoint(level, pos.east(2));
            helper.assertTrue(data.isPresent(), "Lodestone did not produce a waypoint");
            helper.assertTrue(data.get().pos().equals(pos) && data.get().color() == DyeColor.RED,
                "The waypoint did not use the lodestone and its red banner");
        });
    }

    @GameTest(template = "arena")
    public static void dungeonGeneratorUsesDeepslateBelowZero(GameTestHelper helper) {
        var origin = new BlockPos(4, 3, 4);
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                for (int y = -2; y <= 4; y++) {
                    helper.setBlock(origin.offset(x, y, z), Blocks.STONE);
                }
            }
        }
        var shapeSeed = RandomSource.create(42);
        int radiusX = shapeSeed.nextInt(2) + 2;
        helper.setBlock(origin.west(radiusX + 1), Blocks.AIR);
        helper.setBlock(origin.west(radiusX + 1).above(), Blocks.AIR);
        var level = helper.getLevel();
        var pos = helper.absolutePos(origin);
        helper.assertTrue(pos.getY() < 0, "Test dungeon must be below deepslate level");
        var room = Feature.MONSTER_ROOM;
        helper.assertTrue(room.place(NoneFeatureConfiguration.INSTANCE,
            level, level.getChunkSource().getGenerator(), RandomSource.create(42), pos),
            "Vanilla dungeon generator could not place the room");
        helper.assertBlockPresent(Blocks.SPAWNER, origin);
        var floor = level.getBlockState(pos.below());
        helper.assertTrue(floor.is(Blocks.COBBLED_DEEPSLATE) || floor.is(Blocks.CRACKED_DEEPSLATE_BRICKS)
            || floor.is(Blocks.DEEPSLATE_BRICKS), "Dungeon floor did not use deepslate: " + floor);
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void woodcutterIsLumberjackJobSiteAndTradesLoad(GameTestHelper helper) {
        var woodcutter = BuiltInRegistries.BLOCK.get(Charm.id("woodcutter"));
        var profession = BuiltInRegistries.VILLAGER_PROFESSION.get(Charm.id("lumberjack"));
        helper.setBlock(CENTER, woodcutter);
        var jobSite = PoiTypes.forState(woodcutter.defaultBlockState());
        helper.assertTrue(jobSite.isPresent() && profession.heldJobSite().test(jobSite.get()),
            "Lumberjacks did not recognize the placed woodcutter as their job site");
        var villager = helper.spawn(EntityType.VILLAGER, CENTER.east());
        villager.setVillagerData(villager.getVillagerData().setProfession(profession));
        var offers = villager.getOffers();
        helper.assertTrue(!offers.isEmpty(), "Lumberjack did not generate trading offers");
        helper.assertTrue(offers.stream().allMatch(offer -> !offer.getResult().isEmpty()), "Lumberjack generated an empty trade result");
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void amethystSelectsRegisteredNoteBlockInstrument(GameTestHelper helper) {
        helper.setBlock(CENTER.below(), Blocks.AMETHYST_BLOCK);
        var level = helper.getLevel();
        var support = helper.absolutePos(CENTER.below());
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "CharmNoteTest"));
        player.setPos(support.getX(), support.getY(), support.getZ() - 3);
        var note = new ItemStack(Items.NOTE_BLOCK);
        player.setItemInHand(InteractionHand.MAIN_HAND, note);
        player.gameMode.useItemOn(player, level, note, InteractionHand.MAIN_HAND,
            new BlockHitResult(Vec3.atCenterOf(support), Direction.UP, support, false));
        helper.assertBlockPresent(Blocks.NOTE_BLOCK, CENTER);
        var instrument = level.getBlockState(support.above()).getValue(NoteBlock.INSTRUMENT);
        helper.assertTrue(instrument.getSerializedName().equals("charm_amethyst"), "Amethyst picked " + instrument);
        helper.assertTrue(instrument.getSoundEvent().unwrapKey().isPresent(), "Amethyst note did not acquire a registered sound");
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void pollinatedMoobloomGivesOneBowlOfStew(GameTestHelper helper) {
        var type = BuiltInRegistries.ENTITY_TYPE.get(Charm.id("moobloom"));
        var cow = (Moobloom) helper.spawn(type, CENTER);
        var level = helper.getLevel();
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "CharmMoobloomTest"));
        var bowl = new ItemStack(Items.BOWL);
        player.setItemInHand(InteractionHand.MAIN_HAND, bowl);

        cow.mobInteract(player, InteractionHand.MAIN_HAND);
        helper.assertTrue(player.getMainHandItem().is(Items.BOWL), "Unpollinated Moobloom gave stew");
        cow.pollinate();
        helper.assertTrue(cow.isPollinated(), "Pollination did not apply to the Moobloom");
        cow.mobInteract(player, InteractionHand.MAIN_HAND);
        var stew = player.getMainHandItem();
        helper.assertTrue(stew.is(Items.SUSPICIOUS_STEW) || stew.is(Items.MUSHROOM_STEW), "Pollinated Moobloom did not fill the bowl");
        helper.assertFalse(cow.isPollinated(), "Milking did not clear pollination");
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void featherFallingProtectsFarmlandFromHardLanding(GameTestHelper helper) {
        helper.setBlock(CENTER, Blocks.FARMLAND);
        var level = helper.getLevel();
        var pos = helper.absolutePos(CENTER);
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "CharmFarmlandTest"));
        player.setPos(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5);
        var boots = new ItemStack(Items.LEATHER_BOOTS);
        boots.enchant(level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.FEATHER_FALLING), 1);
        player.setItemSlot(EquipmentSlot.FEET, boots);
        Blocks.FARMLAND.fallOn(level, level.getBlockState(pos), pos, player, 10.0f);
        helper.assertBlockPresent(Blocks.FARMLAND, CENTER);

        player.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
        Blocks.FARMLAND.fallOn(level, level.getBlockState(pos), pos, player, 10.0f);
        helper.assertBlockPresent(Blocks.DIRT, CENTER);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void glowstoneAndAllCoralLanternColorsEmitFullLight(GameTestHelper helper) {
        var ids = BuiltInRegistries.BLOCK.keySet().stream()
            .filter(id -> id.getNamespace().equals(Charm.ID) && id.getPath().endsWith("_sea_lantern"))
            .toList();
        helper.assertTrue(ids.size() == 5, "Expected five coral sea lanterns, found " + ids);
        var blocks = new ArrayList<>(ids);
        blocks.add(Charm.id("smooth_glowstone"));
        var level = helper.getLevel();
        var pos = helper.absolutePos(CENTER);
        for (var id : blocks) {
            helper.setBlock(CENTER, BuiltInRegistries.BLOCK.get(id));
            helper.assertTrue(level.getBlockState(pos).getLightEmission(level, pos) == 15, id + " did not emit full light");
        }
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void storageBlocksDissolveOnlyInTheirRespectiveFluids(GameTestHelper helper) {
        var sugar = BuiltInRegistries.BLOCK.get(Charm.id("sugar_block"));
        var powder = BuiltInRegistries.BLOCK.get(Charm.id("gunpowder_block"));
        helper.setBlock(CENTER.below(), Blocks.STONE);
        helper.setBlock(CENTER.east(3).below(), Blocks.STONE);
        helper.setBlock(CENTER, sugar);
        helper.setBlock(CENTER.east(3), powder);

        helper.setBlock(CENTER.east(), Blocks.LAVA);
        helper.setBlock(CENTER.east(3).south(), Blocks.WATER);
        helper.assertBlockPresent(sugar, CENTER);
        helper.assertBlockPresent(powder, CENTER.east(3));

        helper.setBlock(CENTER.east(), Blocks.WATER);
        helper.setBlock(CENTER.east(3).south(), Blocks.LAVA);
        helper.assertBlockPresent(Blocks.AIR, CENTER);
        helper.assertBlockPresent(Blocks.AIR, CENTER.east(3));
        helper.succeed();
    }
}
