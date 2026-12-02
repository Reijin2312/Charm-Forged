package svenhjol.charm.feature.coral_squids.client;

import net.minecraft.client.model.animal.squid.SquidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;

public class Model extends SquidModel {
    public Model(ModelPart root) {
        super(root);
    }

    protected static String createTentacleName(int i) {
        return "tentacle" + i;
    }

    public static LayerDefinition getTexturedModelData() {
        var meshDefinition = new MeshDefinition();
        var partDefinition = meshDefinition.getRoot();
        partDefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -4.0F, -3.0F, 6.0F, 8.0F, 6.0F), PartPose.offset(0.0F, 16.0F, 0.0F));
        var cubeListBuilder = CubeListBuilder.create().texOffs(48, 0).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 7.0F, 1.0F);

        for (int k = 0; k < 8; ++k) {
            var d = (double)k * 3.141592653589793D * 2.0D / 8.0D;
            var f = (float)Math.cos(d) * 2.5F;
            var h = (float)Math.sin(d) * 2.5F;
            d = (double)k * 3.141592653589793D * -2.0D / 8.0D + 1.5707963267948966D;
            var l = (float)d;
            partDefinition.addOrReplaceChild(createTentacleName(k), cubeListBuilder, PartPose.offsetAndRotation(f, 20.0F, h, 0.0F, l, 0.0F));
        }

        return LayerDefinition.create(meshDefinition, 64, 32);
    }
}
