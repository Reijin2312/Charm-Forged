package svenhjol.charm.feature.kilns.client;

import net.minecraft.client.gui.screens.inventory.AbstractFurnaceScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent.TabInfo;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.ExtendedRecipeBookCategory;
import svenhjol.charm.charmony.Resolve;
import svenhjol.charm.feature.firing.Firing;
import svenhjol.charm.feature.kilns.Kilns;

import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import svenhjol.charm.feature.kilns.common.Menu;

public class Screen extends AbstractFurnaceScreen<Menu> {
    private static final Identifier TEXTURE = Identifier.parse("textures/gui/container/smoker.png");
    private static final Identifier LIT_PROGRESS_SPRITE = Identifier.parse("container/smoker/lit_progress");
    private static final Identifier BURN_PROGRESS_SPRITE = Identifier.parse("container/smoker/burn_progress");

    static final ExtendedRecipeBookCategory SEARCH = new ExtendedRecipeBookCategory() {};
    private static final Component FILTER_NAME = Component.translatable("gui.charm.recipebook.toggleRecipes.fireable");

    public Screen(Menu container, Inventory inventory, Component title) {
        super(container, inventory, title, FILTER_NAME, TEXTURE, LIT_PROGRESS_SPRITE, BURN_PROGRESS_SPRITE, List.of(
            new TabInfo(Items.COMPASS.getDefaultInstance(), Optional.empty(), SEARCH),
            new TabInfo(Resolve.feature(Kilns.class).registers.blockItem.get(),
                Resolve.feature(Firing.class).registers.recipeBookCategory.get())
        ));
    }
}
