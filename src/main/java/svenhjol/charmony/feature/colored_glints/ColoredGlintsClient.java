package svenhjol.charmony.feature.colored_glints;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.SortedMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderStateShard.TextureStateShard;
import net.minecraft.client.renderer.RenderType.CompositeState;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import svenhjol.charmony.client.ClientFeature;
import svenhjol.charmony.common.CommonFeature;
import svenhjol.charmony_api.event.ClientStartEvent;

public class ColoredGlintsClient extends ClientFeature {
   public static final Map<String, ResourceLocation> ITEM_TEXTURES = new HashMap<>();
   public static final Map<String, ResourceLocation> ENTITY_TEXTURES = new HashMap<>();
   public static final Map<String, RenderType> GLINT = new HashMap<>();
   public static final Map<String, RenderType> ENTITY_GLINT = new HashMap<>();
   public static final Map<String, RenderType> GLINT_DIRECT = new HashMap<>();
   public static final Map<String, RenderType> ENTITY_GLINT_DIRECT = new HashMap<>();
   public static final Map<String, RenderType> ARMOR_GLINT = new HashMap<>();
   public static final Map<String, RenderType> ARMOR_ENTITY_GLINT = new HashMap<>();
   public static boolean hasSetupGlints = false;
   public static ItemStack targetStack;

   @Override
   public Class<? extends CommonFeature> commonFeature() {
      return ColoredGlints.class;
   }

   @Override
   public void runWhenEnabled() {
      ClientStartEvent.INSTANCE.handle(this::handleClientStarted);
   }

   public static RenderType getArmorGlintRenderLayer() {
      return ARMOR_GLINT.getOrDefault(ColoredGlints.getColoredGlint(targetStack), RenderType.ARMOR_GLINT);
   }

   public static RenderType getArmorEntityGlintRenderLayer() {
      return ARMOR_ENTITY_GLINT.getOrDefault(ColoredGlints.getColoredGlint(targetStack), RenderType.ARMOR_ENTITY_GLINT);
   }

   public static RenderType getDirectGlintRenderLayer() {
      return GLINT_DIRECT.getOrDefault(ColoredGlints.getColoredGlint(targetStack), RenderType.GLINT_DIRECT);
   }

   public static RenderType getDirectEntityGlintRenderLayer() {
      return ENTITY_GLINT_DIRECT.getOrDefault(ColoredGlints.getColoredGlint(targetStack), RenderType.ENTITY_GLINT_DIRECT);
   }

   public static RenderType getEntityGlintRenderLayer() {
      return ENTITY_GLINT.getOrDefault(ColoredGlints.getColoredGlint(targetStack), RenderType.ENTITY_GLINT);
   }

   public static RenderType getGlintRenderLayer() {
      return GLINT.getOrDefault(ColoredGlints.getColoredGlint(targetStack), RenderType.GLINT);
   }

   private void handleClientStarted(Minecraft client) {
      if (!hasSetupGlints) {
         for (DyeColor dyeColor : DyeColor.values()) {
            String color = dyeColor.getSerializedName().toLowerCase(Locale.ROOT);
            ResourceLocation itemTexture;
            ResourceLocation entityTexture;
            if (dyeColor.equals(DyeColor.PURPLE)) {
               itemTexture = ItemRenderer.ENCHANTED_GLINT_ITEM;
               entityTexture = ItemRenderer.ENCHANTED_GLINT_ENTITY;
            } else {
               itemTexture = this.mod().id("textures/misc/glints/" + color + "_glint.png");
               entityTexture = this.mod().id("textures/misc/glints/" + color + "_glint.png");
            }

            ITEM_TEXTURES.put(color, itemTexture);
            ENTITY_TEXTURES.put(color, entityTexture);
            GLINT.put(color, createGlint(color, ITEM_TEXTURES.get(color)));
            GLINT_DIRECT.put(color, createDirectGlint(color, ITEM_TEXTURES.get(color)));
            ENTITY_GLINT.put(color, createEntityGlint(color, ENTITY_TEXTURES.get(color)));
            ENTITY_GLINT_DIRECT.put(color, createDirectEntityGlint(color, ENTITY_TEXTURES.get(color)));
            ARMOR_GLINT.put(color, createArmorGlint(color, ENTITY_TEXTURES.get(color)));
            ARMOR_ENTITY_GLINT.put(color, createArmorEntityGlint(color, ENTITY_TEXTURES.get(color)));
         }

         hasSetupGlints = true;
      }
   }

   private static RenderType createGlint(String color, ResourceLocation texture) {
      RenderType renderLayer = RenderType.create(
         "glint_" + color,
         DefaultVertexFormat.POSITION_TEX,
         Mode.QUADS,
         256,
         CompositeState.builder()
            .setShaderState(RenderStateShard.RENDERTYPE_GLINT_SHADER)
            .setTextureState(new TextureStateShard(texture, true, false))
            .setWriteMaskState(RenderStateShard.COLOR_WRITE)
            .setCullState(RenderStateShard.NO_CULL)
            .setDepthTestState(RenderStateShard.EQUAL_DEPTH_TEST)
            .setTransparencyState(RenderStateShard.GLINT_TRANSPARENCY)
            .setTexturingState(RenderStateShard.GLINT_TEXTURING)
            .createCompositeState(false)
      );
      getEntityBuilders().put(renderLayer, new BufferBuilder(renderLayer.bufferSize()));
      return renderLayer;
   }

