package svenhjol.charm.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.JsonOps;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.FileToIdConverter;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.BrewingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootTable;
import svenhjol.charm.feature.firing.common.FiringRecipe;
import svenhjol.charm.feature.woodcutting.common.WoodcuttingRecipe;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import svenhjol.charm.Charm;

@EventBusSubscriber(modid = Charm.ID)
public final class CharmGameTests {
    private CharmGameTests() {
    }

    @SubscribeEvent
    public static void registerGameTests(RegisterGameTestsEvent event) {
        if (!Boolean.getBoolean("charm.runGameTests")) {
            return;
        }
        var environment = event.registerEnvironment(Charm.id("mechanics"), new TestEnvironmentDefinition.AllOf());
        register(event, environment, "registers_content_and_loads_data_packs", CharmGameTests::registersContentAndLoadsDataPacks);
        register(event, environment, "all_items_and_blocks_load", CharmGameTests::allItemsAndBlocksLoad);
        register(event, environment, "all_loaded_crafting_recipes_and_packaged_loot", CharmGameTests::allLoadedCraftingRecipesAndPackagedLoot);
        register(event, environment, "bookshelf_tool_drops", CharmGameTests::bookshelfToolDrops);
        register(event, environment, "all_loaded_firing_and_woodcutting_recipes", CharmGameTests::allLoadedFiringAndWoodcuttingRecipes);
        register(event, environment, "custom_recipe_results_and_loot", CharmGameTests::customRecipeResultsAndLoot);
        register(event, environment, "radiance_brews_and_extends", CharmGameTests::radianceBrewsAndExtends);
        register(event, environment, "wood_and_copper_block_entities", CharmGameTests::woodAndCopperBlockEntitiesAcceptTheirBlocks);
        var campfire = event.registerEnvironment(Charm.id("campfire_mechanics"), new TestEnvironmentDefinition.AllOf());
        register(event, environment, "aerial_affinity_restores_mining_speed_while_airborne", "arena", 200, CharmIntegrationGameTests::aerialAffinityRestoresMiningSpeedWhileAirborne);
        register(event, environment, "all_registered_entity_types_spawn_and_restore", "arena", 200, CharmWorldGameTests::allRegisteredEntityTypesSpawnAndRestore);
        register(event, environment, "amethyst_hides_and_unhides_an_occupied_frame", "arena", 200, CharmItemsGameTests::amethystHidesAndUnhidesAnOccupiedFrame);
        register(event, environment, "amethyst_selects_registered_note_block_instrument", "arena", 200, CharmWorldGameTests::amethystSelectsRegisteredNoteBlockInstrument);
        register(event, environment, "anvil_still_repairs_items_with_high_prior_work_penalty", "empty", 200, CharmItemsGameTests::anvilStillRepairsItemsWithHighPriorWorkPenalty);
        register(event, environment, "anvil_uses_charm_repair_materials", "empty", 200, CharmIntegrationGameTests::anvilUsesCharmRepairMaterials);
        register(event, environment, "armor_enchantment_can_be_applied_to_horse_armor", "empty", 200, CharmIntegrationGameTests::armorEnchantmentCanBeAppliedToHorseArmor);
        register(event, environment, "atlas_stores_filled_and_empty_maps_across_serialization", "arena", 200, CharmItemsGameTests::atlasStoresFilledAndEmptyMapsAcrossSerialization);
        register(event, environment, "azalea_barrel_keeps_inventory_and_drops_its_own_item", "empty", 200, CharmContentGameTests::azaleaBarrelKeepsInventoryAndDropsItsOwnItem);
        register(event, environment, "bat_bucket_captures_and_releases_named_bat", "arena", 200, CharmItemsGameTests::batBucketCapturesAndReleasesNamedBat);
        register(event, environment, "beehive_works_as_beekeeper_job_site_and_creates_trades", "arena", 200, CharmIntegrationGameTests::beehiveWorksAsBeekeeperJobSiteAndCreatesTrades);
        register(event, environment, "cask_fills_persists_and_dispenses_potion", "empty", 200, CharmContainerGameTests::caskFillsPersistsAndDispensesPotion);
        register(event, environment, "collection_moves_mined_drops_directly_into_inventory", "arena", 200, CharmIntegrationGameTests::collectionMovesMinedDropsDirectlyIntoInventory);
        register(event, environment, "cooking_pot_requires_heat_and_serves_stew", "empty", 80, CharmContainerGameTests::cookingPotRequiresHeatAndServesStew);
        register(event, environment, "copper_piston_pushes_areal_block", "arena", 80, CharmWorldGameTests::copperPistonPushesARealBlock);
        register(event, environment, "coral_squid_bucket_preserves_name_and_variant", "arena", 200, CharmIntegrationGameTests::coralSquidBucketPreservesNameAndVariant);
        register(event, environment, "crying_obsidian_frame_lights_as_nether_portal", "arena", 200, CharmWorldGameTests::cryingObsidianFrameLightsAsNetherPortal);
        register(event, environment, "dungeon_generator_uses_deepslate_below_zero", "arena", 200, CharmWorldGameTests::dungeonGeneratorUsesDeepslateBelowZero);
        register(event, environment, "ebony_feature_grows_trunk_and_canopy", "arena", 200, CharmWorldGameTests::ebonyFeatureGrowsTrunkAndCanopy);
        register(event, environment, "endermite_powder_is_preserved_outside_end", "empty", 200, CharmItemsGameTests::endermitePowderIsPreservedOutsideEnd);
        register(event, environment, "feather_falling_protects_farmland_from_hard_landing", "arena", 200, CharmWorldGameTests::featherFallingProtectsFarmlandFromHardLanding);
        register(event, environment, "glowstone_and_all_coral_lantern_colors_emit_full_light", "empty", 200, CharmWorldGameTests::glowstoneAndAllCoralLanternColorsEmitFullLight);
        register(event, environment, "grindstone_recycles_diamond_horse_armor", "arena", 200, CharmItemsGameTests::grindstoneRecyclesDiamondHorseArmor);
        register(event, environment, "grindstone_transfers_enchantments_and_charges_exact_cost", "arena", 200, CharmItemsGameTests::grindstoneTransfersEnchantmentsAndChargesExactCost);
        register(event, environment, "hoe_harvests_mature_wheat_and_replants_it", "arena", 200, CharmWorldGameTests::hoeHarvestsMatureWheatAndReplantsIt);
        register(event, environment, "inventory_stacks_matching_potions_and_separates_different_effects", "empty", 200, CharmItemsGameTests::inventoryStacksMatchingPotionsAndSeparatesDifferentEffects);
        register(event, environment, "inventory_totem_saves_player_and_hand_totem_still_saves_mob", "arena", 200, CharmItemsGameTests::inventoryTotemSavesPlayerAndHandTotemStillSavesMob);
        register(event, environment, "kiln_fires_clay", "empty", 180, CharmMachineGameTests::kilnFiresClay);
        register(event, environment, "last_placed_block_restocks_from_inventory", "arena", 200, CharmItemsGameTests::lastPlacedBlockRestocksFromInventory);
        register(event, campfire, "lit_campfire_grants_regeneration_to_nearby_player", "arena", 320, CharmWorldGameTests::litCampfireGrantsRegenerationToNearbyPlayer);
        register(event, environment, "mineshaft_corridor_places_loaded_chest_cart_on_rails", "arena", 200, CharmIntegrationGameTests::mineshaftCorridorPlacesLoadedChestCartOnRails);
        register(event, environment, "mineshaft_room_decorates_normal_variant_but_leaves_mesa_untouched", "arena", 200, CharmIntegrationGameTests::mineshaftRoomDecoratesNormalVariantButLeavesMesaUntouched);
        register(event, environment, "named_pet_drops_tag_and_revives_with_totem", "arena", 200, CharmItemsGameTests::namedPetDropsTagAndRevivesWithTotem);
        register(event, environment, "natural_spawn_lists_include_each_mob_exactly_once", "empty", 200, CharmIntegrationGameTests::naturalSpawnListsIncludeEachMobExactlyOnce);
        register(event, environment, "paired_doors_open_and_close_from_one_interaction", "empty", 200, CharmContentGameTests::pairedDoorsOpenAndCloseFromOneInteraction);
        register(event, environment, "parrot_stays_mounted_until_the_player_crouches", "arena", 200, CharmIntegrationGameTests::parrotStaysMountedUntilThePlayerCrouches);
        register(event, environment, "piglin_points_while_direction_memory_is_present", "arena", 80,
            CharmIntegrationGameTests::piglinPointsWhileDirectionMemoryIsPresent);
        register(event, environment, "pig_digs_one_mushroom_from_mycelium", "arena", 80, CharmIntegrationGameTests::pigDigsOneMushroomFromMycelium);
        register(event, environment, "piston_burys_an_item_in_suspicious_sand", "arena", 80, CharmWorldGameTests::pistonBurysAnItemInSuspiciousSand);
        register(event, environment, "player_pressure_plate_ignores_pig_and_powers_for_player", "arena", 200, CharmWorldGameTests::playerPressurePlateIgnoresPigAndPowersForPlayer);
        register(event, environment, "pollinated_moobloom_gives_one_bowl_of_stew", "arena", 200, CharmWorldGameTests::pollinatedMoobloomGivesOneBowlOfStew);
        register(event, environment, "preserving_totem_stores_and_restores_death_inventory", "arena", 200, CharmItemsGameTests::preservingTotemStoresAndRestoresDeathInventory);
        register(event, environment, "raid_horn_stops_active_raid_and_uses_one_durability", "arena", 200, CharmIntegrationGameTests::raidHornStopsActiveRaidAndUsesOneDurability);
        register(event, environment, "redstone_sand_falls_and_powers_its_landing_spot", "arena", 80, CharmContentGameTests::redstoneSandFallsAndPowersItsLandingSpot);
        register(event, environment, "regeneration_beacon_heals_nearby_animals", "arena", 240, CharmWorldGameTests::regenerationBeaconHealsNearbyAnimals);
        register(event, environment, "shovel_and_hoe_convert_dirt_both_ways", "arena", 200, CharmWorldGameTests::shovelAndHoeConvertDirtBothWays);
        register(event, environment, "shulker_accepts_items_from_cursor_and_releases_them", "arena", 200, CharmIntegrationGameTests::shulkerAcceptsItemsFromCursorAndReleasesThem);
        register(event, environment, "silverfish_spawner_drops_exactly_two_stacks_of_gunpowder", "arena", 200, CharmWorldGameTests::silverfishSpawnerDropsExactlyTwoStacksOfGunpowder);
        register(event, environment, "skeleton_spawner_drops_bones_when_mined_in_peaceful", "arena", 200, CharmWorldGameTests::skeletonSpawnerDropsBonesWhenMinedInPeaceful);
        register(event, environment, "smithing_template_changes_glint_without_losing_enchantments", "arena", 200, CharmItemsGameTests::smithingTemplateChangesGlintWithoutLosingEnchantments);
        register(event, environment, "spawned_villager_is_tempted_by_emerald_block_but_not_dirt", "arena", 200, CharmIntegrationGameTests::spawnedVillagerIsTemptedByEmeraldBlockButNotDirt);
        register(event, environment, "storage_blocks_dissolve_only_in_their_respective_fluids", "arena", 200, CharmWorldGameTests::storageBlocksDissolveOnlyInTheirRespectiveFluids);
        register(event, environment, "tame_wolf_ignores_player_damage_but_wild_wolf_does_not", "arena", 200, CharmWorldGameTests::tameWolfIgnoresPlayerDamageButWildWolfDoesNot);
        register(event, environment, "torchflower_lights_its_own_block", "empty", 200, CharmWorldGameTests::torchflowerLightsItsOwnBlock);
        register(event, environment, "vanilla_chest_loot_contains_the_glint_template", "empty", 200, CharmDataGameTests::vanillaChestLootContainsTheGlintTemplate);
        register(event, environment, "waypoint_reads_banner_on_lodestone", "arena", 200, CharmWorldGameTests::waypointReadsBannerOnLodestone);
        register(event, environment, "woodcutter_crafts_azalea_boat", "empty", 200, CharmMachineGameTests::woodcutterCraftsAzaleaBoat);
        register(event, environment, "woodcutter_is_lumberjack_job_site_and_trades_load", "arena", 200, CharmWorldGameTests::woodcutterIsLumberjackJobSiteAndTradesLoad);
    }

