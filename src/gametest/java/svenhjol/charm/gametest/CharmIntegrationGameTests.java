package svenhjol.charm.gametest;

import net.minecraft.world.entity.EntityTypes;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.MinecartChest;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.structures.MineshaftPieces.MineShaftCorridor;
import net.minecraft.world.level.levelgen.structure.structures.MineshaftPieces.MineShaftRoom;
import net.minecraft.world.level.levelgen.structure.structures.MineshaftStructure;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import svenhjol.charm.Charm;
import svenhjol.charm.feature.pigs_find_mushrooms.common.FindMushroomGoal;


public final class CharmIntegrationGameTests {
    private CharmIntegrationGameTests() {}

    public static void mineshaftRoomDecoratesNormalVariantButLeavesMesaUntouched(GameTestHelper helper) {
        var level = helper.getLevel();
        var origin = helper.absolutePos(BlockPos.ZERO).atY(80);
        var room = new MineShaftRoom(0, RandomSource.create(112), origin.getX(), origin.getZ(), MineshaftStructure.Type.NORMAL);
        room.move(0, origin.getY() - room.getBoundingBox().minY(), 0);
        var box = room.getBoundingBox();
        var floor = new BlockPos(box.minX(), box.minY(), box.minZ());
        var farFloor = new BlockPos(box.maxX(), box.minY(), box.maxZ());
        for (var pos : BlockPos.betweenClosed(floor, farFloor)) {
            level.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
            level.setBlockAndUpdate(pos.atY(box.maxY() + 1), Blocks.STONE.defaultBlockState());
        }

        helper.runAfterDelay(30, () -> {
            for (var type : MineshaftStructure.Type.values()) {
                var piece = new MineShaftRoom(0, RandomSource.create(112), origin.getX(), origin.getZ(), type);
                piece.move(0, origin.getY() - piece.getBoundingBox().minY(), 0);
                piece.postProcess(level, level.structureManager(), level.getChunkSource().getGenerator(),
                    RandomSource.create(492), box, ChunkPos.containing(floor), floor);
                long decorations = BlockPos.betweenClosedStream(floor.above(), farFloor.above())
                    .filter(pos -> !level.getBlockState(pos).isAir()).count();
                if (type == MineshaftStructure.Type.NORMAL) {
                    helper.assertTrue(decorations > 0, "Normal mineshaft room has no Charm decoration");
                    helper.assertTrue(decorations < (long) box.getXSpan() * box.getZSpan(),
                        "Mineshaft decoration blocked the entire room");
                } else {
                    helper.assertTrue(decorations == 0, "Mesa mineshaft was decorated");
                }
            }
            for (var pos : BlockPos.betweenClosed(floor.above(), farFloor.above())) {
                level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                level.setBlockAndUpdate(pos.above(), Blocks.AIR.defaultBlockState());
            }
            var chunkSlice = new BoundingBox(box.maxX() - 3, box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ());
            var mineshafts = svenhjol.charm.charmony.Resolve.feature(
                svenhjol.charm.feature.mineshaft_improvements.MineshaftImprovements.class);
            mineshafts.handlers.decorateRoom(room, level, RandomSource.create(492), chunkSlice);
            var decorated = BlockPos.betweenClosedStream(floor.above(), farFloor.above())
                .filter(pos -> !level.getBlockState(pos).isAir()).map(BlockPos::immutable).toList();
            helper.assertFalse(decorated.isEmpty(), "Mineshaft room slice had no decoration");
            helper.assertTrue(decorated.stream().allMatch(chunkSlice::isInside),
                "Mineshaft room decorated blocks outside the current chunk slice");
            helper.succeed();
        });
    }

