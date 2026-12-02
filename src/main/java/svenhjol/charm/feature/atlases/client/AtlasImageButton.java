package svenhjol.charm.feature.atlases.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;

import java.util.function.Supplier;

public class AtlasImageButton extends ImageButton {
    private final Supplier<Integer> x;
    private final Supplier<Integer> y;

    public AtlasImageButton(Supplier<Integer> x, Supplier<Integer> y, int width, int height,
                            WidgetSprites sprite, OnPress onPress) {
        super(x.get(), y.get(), width, height, sprite, onPress);
        this.x = x;
        this.y = y;
    }

    @Override
    public void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
        setX(x.get());
        setY(y.get());
        super.extractContents(guiGraphics, mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        setX(x.get());
        setY(y.get());
        return super.mouseClicked(event, doubleClick);
    }
}
