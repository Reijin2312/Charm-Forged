package svenhjol.charm.feature.woodcutting.common;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleItemRecipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.StonecutterRecipeDisplay;
import svenhjol.charm.charmony.Resolve;
import svenhjol.charm.feature.woodcutters.Woodcutters;
import svenhjol.charm.feature.woodcutting.Woodcutting;

import java.util.List;

public class WoodcuttingRecipe extends SingleItemRecipe {
    private static final Woodcutting WOODCUTTING = Resolve.feature(Woodcutting.class);

    public WoodcuttingRecipe(String group, Ingredient input, ItemStack output) {
        super(group, input, output);
    }

    public ItemStack getResultItem() {
        return result().copy();
    }

    @Override
    public RecipeType<WoodcuttingRecipe> getType() {
        return WOODCUTTING.registers.recipeType.get();
    }

    @Override
    public RecipeSerializer<WoodcuttingRecipe> getSerializer() {
        return WOODCUTTING.registers.recipeSerializer.get();
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return WOODCUTTING.registers.recipeBookCategory.get();
    }

    @Override
    public List<RecipeDisplay> display() {
        return List.of(new StonecutterRecipeDisplay(input().display(), new SlotDisplay.ItemStackSlotDisplay(result()),
            new SlotDisplay.ItemSlotDisplay(Resolve.feature(Woodcutters.class).registers.blockItem.get())));
    }

    static final class Serializer extends SingleItemRecipe.Serializer<WoodcuttingRecipe> {
        Serializer() {
            super(WoodcuttingRecipe::new);
        }
    }
}
