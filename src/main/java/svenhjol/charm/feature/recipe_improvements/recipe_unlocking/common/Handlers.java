package svenhjol.charm.feature.recipe_improvements.recipe_unlocking.common;

import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import svenhjol.charm.charmony.feature.FeatureHolder;
import svenhjol.charm.feature.recipe_improvements.recipe_unlocking.RecipeUnlocking;

public final class Handlers extends FeatureHolder<RecipeUnlocking> {
    public Handlers(RecipeUnlocking feature) {
        super(feature);
    }

    public void playerLogin(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.awardRecipes(serverPlayer.level().recipeAccess().getRecipes());
        }
    }
}