    public static void mineshaftCorridorPlacesLoadedChestCartOnRails(GameTestHelper helper) {
        var level = helper.getLevel();
        var origin = helper.absolutePos(new BlockPos(3, 2, 3));
        var end = origin.offset(2, 2, 9);
        var box = BoundingBox.fromCorners(origin, end);
        var corridor = new MineShaftCorridor(0, RandomSource.create(112), box, Direction.SOUTH,
            MineshaftStructure.Type.NORMAL);
        var cartPos = origin.east();

        for (int seed = 0; seed < 128; seed++) {
            for (var pos : BlockPos.betweenClosed(origin.below(), end.above())) {
                var state = pos.getY() == origin.getY() - 1 || pos.getY() == end.getY() + 1
                    ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState();
                level.setBlockAndUpdate(pos, state);
            }
            corridor.postProcess(level, level.structureManager(), level.getChunkSource().getGenerator(),
                RandomSource.create(seed), box, ChunkPos.containing(origin), origin);
            var searchArea = new AABB(Vec3.atLowerCornerOf(origin), Vec3.atLowerCornerOf(end.offset(1, 1, 1)));
            var carts = level.getEntitiesOfClass(AbstractMinecart.class, searchArea);
            for (var cart : carts) {
                if (cart.blockPosition().equals(cartPos)) {
                    helper.assertTrue(level.getBlockState(cartPos).is(Blocks.RAIL),
                        "Charm spawned a minecart without a rail at " + cartPos);
                    if (cart instanceof MinecartChest chest) {
                        helper.assertTrue(chest.getLootTable() != null, "Charm chest cart had no loot table");
                        boolean hasLoot = false;
                        for (int slot = 0; slot < chest.getContainerSize(); slot++) {
                            hasLoot |= !chest.getItem(slot).isEmpty();
                        }
                        helper.assertTrue(hasLoot, "Charm chest cart generated no loot when opened");
                        helper.succeed();
                        return;
                    }
                }
                cart.discard();
            }
        }
        helper.fail("No Charm chest cart spawned at the entrance of the corridor");
    }

