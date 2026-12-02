package svenhjol.charm.charmony.client.screen.settings;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class RestartScreen extends Screen {
    private static final Component TITLE = Component.translatable("gui.charm.settings.confirm_restart.title");
    private static final Component DESC = Component.translatable("gui.charm.settings.confirm_restart.desc");
    private static final Component RESTART_NOW = Component.translatable("gui.charm.settings.restart_now");
    private static final Component RESTART_LATER = Component.translatable("gui.charm.settings.restart_later");

    private Button restartNow;
    private Button restartLater;

    public RestartScreen() {
        super(TITLE);
    }

    private void quit() {
        if (minecraft != null) {
            minecraft.stop();
        }
    }

    @Override
    protected void init() {
        restartNow = Button.builder(RESTART_NOW, button -> quit()).width(180).build();
        restartLater = Button.builder(RESTART_LATER, button -> onClose()).width(180).build();

        this.addRenderableWidget(restartNow);
        this.addRenderableWidget(restartLater);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float tickDelta) {
        super.extractRenderState(guiGraphics, mouseX, mouseY, tickDelta);

        if (minecraft == null) {
            return;
        }

        int midX = width / 2;
        var font = minecraft.font;

        guiGraphics.centeredText(font, title, midX, 30, 0xffffff);
        guiGraphics.centeredText(font, DESC, midX, 60, 0xa0a0a0);

        restartLater.setPosition(midX + 5, 150);
        restartNow.setPosition(midX - 185, 150);
    }
}
