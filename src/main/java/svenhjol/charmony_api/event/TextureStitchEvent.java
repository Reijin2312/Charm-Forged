package svenhjol.charmony_api.event;

import java.util.function.Function;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;

public class TextureStitchEvent extends CharmEvent<TextureStitchEvent.Handler> {
   public static final TextureStitchEvent INSTANCE = new TextureStitchEvent();

   private TextureStitchEvent() {
   }

   @FunctionalInterface
   public interface Handler {
      void run(TextureAtlas var1, Function<ResourceLocation, Boolean> var2);
   }
}
