package svenhjol.charm.integration.rei;

import java.util.List;
import java.util.Optional;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.DisplaySerializer;
import me.shedaniel.rei.api.common.display.SimpleGridMenuDisplay;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.plugin.common.displays.cooking.DefaultCookingDisplay;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeHolder;
import svenhjol.charm.feature.firing.common.FiringRecipe;

public final class FiringDisplay extends DefaultCookingDisplay implements SimpleGridMenuDisplay {
    public static final DisplaySerializer<FiringDisplay> SERIALIZER = serializer(FiringDisplay::new);

    public FiringDisplay(RecipeHolder<FiringRecipe> recipe) {
        super(recipe);
    }

    private FiringDisplay(List<EntryIngredient> inputs, List<EntryIngredient> outputs,
                          Optional<Identifier> location, float experience, double cookingTime) {
        super(inputs, outputs, location, experience, cookingTime);
    }

    public float getXp() {
        return xp;
    }

    public double getCookingTime() {
        return cookTime;
    }

    @Override
    public int getWidth() {
        return 1;
    }

    @Override
    public int getHeight() {
        return 1;
    }

    @Override
    public CategoryIdentifier<?> getCategoryIdentifier() {
        return Definitions.FIRING;
    }

    @Override
    public DisplaySerializer<FiringDisplay> getSerializer() {
        return SERIALIZER;
    }
}
