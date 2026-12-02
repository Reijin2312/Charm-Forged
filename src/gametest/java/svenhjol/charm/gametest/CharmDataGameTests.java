package svenhjol.charm.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import svenhjol.charm.Charm;
import svenhjol.charm.feature.firing.FiringRecipe;
import svenhjol.charm.feature.woodcutting.WoodcuttingRecipe;

@GameTestHolder(Charm.ID)
@PrefixGameTestTemplate(false)
public final class CharmDataGameTests {
    private CharmDataGameTests() {}

    @GameTest(template = "empty")
    public static void allLoadedStandardCraftingRecipesMatchAndAssemble(GameTestHelper helper) {
        var level = helper.getLevel();
        var registries = level.registryAccess();
        int tested = 0;
        for (var entry : level.getRecipeManager().getRecipes()) {
            var id = entry.getId();
            if (!id.getNamespace().equals(Charm.ID) || !(entry instanceof CraftingRecipe recipe) || recipe.isSpecial()) {
                continue;
            }

            var ingredients = recipe.getIngredients();
            int width = recipe instanceof ShapedRecipe shaped ? shaped.getWidth() : 3;
            int height = recipe instanceof ShapedRecipe shaped ? shaped.getHeight() : 3;
            var stacks = NonNullList.withSize(width * height, ItemStack.EMPTY);
            for (int i = 0; i < ingredients.size(); i++) {
                var ingredient = ingredients.get(i);
                if (ingredient.isEmpty()) {
                    continue;
                }
                var alternatives = ingredient.getItems();
                helper.assertTrue(alternatives.length != 0, "Empty ingredient in " + id);
                stacks.set(i, alternatives[0].copy());
            }

            var input = new TransientCraftingContainer(null, width, height, stacks);
            helper.assertTrue(recipe.matches(input, level), "Recipe rejected its declared ingredients: " + id);
            var expected = recipe.getResultItem(registries);
            var output = recipe.assemble(input, registries);
            helper.assertTrue(!expected.isEmpty() && ItemStack.matches(output, expected),
                "Recipe did not assemble its declared result: " + id);
            tested++;
        }
        helper.assertTrue(tested > 0, "No standard crafting recipes were loaded for Charm");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void allPackagedLootTablesLoadIntoTheWorld(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        var files = FileToIdConverter.json("loot_tables");
        var ids = files.listMatchingResources(server.getResourceManager()).keySet().stream()
            .map(files::fileToId).filter(id -> id.getNamespace().equals(Charm.ID)).sorted().toList();
        helper.assertFalse(ids.isEmpty(), "Charm loot table resources are missing");
        for (var id : ids) {
            helper.assertTrue(server.getLootData().getLootTable(id) != LootTable.EMPTY, "Loot table did not load: " + id);
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void allWoodcuttingAndFiringRecipesAcceptIngredients(GameTestHelper helper) {
        var level = helper.getLevel();
        var registries = level.registryAccess();
        int firing = 0;
        int woodcutting = 0;
        for (var entry : level.getRecipeManager().getRecipes()) {
            var id = entry.getId();
            if (!id.getNamespace().equals(Charm.ID)) {
                continue;
            }

            var recipe = entry;
            if (recipe instanceof FiringRecipe kilnRecipe) {
                var ingredients = kilnRecipe.getInput().getItems();
                helper.assertTrue(ingredients.length > 0, "Firing recipe has no ingredient: " + id);
                for (var ingredient : ingredients) {
                    var input = new SimpleContainer(ingredient.copy());
                    helper.assertTrue(kilnRecipe.matches(input, level), "Kiln recipe rejected " + ingredient + ": " + id);
                    helper.assertTrue(!kilnRecipe.assemble(input, registries).isEmpty(), "Empty firing result: " + id);
                }
                firing++;
            } else if (recipe instanceof WoodcuttingRecipe woodRecipe) {
                var ingredients = woodRecipe.getIngredients().get(0).getItems();
                helper.assertTrue(ingredients.length > 0, "Woodcutting recipe has no ingredient: " + id);
                for (var ingredient : ingredients) {
                    var input = new SimpleContainer(ingredient.copy());
                    helper.assertTrue(woodRecipe.matches(input, level), "Woodcutting recipe rejected " + ingredient + ": " + id);
                    helper.assertTrue(!woodRecipe.assemble(input, registries).isEmpty(), "Empty woodcutting result: " + id);
                }
                woodcutting++;
            }
        }
        helper.assertTrue(firing > 0 && woodcutting > 0, "A custom recipe family did not load");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void vanillaChestLootContainsTheGlintTemplate(GameTestHelper helper) {
        var level = helper.getLevel();
        var id = new ResourceLocation("minecraft:chests/stronghold_library");
        var table = level.getServer().getLootData().getLootTable(id);
        var params = new LootParams.Builder(level)
            .withParameter(LootContextParams.ORIGIN, helper.absolutePos(BlockPos.ZERO).getCenter())
            .create(LootContextParamSets.CHEST);
        var item = BuiltInRegistries.ITEM.get(new ResourceLocation(Charm.ID, "colored_glint_smithing_template"));
        int matches = 0;
        for (long seed = 1; seed <= 100; seed++) {
            if (table.getRandomItems(params, seed).stream().anyMatch(stack -> stack.is(item))) {
                matches++;
            }
        }
        helper.assertTrue(matches == 100, "Expected the configured 100% chance to always yield a template");
        helper.succeed();
    }

}