   private static RenderType createEntityGlint(String color, ResourceLocation texture) {
      RenderType renderLayer = RenderType.create(
         "entity_glint_" + color,
         DefaultVertexFormat.POSITION_TEX,
         Mode.QUADS,
         256,
         CompositeState.builder()
            .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_GLINT_SHADER)
            .setTextureState(new TextureStateShard(texture, true, false))
            .setWriteMaskState(RenderStateShard.COLOR_WRITE)
            .setCullState(RenderStateShard.NO_CULL)
            .setDepthTestState(RenderStateShard.EQUAL_DEPTH_TEST)
            .setTransparencyState(RenderStateShard.GLINT_TRANSPARENCY)
            .setTexturingState(RenderStateShard.ENTITY_GLINT_TEXTURING)
            .setOutputState(RenderStateShard.ITEM_ENTITY_TARGET)
            .createCompositeState(false)
      );
      getEntityBuilders().put(renderLayer, new BufferBuilder(renderLayer.bufferSize()));
      return renderLayer;
   }

   private static RenderType createArmorGlint(String color, ResourceLocation texture) {
      RenderType renderLayer = RenderType.create(
         "armor_glint_" + color,
         DefaultVertexFormat.POSITION_TEX,
         Mode.QUADS,
         256,
         CompositeState.builder()
            .setShaderState(RenderStateShard.RENDERTYPE_ARMOR_GLINT_SHADER)
            .setTextureState(new TextureStateShard(texture, true, false))
            .setWriteMaskState(RenderStateShard.COLOR_WRITE)
            .setCullState(RenderStateShard.NO_CULL)
            .setDepthTestState(RenderStateShard.EQUAL_DEPTH_TEST)
            .setTransparencyState(RenderStateShard.GLINT_TRANSPARENCY)
            .setTexturingState(RenderStateShard.GLINT_TEXTURING)
            .setLayeringState(RenderStateShard.VIEW_OFFSET_Z_LAYERING)
            .createCompositeState(false)
      );
      getEntityBuilders().put(renderLayer, new BufferBuilder(renderLayer.bufferSize()));
      return renderLayer;
   }

   private static RenderType createArmorEntityGlint(String color, ResourceLocation texture) {
      RenderType renderLayer = RenderType.create(
         "armor_entity_glint_" + color,
         DefaultVertexFormat.POSITION_TEX,
         Mode.QUADS,
         256,
         CompositeState.builder()
            .setShaderState(RenderStateShard.RENDERTYPE_ARMOR_ENTITY_GLINT_SHADER)
            .setTextureState(new TextureStateShard(texture, true, false))
            .setWriteMaskState(RenderStateShard.COLOR_WRITE)
            .setCullState(RenderStateShard.NO_CULL)
            .setDepthTestState(RenderStateShard.EQUAL_DEPTH_TEST)
            .setTransparencyState(RenderStateShard.GLINT_TRANSPARENCY)
            .setTexturingState(RenderStateShard.ENTITY_GLINT_TEXTURING)
            .setLayeringState(RenderStateShard.VIEW_OFFSET_Z_LAYERING)
            .createCompositeState(false)
      );
      getEntityBuilders().put(renderLayer, new BufferBuilder(renderLayer.bufferSize()));
      return renderLayer;
   }

   private static RenderType createDirectGlint(String color, ResourceLocation texture) {
      RenderType renderLayer = RenderType.create(
         "glint_direct_" + color,
         DefaultVertexFormat.POSITION_TEX,
         Mode.QUADS,
         256,
         CompositeState.builder()
            .setShaderState(RenderStateShard.RENDERTYPE_GLINT_DIRECT_SHADER)
            .setTextureState(new TextureStateShard(texture, true, false))
            .setWriteMaskState(RenderStateShard.COLOR_WRITE)
            .setCullState(RenderStateShard.NO_CULL)
            .setDepthTestState(RenderStateShard.EQUAL_DEPTH_TEST)
            .setTransparencyState(RenderStateShard.GLINT_TRANSPARENCY)
            .setTexturingState(RenderStateShard.GLINT_TEXTURING)
            .createCompositeState(false)
      );
      getEntityBuilders().put(renderLayer, new BufferBuilder(renderLayer.bufferSize()));
      return renderLayer;
   }

   private static RenderType createDirectEntityGlint(String color, ResourceLocation texture) {
      RenderType renderLayer = RenderType.create(
         "entity_glint_direct_" + color,
         DefaultVertexFormat.POSITION_TEX,
         Mode.QUADS,
         256,
         CompositeState.builder()
            .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_GLINT_DIRECT_SHADER)
            .setTextureState(new TextureStateShard(texture, true, false))
            .setWriteMaskState(RenderStateShard.COLOR_WRITE)
            .setCullState(RenderStateShard.NO_CULL)
            .setDepthTestState(RenderStateShard.EQUAL_DEPTH_TEST)
            .setTransparencyState(RenderStateShard.GLINT_TRANSPARENCY)
            .setTexturingState(RenderStateShard.ENTITY_GLINT_TEXTURING)
            .setOutputState(RenderStateShard.ITEM_ENTITY_TARGET)
            .createCompositeState(false)
      );
      getEntityBuilders().put(renderLayer, new BufferBuilder(renderLayer.bufferSize()));
      return renderLayer;
   }

   private static SortedMap<RenderType, BufferBuilder> getEntityBuilders() {
      RenderBuffers renderBuffers = Minecraft.getInstance().renderBuffers();
      return renderBuffers.fixedBuffers;
   }
}
