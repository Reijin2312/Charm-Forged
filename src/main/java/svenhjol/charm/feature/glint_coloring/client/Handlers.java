package svenhjol.charm.feature.glint_coloring.client;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.OutputTarget;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import svenhjol.charm.Charm;
import svenhjol.charm.charmony.feature.FeatureHolder;
import svenhjol.charm.feature.glint_coloring.GlintColoring;
import svenhjol.charm.feature.glint_coloring.GlintColoringClient;

public final class Handlers extends FeatureHolder<GlintColoringClient> {
    private static final ThreadLocal<DyeColor> ACTIVE_COLOR = new ThreadLocal<>();
    private final Map<DyeColor, RenderType> itemLayers = new EnumMap<>(DyeColor.class);
    private final Map<DyeColor, RenderType> translucentLayers = new EnumMap<>(DyeColor.class);
    private final Map<DyeColor, RenderType> entityLayers = new EnumMap<>(DyeColor.class);
    private final Map<DyeColor, RenderType> armorLayers = new EnumMap<>(DyeColor.class);
    private boolean enabled;

    public Handlers(GlintColoringClient feature) {
        super(feature);
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public DyeColor colorFor(ItemStack stack) {
        return enabled && stack.hasFoil() ? GlintColoring.get(stack) : null;
    }

    public static DyeColor activeColor() {
        return ACTIVE_COLOR.get();
    }

    public static void setActiveColor(DyeColor color) {
        if (color == null) {
            ACTIVE_COLOR.remove();
        } else {
            ACTIVE_COLOR.set(color);
        }
    }

    public void registerBuffers(java.util.function.Consumer<RenderType> register) {
        var vanilla = net.minecraft.client.renderer.rendertype.RenderTypes.glint();
        for (var color : DyeColor.values()) {
            if (color == DyeColor.PURPLE) {
                continue;
            }
            register.accept(layer(itemLayers, color, vanilla, "item", TextureTransform.GLINT_TEXTURING, false, false));
            register.accept(layer(translucentLayers, color, vanilla, "translucent", TextureTransform.GLINT_TEXTURING, true, false));
            register.accept(layer(entityLayers, color, vanilla, "entity", TextureTransform.ENTITY_GLINT_TEXTURING, false, false));
            register.accept(layer(armorLayers, color, vanilla, "armor", TextureTransform.ARMOR_ENTITY_GLINT_TEXTURING, false, true));
        }
    }

    public RenderType itemGlint(RenderType original) {
        return layer(itemLayers, activeColor(), original, "item", TextureTransform.GLINT_TEXTURING, false, false);
    }

    public RenderType translucentGlint(RenderType original) {
        return layer(translucentLayers, activeColor(), original, "translucent", TextureTransform.GLINT_TEXTURING, true, false);
    }

    public RenderType entityGlint(RenderType original) {
        return layer(entityLayers, activeColor(), original, "entity", TextureTransform.ENTITY_GLINT_TEXTURING, false, false);
    }

    public RenderType armorGlint(RenderType original) {
        return layer(armorLayers, activeColor(), original, "armor", TextureTransform.ARMOR_ENTITY_GLINT_TEXTURING, false, true);
    }

    private static RenderType layer(Map<DyeColor, RenderType> cache, DyeColor color, RenderType original,
                                    String name, TextureTransform transform, boolean translucent, boolean armor) {
        if (color == null || color == DyeColor.PURPLE) {
            return original;
        }
        return cache.computeIfAbsent(color, dye -> {
            var colorName = dye.getSerializedName();
            var texture = Charm.id("textures/misc/enchanted_glints/" + colorName + "_glint.png");
            var setup = RenderSetup.builder(RenderPipelines.GLINT).withTexture("Sampler0", texture).setTextureTransform(transform);
            if (translucent) {
                setup.setOutputTarget(OutputTarget.ITEM_ENTITY_TARGET);
            }
            if (armor) {
                setup.setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING);
            }
            return RenderType.create("charm_glint_" + name + '_' + colorName, setup.createRenderSetup());
        });
    }
}