    private static void register(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> environment,
                                 String name, Consumer<GameTestHelper> test) {
        register(event, environment, name, "empty", 200, test);
    }

    private static void register(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> environment,
                                 String name, String structure, int timeout, Consumer<GameTestHelper> test) {
        var data = new TestData<>(environment, Charm.id(structure), timeout, 0, true);
        event.registerTest(Charm.id(name), new TestInstance(data, test));
    }

    private static final class TestInstance extends GameTestInstance {
        private final Consumer<GameTestHelper> test;

        private TestInstance(TestData<Holder<TestEnvironmentDefinition<?>>> data, Consumer<GameTestHelper> test) {
            super(data);
            this.test = test;
        }

        @Override public void run(GameTestHelper helper) { test.accept(helper); }
        @Override public MapCodec<? extends GameTestInstance> codec() { return FunctionGameTestInstance.CODEC; }
        @Override protected MutableComponent typeDescription() { return Component.literal("Charm mechanics"); }
    }

    public static void registersContentAndLoadsDataPacks(GameTestHelper helper) {
        helper.assertTrue(BuiltInRegistries.ITEM.containsKey(Charm.id("atlas")), "Atlas is missing");
        helper.assertTrue(BuiltInRegistries.BLOCK.containsKey(Charm.id("azalea_planks")), "Azalea planks are missing");
        helper.assertTrue(BuiltInRegistries.BLOCK.containsKey(Charm.id("ebony_log")), "Ebony log is missing");
        helper.assertTrue(BuiltInRegistries.POINT_OF_INTEREST_TYPE.containsKey(Charm.id("woodcutter")), "Woodcutter job site is missing");
        helper.assertTrue(helper.getLevel().recipeAccess().byKey(ResourceKey.create(Registries.RECIPE, Charm.id("atlases/atlas"))).isPresent(), "Atlas recipe is missing");
        helper.assertTrue(helper.getLevel().registryAccess().lookupOrThrow(Registries.PLACED_FEATURE)
            .containsKey(Charm.id("ebony_trees")), "Ebony placed feature is missing");
        helper.succeed();
    }

