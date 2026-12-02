package svenhjol.charm.feature.woodcutting.common;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Recipe;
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

    static final RecipeSerializer<WoodcuttingRecipe> SERIALIZER = new RecipeSerializer<>(
        simpleMapCodec(WoodcuttingRecipe::new), simpleStreamCodec(WoodcuttingRecipe::new));

    public WoodcuttingRecipe(Recipe.CommonInfo commonInfo, Ingredient input, ItemStackTemplate output) {
        super(commonInfo, input, output);
    }

    @Override
    public String group() {
        return "";
    }

    public ItemStack getResultItem() {
        return result().create();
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

}