    public static void spawnedVillagerIsTemptedByEmeraldBlockButNotDirt(GameTestHelper helper) {
        var villager = helper.spawn(EntityTypes.VILLAGER, new BlockPos(4, 1, 4));
        var goals = villager.goalSelector.getAvailableGoals().stream()
            .map(WrappedGoal::getGoal).filter(TemptGoal.class::isInstance).map(TemptGoal.class::cast).toList();
        helper.assertTrue(goals.size() == 1, "Villager did not receive exactly one temptation goal");

        var level = helper.getLevel();
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "CharmTemptTest"));
        player.setPos(villager.getX() + 2, villager.getY(), villager.getZ());
        level.addNewPlayer(player);
        try {
            var goal = goals.get(0);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIRT));
            helper.assertFalse(goal.canUse(), "Dirt attracted the villager");
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.EMERALD_BLOCK));
            helper.assertTrue(goal.canUse(), "Emerald block did not attract the villager");
        } finally {
            level.removePlayerImmediately(player, Entity.RemovalReason.DISCARDED);
        }
        helper.succeed();
    }

    public static void piglinPointsWhileDirectionMemoryIsPresent(GameTestHelper helper) {
        var piglin = helper.spawn(EntityTypes.PIGLIN, new BlockPos(4, 1, 4));
        var feature = svenhjol.charm.charmony.Resolve.feature(svenhjol.charm.feature.piglin_pointing.PiglinPointing.class);
        var memory = feature.registers.pointingAtTarget.get();
        var destination = piglin.blockPosition().east(20);
        piglin.getBrain().setMemoryWithExpiry(memory, destination, 100L);
        helper.assertTrue(piglin.getBrain().getMemory(memory).orElseThrow().equals(destination),
            "Piglin did not retain the direction memory");

        helper.runAfterDelay(5, () -> {
            helper.assertTrue(feature.handlers.isPointing(piglin), "Piglin did not publish its pointing state");
            piglin.getBrain().eraseMemory(memory);
            helper.runAfterDelay(5, () -> {
                helper.assertFalse(feature.handlers.isPointing(piglin), "Piglin kept pointing after the memory was erased");
                helper.succeed();
            });
        });
    }

    public static void pigDigsOneMushroomFromMycelium(GameTestHelper helper) {
        var ground = new BlockPos(4, 1, 4);
        helper.setBlock(ground, Blocks.MYCELIUM);
        var pig = helper.spawn(EntityTypes.PIG, ground.above());
        pig.setNoAi(true);
        var registered = pig.goalSelector.getAvailableGoals().stream()
            .map(WrappedGoal::getGoal).filter(FindMushroomGoal.class::isInstance)
            .map(FindMushroomGoal.class::cast).toList();
        helper.assertTrue(registered.size() == 1, "Pig did not receive exactly one mushroom goal");
        var goal = registered.get(0);
        var chance = svenhjol.charm.charmony.Resolve.feature(svenhjol.charm.feature.pigs_find_mushrooms.PigsFindMushrooms.class).findChance();
        long seed = 0;
        while (RandomSource.create(seed).nextInt(chance) != 0) {
            seed++;
        }
        pig.getRandom().setSeed(seed);
        helper.assertTrue(goal.canUse(), "Pig did not start digging on mycelium");
        goal.start();
        helper.onEachTick(() -> {
            if (goal.canContinueToUse()) {
                var level = helper.getLevel();
                var rule = GameRules.MOB_GRIEFING;
                boolean previous = level.getGameRules().get(rule);
                level.getGameRules().set(rule, false, level.getServer());
                try {
                    goal.tick();
                } finally {
                    level.getGameRules().set(rule, previous, level.getServer());
                }
            }
        });
        helper.runAfterDelay(30, () -> {
            var level = helper.getLevel();
            var pos = helper.absolutePos(ground);
            var drops = level.getEntities(EntityTypes.ITEM, new net.minecraft.world.phys.AABB(pos).inflate(3),
                entity -> entity.getItem().is(Items.RED_MUSHROOM) || entity.getItem().is(Items.BROWN_MUSHROOM));
            int mushrooms = drops.stream().mapToInt(entity -> entity.getItem().getCount()).sum();
            helper.assertTrue(mushrooms == 1, "One dig produced " + mushrooms + " mushrooms");
            goal.stop();
            helper.succeed();
        });
    }

    public static void collectionMovesMinedDropsDirectlyIntoInventory(GameTestHelper helper) {
        var local = new BlockPos(4, 1, 4);
        helper.setBlock(local, Blocks.STONE);
        var level = helper.getLevel();
        var pos = helper.absolutePos(local);
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "CharmCollectTest"));
        player.setPos(pos.getX() + 2.5, pos.getY(), pos.getZ() + 0.5);
        var pickaxe = new ItemStack(Items.IRON_PICKAXE);
        pickaxe.enchant(level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENCHANTMENT, Charm.id("collection"))), 1);
        player.setItemInHand(InteractionHand.MAIN_HAND, pickaxe);
        level.addNewPlayer(player);
        try {
            player.doTick();
            helper.assertTrue(player.gameMode.destroyBlock(pos), "Player could not mine the test block");
            helper.assertTrue(player.getInventory().countItem(Items.COBBLESTONE) == 1, "Collection did not deliver the mined block");
            helper.assertItemEntityNotPresent(Items.COBBLESTONE, local, 2);
        } finally {
            level.removePlayerImmediately(player, Entity.RemovalReason.DISCARDED);
        }
        helper.succeed();
    }

    public static void aerialAffinityRestoresMiningSpeedWhileAirborne(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "CharmAerialTest"));
        var stone = Blocks.STONE.defaultBlockState();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_PICKAXE));
        player.setOnGround(true);
        var grounded = player.getDestroySpeed(stone);
        player.setOnGround(false);
        var airborne = player.getDestroySpeed(stone);
        helper.assertTrue(airborne < grounded, "Unenchanted player did not get the airborne mining penalty");

        var boots = new ItemStack(Items.LEATHER_BOOTS);
        boots.enchant(level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENCHANTMENT, Charm.id("aerial_affinity"))), 1);
        player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, boots);
        player.doTick();
        player.setOnGround(false);
        helper.assertTrue(Math.abs(player.getDestroySpeed(stone) - grounded) < 0.01f,
            "Aerial Affinity did not restore airborne mining speed");
        helper.succeed();
    }

    public static void coralSquidBucketPreservesNameAndVariant(GameTestHelper helper) {
        var local = new BlockPos(4, 1, 4);
        helper.setBlock(local.below(), Blocks.STONE);
        var level = helper.getLevel();
        var pos = helper.absolutePos(local);
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "CharmSquidTest"));
        var type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(Charm.id("coral_squid"));
        var squid = (svenhjol.charm.feature.coral_squids.common.CoralSquid) helper.spawn(type, local);
        var name = net.minecraft.network.chat.Component.literal("GameTest Coral Squid");
        squid.setCustomName(name);
        squid.setVariant(svenhjol.charm.feature.coral_squids.common.Variant.values()[2]);
        var variant = squid.getVariant();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
        squid.interact(player, InteractionHand.MAIN_HAND, Vec3.ZERO);
        helper.assertTrue(squid.isRemoved(), "Coral squid was not captured");
        var filled = player.getMainHandItem();
        helper.assertTrue(filled.getItem() instanceof net.minecraft.world.item.BucketItem && !filled.is(Items.WATER_BUCKET),
            "Capturing the squid did not give a filled mob bucket");

        player.snapTo(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 0, 90);
        player.gameMode.useItem(player, level, filled, InteractionHand.MAIN_HAND);
        helper.assertTrue(player.getMainHandItem().is(Items.BUCKET), "Player did not get the empty squid bucket");
        helper.assertBlockPresent(Blocks.WATER, local);
        var released = level.getEntities(type, new net.minecraft.world.phys.AABB(pos).inflate(2), entity -> entity.isAlive());
        helper.assertTrue(released.size() == 1, "Bucket did not release a living coral squid");
        var restored = (svenhjol.charm.feature.coral_squids.common.CoralSquid) released.get(0);
        helper.assertTrue(name.equals(restored.getCustomName()) && restored.getVariant() == variant,
            "Released squid lost its name or color");
        helper.assertTrue(restored.requiresCustomPersistence(), "Released squid could naturally despawn");
        helper.succeed();
    }

    public static void naturalSpawnListsIncludeEachMobExactlyOnce(GameTestHelper helper) {
        var biomes = helper.getLevel().registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BIOME);
        var squid = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(Charm.id("coral_squid"));
        var moobloom = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(Charm.id("moobloom"));
        assertNaturalSpawn(helper, biomes.getOrThrow(net.minecraft.world.level.biome.Biomes.WARM_OCEAN).value(), squid, 50, 2, 4);
        assertNaturalSpawn(helper, biomes.getOrThrow(net.minecraft.world.level.biome.Biomes.FLOWER_FOREST).value(), moobloom, 30, 1, 3);
        assertNaturalSpawn(helper, biomes.getOrThrow(net.minecraft.world.level.biome.Biomes.CHERRY_GROVE).value(), moobloom, 5, 1, 1);
        assertNaturalSpawn(helper, biomes.getOrThrow(net.minecraft.world.level.biome.Biomes.SUNFLOWER_PLAINS).value(), moobloom, 10, 1, 2);
        var desert = biomes.getOrThrow(net.minecraft.world.level.biome.Biomes.DESERT).value();
        for (var type : java.util.List.of(squid, moobloom)) {
            helper.assertFalse(desert.getAttributes().applyModifier(net.minecraft.world.attribute.EnvironmentAttributes.NATURAL_MOB_SPAWNS, net.minecraft.world.level.biome.MobSpawnSettings.EMPTY).getMobsToSpawn(type.getCategory()).unwrap().stream()
                .anyMatch(spawn -> spawn.value().type() == type), "Unexpected " + type + " spawn in a desert");
        }
        helper.succeed();
    }

    private static void assertNaturalSpawn(GameTestHelper helper, net.minecraft.world.level.biome.Biome biome,
                                           EntityType<?> type, int weight, int minimum, int maximum) {
        var matches = biome.getAttributes().applyModifier(net.minecraft.world.attribute.EnvironmentAttributes.NATURAL_MOB_SPAWNS, net.minecraft.world.level.biome.MobSpawnSettings.EMPTY).getMobsToSpawn(type.getCategory()).unwrap().stream()
            .filter(spawn -> spawn.value().type() == type).toList();
        helper.assertTrue(matches.size() == 1, "Expected one entry for " + type + " but got " + matches.size());
        var spawn = matches.get(0);
        helper.assertTrue(spawn.weight() == weight && spawn.value().count().minInclusive() == minimum && spawn.value().count().maxInclusive() == maximum,
            "Incorrect spawn weight or group size for " + type);
    }

    public static void beehiveWorksAsBeekeeperJobSiteAndCreatesTrades(GameTestHelper helper) {
        var site = new BlockPos(4, 1, 4);
        helper.setBlock(site, Blocks.BEEHIVE);
        var profession = net.minecraft.core.registries.BuiltInRegistries.VILLAGER_PROFESSION.get(Charm.id("beekeeper")).orElseThrow();
        var poi = net.minecraft.world.entity.ai.village.poi.PoiTypes.forState(helper.getBlockState(site));
        helper.assertTrue(poi.isPresent() && profession.value().heldJobSite().test(poi.get()), "Beehive was not recognized as a beekeeper job site");
        var villager = helper.spawn(EntityTypes.VILLAGER, site.east());
        villager.setVillagerData(villager.getVillagerData().withProfession(profession));
        helper.assertTrue(villager.getOffers().stream().anyMatch(offer -> offer.getResult().is(Items.GLASS_BOTTLE)),
            "Beekeeper did not offer glass bottles");
        helper.succeed();
    }

    public static void raidHornStopsActiveRaidAndUsesOneDurability(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(new BlockPos(4, 1, 4));
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "CharmHornTest"));
        player.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        var stack = new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(Charm.id("raid_horn")));
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        var raid = level.getRaids().createOrExtendRaid(player, pos);
        helper.assertTrue(raid != null, "Vanilla did not create the test raid");
        try {
            helper.assertTrue(level.getRaidAt(pos) == raid && level.isRaided(pos), "Test raid was not active");
            var result = player.gameMode.useItem(player, level, stack, InteractionHand.MAIN_HAND);
            helper.assertTrue(result.consumesAction() && player.isUsingItem(), "Player did not start playing the raid horn");
            helper.assertTrue(raid.isStopped() && !level.isRaided(pos), "The horn did not stop the vanilla raid");
            helper.assertTrue(stack.getDamageValue() == 1, "Raid horn did not spend exactly one durability");
            helper.assertTrue(player.getCooldowns().isOnCooldown(stack), "Raid horn did not enter cooldown");
        } finally {
            raid.stop();
        }
        helper.succeed();
    }

    public static void parrotStaysMountedUntilThePlayerCrouches(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(new BlockPos(4, 1, 4));
        class ParrotPlayer extends net.neoforged.neoforge.common.util.FakePlayer {
            ParrotPlayer() {
                super(level, new GameProfile(UUID.randomUUID(), "CharmParrotTest"));
            }

            void tryVanillaDismount() {
                removeEntitiesOnShoulder();
            }
        }
        var player = new ParrotPlayer();
        player.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        player.setOnGround(true);
        var parrot = new net.minecraft.nbt.CompoundTag();
        parrot.putString("id", "minecraft:parrot");
        helper.assertTrue(player.setEntityOnShoulder(parrot), "Could not mount the test parrot");

        helper.runAfterDelay(21, () -> {
            player.tryVanillaDismount();
            helper.assertFalse(player.getShoulderEntityLeft().isEmpty(), "Vanilla dismount displaced the mounted parrot");
            player.setShiftKeyDown(true);
            helper.succeedWhen(() -> {
                svenhjol.charm.charmony.event.PlayerTickEvent.INSTANCE.invoke(player);
                helper.assertTrue(player.getShoulderEntityLeft().isEmpty(), "Crouching did not dismount the parrot");
                helper.assertEntityPresent(EntityTypes.PARROT, new BlockPos(4, 1, 4), 2);
            });
        });
    }

    public static void anvilUsesCharmRepairMaterials(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "CharmRepairTest"));
        var menu = new net.minecraft.world.inventory.AnvilMenu(1, player.getInventory());
        var trident = damaged(Items.TRIDENT);
        menu.getSlot(0).set(trident);
        menu.getSlot(1).set(new ItemStack(Items.PRISMARINE_SHARD));
        assertRepairs(helper, menu, trident);

        var sword = damaged(Items.NETHERITE_SWORD);
        menu.getSlot(0).set(sword);
        menu.getSlot(1).set(new ItemStack(Items.NETHERITE_SCRAP));
        assertRepairs(helper, menu, sword);

        var rule = GameRules.SPAWN_PHANTOMS;
        boolean previous = level.getGameRules().get(rule);
        try {
            var elytra = damaged(Items.ELYTRA);
            level.getGameRules().set(rule, true, level.getServer());
            menu.getSlot(0).set(elytra);
            menu.getSlot(1).set(new ItemStack(Items.LEATHER));
            helper.assertTrue(menu.getSlot(2).getItem().isEmpty(), "Leather repaired Elytra with insomnia enabled");
            level.getGameRules().set(rule, false, level.getServer());
            menu.getSlot(1).set(new ItemStack(Items.LEATHER));
            assertRepairs(helper, menu, elytra);
        } finally {
            level.getGameRules().set(rule, previous, level.getServer());
        }
        helper.succeed();
    }

    private static ItemStack damaged(net.minecraft.world.item.Item item) {
        var stack = new ItemStack(item);
        stack.setDamageValue(100);
        return stack;
    }

    private static void assertRepairs(GameTestHelper helper, net.minecraft.world.inventory.AnvilMenu menu, ItemStack original) {
        var repaired = menu.getSlot(2).getItem();
        helper.assertTrue(repaired.is(original.getItem()) && repaired.getDamageValue() < original.getDamageValue(),
            "Charm repair failed for " + original);
    }

    public static void armorEnchantmentCanBeAppliedToHorseArmor(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "CharmArmorTest"));
        var menu = new net.minecraft.world.inventory.AnvilMenu(1, player.getInventory());
        var armor = new ItemStack(Items.DIAMOND_HORSE_ARMOR);
        var protection = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(net.minecraft.world.item.enchantment.Enchantments.PROTECTION);
        var book = net.minecraft.world.item.enchantment.EnchantmentHelper.createBook(new net.minecraft.world.item.enchantment.EnchantmentInstance(protection, 1));
        menu.getSlot(0).set(armor);
        menu.getSlot(1).set(book);
        var output = menu.getSlot(2).getItem();
        helper.assertTrue(output.is(Items.DIAMOND_HORSE_ARMOR) && net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(protection, output) == 1,
            "The anvil did not apply Protection to horse armor");
        helper.succeed();
    }

    public static void shulkerAcceptsItemsFromCursorAndReleasesThem(GameTestHelper helper) {
        var player = FakePlayerFactory.get(helper.getLevel(), new GameProfile(UUID.randomUUID(), "CharmShulkerTest"));
        var menu = player.inventoryMenu;
        var slot = menu.getSlot(9);
        var box = new ItemStack(Items.SHULKER_BOX);
        slot.set(box);
        menu.setCarried(new ItemStack(Items.DIAMOND, 5));
        menu.clicked(9, 1, net.minecraft.world.inventory.ContainerInput.PICKUP, player);
        helper.assertTrue(menu.getCarried().isEmpty() && slot.getItem().is(Items.SHULKER_BOX),
            "Right-click did not transfer diamonds into the shulker");
        var pos = new BlockPos(4, 1, 4);
        var level = helper.getLevel();
        helper.setBlock(pos, Blocks.SHULKER_BOX);
        var absolute = helper.absolutePos(pos);
        Blocks.SHULKER_BOX.setPlacedBy(level, absolute, level.getBlockState(absolute), player, box);
        var entity = helper.getBlockEntity(pos, net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity.class);
        entity.applyComponentsFromItemStack(box);
        helper.assertTrue(entity.getItem(0).is(Items.DIAMOND) && entity.getItem(0).getCount() == 5,
            "The shulker did not persist the inserted diamonds");

        menu.setCarried(box);
        slot.set(ItemStack.EMPTY);
        menu.clicked(9, 1, net.minecraft.world.inventory.ContainerInput.PICKUP, player);
        helper.assertTrue(slot.getItem().is(Items.DIAMOND) && slot.getItem().getCount() == 5
            && menu.getCarried().is(Items.SHULKER_BOX), "Right-click did not retrieve the diamonds");
        helper.succeed();
    }
}
