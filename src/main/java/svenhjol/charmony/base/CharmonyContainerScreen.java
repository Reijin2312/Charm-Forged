package svenhjol.charmony.base;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

public abstract class CharmonyContainerScreen<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {
   protected final ResourceLocation texture;

   public CharmonyContainerScreen(T menu, Inventory inv, Component titleIn, ResourceLocation texture) {
      super(menu, inv, titleIn);
      this.texture = texture;
   }

   public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta) {
      this.renderBackground(guiGraphics);
      super.render(guiGraphics, mouseX, mouseY, delta);
      this.renderTooltip(guiGraphics, mouseX, mouseY);
   }

   protected void renderBg(GuiGraphics guiGraphics, float delta, int mouseX, int mouseY) {
      if (this.minecraft != null) {
         int x = (this.width - this.imageWidth) / 2;
         int y = (this.height - this.imageHeight) / 2;
         guiGraphics.blit(this.texture, x, y, 0, 0, this.imageWidth, this.imageHeight);
      }
   }
}
