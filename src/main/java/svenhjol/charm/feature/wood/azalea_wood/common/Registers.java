package svenhjol.charm.feature.wood.azalea_wood.common;

import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import svenhjol.charm.charmony.feature.RegisterHolder;
import svenhjol.charm.charmony.iface.CustomWoodMaterial;
import svenhjol.charm.feature.core.custom_wood.CustomWood;
import svenhjol.charm.feature.wood.azalea_wood.AzaleaWood;

import java.util.function.Supplier;

public final class Registers extends RegisterHolder<AzaleaWood> {
    public final Supplier<BlockSetType> blockSetType;
    public final Supplier<WoodType> woodType;
    public final Supplier<CustomWoodMaterial> material;

    public Registers(AzaleaWood feature) {
        super(feature);
        var registry = feature.registry();

        this.material = () -> Material.AZALEA;
        this.blockSetType = registry.blockSetType(material);
        this.woodType = registry.woodType(material);

        registry.declareRegistration(() -> CustomWood.register(feature, new WoodDefinition()));
    }

}
