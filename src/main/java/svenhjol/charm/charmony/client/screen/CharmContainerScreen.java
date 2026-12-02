package svenhjol.charm.charmony.client.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

@SuppressWarnings("unused")
public abstract class CharmContainerScreen<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {
    protected final Identifier texture;

    public CharmContainerScreen(T menu, Inventory inv, Component title, Identifier texture) {
        this(menu, inv, title, texture, 176, 166);
    }

    protected CharmContainerScreen(T menu, Inventory inv, Component title, Identifier texture, int width, int height) {
        super(menu, inv, title, width, height);
        this.texture = texture;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        if (minecraft != null) {
            var x = (width - imageWidth) / 2;
            var y = (height - imageHeight) / 2;
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0, 0, imageWidth, imageHeight, 256, 256);
        }
    }
}
