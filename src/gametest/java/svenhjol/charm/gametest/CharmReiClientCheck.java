package svenhjol.charm.gametest;

import java.util.List;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.client.registry.entry.EntryRegistry;
import me.shedaniel.rei.api.client.view.ViewSearchBuilder;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import svenhjol.charm.Charm;
import svenhjol.charm.integration.rei.Definitions;

final class CharmReiClientCheck {
    private static int nextCategory;
    private static Screen recipeScreen;
    private static boolean rendered;
    private static int ticks;

    private CharmReiClientCheck() {}

    static boolean tick(Minecraft client) {
        if (nextCategory == 2) {
            return true;
        }
        if (++ticks > 240) {
            throw new AssertionError("REI did not load or render Charm category " + nextCategory);
        }
        if (recipeScreen != null) {
            if (!rendered) {
                return false;
            }
            client.gui.setScreen(null);
            recipeScreen = null;
            rendered = false;
            nextCategory++;
            return false;
        }

        var category = nextCategory == 0 ? Definitions.FIRING : Definitions.WOODCUTTING;
        var workstation = nextCategory == 0 ? "kiln" : "woodcutter";
        var input = nextCategory == 0 ? Items.CLAY_BALL : Items.OAK_PLANKS;
        var output = nextCategory == 0 ? Items.BRICK : Items.OAK_BOAT;
        var purpur = BuiltInRegistries.ITEM.getValue(Charm.id("arcane_purpur_block"));
        if (EntryRegistry.getInstance().getEntryStacks()
            .noneMatch(entry -> entry.getValue() instanceof ItemStack stack && stack.is(purpur))) {
            return false;
        }
        if (!registered(category, BuiltInRegistries.ITEM.getValue(Charm.id(workstation)), input, output)) {
            return false;
        }
        if (!ViewSearchBuilder.builder().addCategory(category).open()) {
            throw new AssertionError("REI could not open " + category);
        }
        recipeScreen = client.gui.screen();
        if (recipeScreen == null) {
            throw new AssertionError("REI did not set a recipe screen for " + category);
        }
        return false;
    }

    private static boolean registered(CategoryIdentifier<?> category, Item workstation, Item input, Item output) {
        return CategoryRegistry.getInstance().tryGet(category)
            .filter(configuration -> contains(configuration.getWorkstations(), workstation))
            .isPresent()
            && DisplayRegistry.getInstance().get(category).stream().anyMatch(display ->
                contains(display.getInputEntries(), input) && contains(display.getOutputEntries(), output));
    }

    private static boolean contains(List<EntryIngredient> entries, Item item) {
        return entries.stream().flatMap(EntryIngredient::stream)
            .anyMatch(entry -> entry.getValue() instanceof ItemStack stack && stack.is(item));
    }

    static void onScreenRendered(Screen screen) {
        if (!rendered && screen == recipeScreen) {
            rendered = true;
            System.out.println("CHARM_REI_CATEGORY_PASS " + nextCategory);
        }
    }
}