    public static void allItemsAndBlocksLoad(GameTestHelper helper) {
        var items = BuiltInRegistries.ITEM.entrySet().stream()
            .filter(entry -> entry.getKey().identifier().getNamespace().equals(Charm.ID)).toList();
        helper.assertFalse(items.isEmpty(), "Charm item registry is empty");
        var ops = helper.getLevel().registryAccess().createSerializationContext(JsonOps.INSTANCE);
        for (var entry : items) {
            var stack = new ItemStack(entry.getValue());
            var encoded = ItemStack.CODEC.encodeStart(ops, stack).getOrThrow();
            var decoded = ItemStack.CODEC.parse(ops, encoded).getOrThrow();
            helper.assertTrue(ItemStack.matches(stack, decoded), "Round trip failed for " + entry.getKey().identifier());
        }

        var blocks = BuiltInRegistries.BLOCK.entrySet().stream()
            .filter(entry -> entry.getKey().identifier().getNamespace().equals(Charm.ID)).toList();
        helper.assertFalse(blocks.isEmpty(), "Charm block registry is empty");
        var level = helper.getLevel();
        var center = new BlockPos(1, 1, 1);
        helper.setBlock(center.below(), Blocks.STONE);
        helper.setBlock(center.north(), Blocks.STONE);
        helper.setBlock(center.south(), Blocks.STONE);
        var pos = helper.absolutePos(center);
        int flags = Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_CLIENTS;
        for (var entry : blocks) {
            var block = entry.getValue();
            level.setBlock(pos, block.defaultBlockState(), flags);
            helper.assertBlockPresent(block, center);
            var state = level.getBlockState(pos);
            var entity = level.getBlockEntity(pos);
            // The moving piston acquires its block entity from the movement operation.
            if (state.hasBlockEntity() && !entry.getKey().identifier().equals(Charm.id("moving_copper_piston"))) {
                helper.assertTrue(entity != null && entity.getType().isValid(state),
                    "Missing or incompatible block entity for " + entry.getKey().identifier());
            }
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), flags);
        }
        helper.succeed();
    }

    public static void allLoadedCraftingRecipesAndPackagedLoot(GameTestHelper helper) {
        var level = helper.getLevel();
        int crafting = 0;
        for (var entry : level.recipeAccess().getRecipes()) {
            var id = entry.id().identifier();
            if (!id.getNamespace().equals(Charm.ID) || !(entry.value() instanceof CraftingRecipe recipe) || recipe.isSpecial()) {
                continue;
            }

            var placement = recipe.placementInfo();
            int width = recipe instanceof ShapedRecipe shaped ? shaped.getWidth() : 3;
            int height = recipe instanceof ShapedRecipe shaped ? shaped.getHeight() : 3;
            var stacks = net.minecraft.core.NonNullList.withSize(width * height, ItemStack.EMPTY);
            var slots = placement.slotsToIngredientIndex();
            for (int slot = 0; slot < slots.size(); slot++) {
                int ingredient = slots.getInt(slot);
                if (ingredient < 0) continue;
                var item = placement.ingredients().get(ingredient).items().findFirst().orElseThrow();
                stacks.set(slot, new ItemStack(item));
            }
            var input = CraftingInput.of(width, height, stacks);
            helper.assertTrue(recipe.matches(input, level), "Recipe rejected its declared ingredients: " + id);
            helper.assertFalse(recipe.assemble(input).isEmpty(), "Recipe produced no result: " + id);
            crafting++;
        }
        helper.assertTrue(crafting > 0, "Charm crafting recipes are missing");

        var server = level.getServer();
        var files = FileToIdConverter.json("loot_table");
        var ids = files.listMatchingResources(server.getResourceManager()).keySet().stream()
            .map(files::fileToId).filter(id -> id.getNamespace().equals(Charm.ID)).toList();
        helper.assertFalse(ids.isEmpty(), "Charm loot table resources are missing");
        for (var id : ids) {
            helper.assertTrue(server.reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, id))
                != LootTable.EMPTY, "Loot table did not load: " + id);
        }
        helper.succeed();
    }

    public static void bookshelfToolDrops(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(new BlockPos(1, 1, 1));
        var block = BuiltInRegistries.BLOCK.getValue(Charm.id("azalea_bookshelf"));
        var state = block.defaultBlockState();
        var axe = new ItemStack(Items.IRON_AXE);
        var books = Block.getDrops(state, level, pos, null, null, axe);
        helper.assertTrue(books.size() == 1 && books.getFirst().is(Items.BOOK) && books.getFirst().getCount() == 3,
            "An ordinary axe should yield three books");
        axe.enchant(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH), 1);
        var shelf = Block.getDrops(state, level, pos, null, null, axe);
        helper.assertTrue(shelf.size() == 1 && shelf.getFirst().is(block.asItem()),
            "Silk Touch should preserve the bookshelf");
        helper.succeed();
    }

    public static void allLoadedFiringAndWoodcuttingRecipes(GameTestHelper helper) {
        var level = helper.getLevel();
        int firing = 0;
        int woodcutting = 0;
        for (var entry : level.recipeAccess().getRecipes()) {
            if (!entry.id().identifier().getNamespace().equals(Charm.ID)) continue;
            if (!(entry.value() instanceof net.minecraft.world.item.crafting.SingleItemRecipe recipe)) continue;
            if (recipe instanceof FiringRecipe) {
                firing++;
            } else if (recipe instanceof WoodcuttingRecipe) {
                woodcutting++;
            } else {
                continue;
            }
            var alternatives = recipe.placementInfo().ingredients().getFirst().items().toList();
            helper.assertFalse(alternatives.isEmpty(), "Custom recipe has no ingredient: " + entry.id());
            for (var item : alternatives) {
                var input = new SingleRecipeInput(new ItemStack(item));
                helper.assertTrue(recipe.matches(input, level), "Recipe rejected declared ingredient: " + entry.id());
                helper.assertFalse(recipe.assemble(input).isEmpty(), "Custom recipe returned no item: " + entry.id());
            }
        }
        helper.assertTrue(firing > 0 && woodcutting > 0, "Firing or woodcutting recipe family is empty");
        helper.succeed();
    }

    public static void customRecipeResultsAndLoot(GameTestHelper helper) {
        var level = helper.getLevel();
        var kiln = level.recipeAccess().byKey(ResourceKey.create(Registries.RECIPE, Charm.id("kilns/firing/glass"))).orElseThrow().value();
        helper.assertTrue(kiln instanceof FiringRecipe, "Kiln recipe did not deserialize as a firing recipe");
        var glass = ((FiringRecipe) kiln).assemble(new SingleRecipeInput(new ItemStack(Items.SAND)));
        helper.assertTrue(glass.is(Items.GLASS), "Kiln recipe did not produce glass");

        var slab = level.recipeAccess().byKey(ResourceKey.create(Registries.RECIPE,
            Charm.id("woodcutters/woodcutting/oak_slab_from_oak_planks"))).orElseThrow().value();
        helper.assertTrue(slab instanceof WoodcuttingRecipe, "Slab recipe did not deserialize as a woodcutting recipe");
        var result = ((WoodcuttingRecipe) slab).assemble(new SingleRecipeInput(new ItemStack(Items.OAK_PLANKS)));
        helper.assertTrue(result.is(Items.OAK_SLAB) && result.getCount() == 2, "Woodcutting recipe did not produce two oak slabs");

        var loot = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE,
            Charm.id("mineshaft_improvements/ceiling_blocks")));
        helper.assertTrue(loot != LootTable.EMPTY, "Mineshaft ceiling loot did not load");
        helper.succeed();
    }

    public static void radianceBrewsAndExtends(GameTestHelper helper) {
        var level = helper.getLevel();
        var awkward = PotionContents.createItemStack(Items.POTION, Potions.AWKWARD);
        var brew = new BrewingInput(awkward, new ItemStack(Items.TORCHFLOWER));
        var radiance = level.recipeAccess().getRecipeFor(RecipeType.BREWING, brew, level).orElseThrow().value().assemble(brew);
        var content = radiance.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        helper.assertTrue(content.potion().orElseThrow().is(Charm.id("radiance")), "Torchflower did not brew Radiance");
        var extend = new BrewingInput(radiance, new ItemStack(Items.REDSTONE));
        var extended = level.recipeAccess().getRecipeFor(RecipeType.BREWING, extend, level).orElseThrow().value().assemble(extend);
        var extendedContent = extended.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        helper.assertTrue(extendedContent.potion().orElseThrow().is(Charm.id("long_radiance")), "Redstone did not extend Radiance");
        helper.succeed();
    }

    public static void woodAndCopperBlockEntitiesAcceptTheirBlocks(GameTestHelper helper) {
        var barrel = BuiltInRegistries.BLOCK.getValue(Charm.id("azalea_barrel"));
        var movingPiston = BuiltInRegistries.BLOCK.getValue(Charm.id("moving_copper_piston"));
        var pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, barrel);
        var barrelEntity = helper.getLevel().getBlockEntity(helper.absolutePos(pos));
        helper.assertTrue(barrelEntity != null && barrelEntity.getType().isValid(barrel.defaultBlockState()),
            "Azalea barrel did not create a compatible block entity");
        helper.assertTrue(BlockEntityTypes.PISTON.isValid(movingPiston.defaultBlockState()),
            "The moving copper piston is missing from the piston block entity's valid blocks");
        helper.succeed();
    }
}
