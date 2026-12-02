package svenhjol.charm.feature.core.custom_wood.client;

import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;
import svenhjol.charm.charmony.iface.VariantMaterialHolder;
import svenhjol.charm.feature.core.custom_wood.blocks.entity.CustomChestBlockEntity;
import svenhjol.charm.feature.core.custom_wood.blocks.entity.CustomTrappedChestBlockEntity;

public class CustomBlockEntityRenderer<T extends CustomChestBlockEntity> extends ChestRenderer<T> {
    public CustomBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected SpriteId getCustomSprite(T blockEntity, ChestRenderState state) {
        if (!(blockEntity.getBlockState().getBlock() instanceof VariantMaterialHolder holder)) {
            return null;
        }
        var wood = holder.getMaterial();
        var type = blockEntity instanceof CustomTrappedChestBlockEntity ? "_trapped" : "_normal";
        var side = switch (state.type) {
            case SINGLE -> "";
            case LEFT -> "_left";
            case RIGHT -> "_right";
        };
        return Sheets.CHEST_MAPPER.apply(Identifier.fromNamespaceAndPath("charm", wood.getSerializedName() + type + side));
    }
}
