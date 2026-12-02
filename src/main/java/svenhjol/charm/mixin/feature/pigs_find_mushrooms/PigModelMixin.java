package svenhjol.charm.mixin.feature.pigs_find_mushrooms;

import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.animal.pig.PigModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import svenhjol.charm.feature.pigs_find_mushrooms.PigsFindMushroomsClient;

@Mixin(PigModel.class)
public abstract class PigModelMixin extends QuadrupedModel<LivingEntityRenderState> {
    protected PigModelMixin(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(LivingEntityRenderState state) {
        super.setupAnim(state);
        var animation = state.getRenderData(PigsFindMushroomsClient.MUSHROOM_ANIMATION);
        if (animation != null && animation.x() > 0) {
            head.y += animation.x() * 6.0f;
            head.xRot = animation.y();
        }
    }
}
