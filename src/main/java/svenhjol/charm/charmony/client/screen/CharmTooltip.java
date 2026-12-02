package svenhjol.charm.charmony.client.screen;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public interface CharmTooltip extends TooltipComponent {
    Identifier HIGHLIGHT_SPRITE = Identifier.withDefaultNamespace("container/slot_highlight_front");
    int MARGIN_Y = 6;
    int SLOT_SIZE_X = 18;
    int SLOT_SIZE_Y = 20;

    int gridSizeX();

    int gridSizeY();

    List<ItemStack> getItems();

    default int backgroundWidth() {
        return this.gridSizeX() * SLOT_SIZE_X + 2;
    }

    default int backgroundHeight() {
        return this.gridSizeY() * SLOT_SIZE_Y;
    }

    default void defaultRenderImage(Font font, int x, int y, GuiGraphicsExtractor guiGraphics) {
        var gx = this.gridSizeX();
        var gy = this.gridSizeY();
        guiGraphics.fill(x, y, x + backgroundWidth(), y + backgroundHeight(), 0xD016121B);
        int m = 0;

        for (int n = 0; n < gy; ++n) {
            for (int o = 0; o < gx; ++o) {
                int p = x + o * 18 + 1;
                int q = y + n * 20 + 1;
                renderSlot(p, q, m++, guiGraphics, font);
            }
        }
    }

    default void renderSlot(int i, int j, int k, GuiGraphicsExtractor guiGraphics, Font font) {
        if (k >= getItems().size()) {
            blit(guiGraphics, i, j);
        } else {
            var itemStack = getItems().get(k);
            blit(guiGraphics, i, j);
            guiGraphics.item(itemStack, i + 1, j + 1, k);
            guiGraphics.itemDecorations(font, itemStack, i + 1, j + 1);
            if (k == 0) {
                guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, HIGHLIGHT_SPRITE, i - 3, j - 3, 24, 24);
            }
        }
    }

    default void blit(GuiGraphicsExtractor guiGraphics, int i, int j) {
        guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, Texture.SLOT.sprite, i, j, Texture.SLOT.w, Texture.SLOT.h);
    }

    enum Texture {
        SLOT(Identifier.withDefaultNamespace("container/bundle/slot_background"), SLOT_SIZE_X, SLOT_SIZE_Y);

        public final Identifier sprite;
        public final int w;
        public final int h;

        Texture(final Identifier resourceLocation, final int j, final int k) {
            this.sprite = resourceLocation;
            this.w = j;
            this.h = k;
        }
    }
}
