package svenhjol.charm.feature.glint_coloring.client;

import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import svenhjol.charm.Charm;
import svenhjol.charm.charmony.feature.FeatureHolder;
import svenhjol.charm.feature.glint_coloring.GlintColoring;
import svenhjol.charm.feature.glint_coloring.GlintColoringClient;

public final class Handlers extends FeatureHolder<GlintColoringClient> {
    private static final ThreadLocal<DyeColor> ACTIVE_COLOR = new ThreadLocal<>();
    private final Map<DyeColor, Map<RenderType, RenderType>> coloredLayers = new EnumMap<>(DyeColor.class);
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

    public RenderType tintedGlint(RenderType original, DyeColor color) {
        if (color == null || color == DyeColor.PURPLE) return original;
        return coloredLayers.computeIfAbsent(color, ignored -> new IdentityHashMap<>())
            .computeIfAbsent(original, type -> recolor(type, color));
    }

    private static RenderType recolor(RenderType original, DyeColor color) {
        var setup = original.state;
        var bindings = new java.util.HashMap<>(setup.textures);
        var replacement = Charm.id("textures/misc/enchanted_glints/" + color.getSerializedName() + "_glint.png");
        bindings.replaceAll((key, binding) -> {
            var texture = binding.location();
            if (texture.equals(ItemFeatureRenderer.ENCHANTED_GLINT_ITEM) || texture.equals(ItemFeatureRenderer.ENCHANTED_GLINT_ARMOR)) {
                return new RenderSetup.TextureBinding(replacement, binding.sampler());
            }
            return binding;
        });
        var colored = new RenderSetup(setup.pipeline, setup.oitPipelineSet, bindings, setup.useLightmap, setup.useOverlay,
            setup.layeringTransform, setup.textureTransform, setup.outlineProperty, setup.outlineTextureName,
            setup.affectsCrumbling, setup.sortOnUpload, setup.forceSolidModelPhase);
        return RenderType.create(original.name + "_charm_" + color.getSerializedName(), colored);
    }
}
