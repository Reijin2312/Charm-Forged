package svenhjol.charm.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import svenhjol.charm.Charm;
import svenhjol.charm.feature.firing.common.FiringRecipe;
import svenhjol.charm.feature.woodcutting.common.WoodcuttingRecipe;


public final class CharmDataGameTests {
    private CharmDataGameTests() {}

    public static void vanillaChestLootContainsTheGlintTemplate(GameTestHelper helper) {
        var level = helper.getLevel();
        var id = Identifier.parse("minecraft:chests/ancient_city");
        var table = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, id));
        var params = new LootParams.Builder(level)
            .withParameter(LootContextParams.ORIGIN, net.minecraft.world.phys.Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
            .create(LootContextParamSets.CHEST);
        var item = BuiltInRegistries.ITEM.getValue(Charm.id("glint_color_template"));
        int matches = 0;
        for (long seed = 1; seed <= 100; seed++) {
            if (table.getRandomItems(params, seed).stream().anyMatch(stack -> stack.is(item))) {
                matches++;
            }
        }
        helper.assertTrue(matches > 0 && matches < 100, "Expected a mixture of loot with and without a template");
        helper.succeed();
    }

}
