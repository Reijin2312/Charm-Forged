package svenhjol.charm.feature.mooblooms.client;

import net.minecraft.client.model.animal.cow.CowModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FlowerBedBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.CowRenderState;
import net.minecraft.resources.Identifier;
import svenhjol.charm.feature.mooblooms.common.FlowerBlockState;
import svenhjol.charm.feature.mooblooms.common.Moobloom;

public final class EntityRenderer extends MobRenderer<Moobloom, EntityRenderer.MoobloomState, CowModel> {
    private static final BlockDisplayContext FLOWER_DISPLAY = BlockDisplayContext.create();
    private final BlockModelResolver blockModels;

    public EntityRenderer(EntityRendererProvider.Context context, CowModel model) {
        super(context, model, 0.7f);
        this.blockModels = context.getBlockModelResolver();
        this.addLayer(new FlowerRenderer(this));
    }

    @Override
    public MoobloomState createRenderState() {
        return new MoobloomState();
    }

    @Override
    public void extractRenderState(Moobloom entity, MoobloomState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.texture = entity.getMoobloomTexture();
        state.flower = entity.getMoobloomType().getFlower();
        state.pollinated = entity.isPollinated();
        var flowerBlock = state.flower.getBlockState();
        if (state.flower == FlowerBlockState.PINK_PETALS && state.pollinated) {
            flowerBlock = flowerBlock.setValue(FlowerBedBlock.AMOUNT, 4);
        } else if (state.flower == FlowerBlockState.SUNFLOWER) {
            flowerBlock = flowerBlock.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER);
        }
        blockModels.update(state.flowerModel, flowerBlock, FLOWER_DISPLAY);
    }

    @Override
    public Identifier getTextureLocation(MoobloomState state) {
        return state.texture;
    }

    static final class MoobloomState extends CowRenderState {
        private Identifier texture;
        FlowerBlockState flower;
        final BlockModelRenderState flowerModel = new BlockModelRenderState();
        boolean pollinated;
    }
}
