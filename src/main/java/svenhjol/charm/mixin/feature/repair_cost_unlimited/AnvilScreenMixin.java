package svenhjol.charm.mixin.feature.repair_cost_unlimited;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AnvilScreen.class)
public class AnvilScreenMixin {
    /**
     * A player in creative mode does not see the "Too Expensive" message.
     * Remove the message by always returning true for this check.
     * This targets the *display* of the message on the client side.
     * @see AnvilMenuMixin for the server side.
     */
    @Redirect(
        method = "extractLabels",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;hasInfiniteMaterials()Z"
        )
    )
    private boolean hookRenderLabelsCheckAbilities(LocalPlayer player, GuiGraphicsExtractor guiGraphics, int x, int y) {
        return true;
    }
}
