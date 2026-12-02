package svenhjol.charm.feature.core.custom_wood.common;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.entity.BlockEntityType;
import svenhjol.charm.charmony.common.CommonFeature;
import svenhjol.charm.charmony.common.CommonRegistry.Register;
import svenhjol.charm.charmony.event.EntityUseEvent;
import svenhjol.charm.charmony.feature.RegisterHolder;
import svenhjol.charm.charmony.iface.CustomWoodMaterial;
import svenhjol.charm.feature.core.custom_wood.CustomWood;
import svenhjol.charm.feature.core.custom_wood.blocks.entity.CustomChestBlockEntity;
import svenhjol.charm.feature.core.custom_wood.blocks.entity.CustomTrappedChestBlockEntity;

import java.util.*;
import java.util.function.Supplier;

public final class Registers extends RegisterHolder<CustomWood> {
    public final Table<Supplier<? extends Item>, Supplier<ItemLike>, CustomType> itemCreativeTabs = HashBasedTable.create();
    public final Register<BlockEntityType<CustomChestBlockEntity>> chestBlockEntity;
    public final Register<BlockEntityType<CustomTrappedChestBlockEntity>> trappedChestBlockEntity;
    public final Map<CustomWoodMaterial, CustomWoodHolder> holders = new HashMap<>();

    public Registers(CustomWood feature) {
        super(feature);


        chestBlockEntity = feature.registry().blockEntity("variant_chest",
            () -> CustomChestBlockEntity::new);
        trappedChestBlockEntity = feature.registry().blockEntity("variant_trapped_chest",
            () -> CustomTrappedChestBlockEntity::new);
    }

    @Override
    public void onEnabled() {
        EntityUseEvent.INSTANCE.handle(feature().handlers::animalInteraction);
    }

    public void register(CommonFeature owner, CustomWoodDefinition definition) {
        holders.put(definition.material(), new CustomWoodHolder(feature(), owner, definition));
    }

    public Table<Supplier<? extends Item>, Supplier<ItemLike>, CustomType> getItemCreativeTabs() {
        return itemCreativeTabs;
    }

    public void addItemToCreativeTab(Supplier<? extends Item> item, Supplier<ItemLike> after, CustomType type) {
        itemCreativeTabs.put(item, after, type);
    }
}
