package svenhjol.charm.feature.core.custom_wood.holders;

import net.minecraft.core.dispenser.BoatDispenseItemBehavior;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.entity.vehicle.boat.ChestBoat;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.Item;
import svenhjol.charm.feature.core.custom_wood.common.CustomType;
import svenhjol.charm.feature.core.custom_wood.common.CustomWoodHolder;

import java.util.function.Supplier;

public class BoatHolder {
    public final Supplier<EntityType<Boat>> boatEntity;
    public final Supplier<EntityType<ChestBoat>> chestBoatEntity;
    public final Supplier<BoatItem> boat;
    public final Supplier<BoatItem> chestBoat;

    public BoatHolder(CustomWoodHolder holder) {
        var registry = holder.ownerRegistry();
        var material = holder.getMaterialName();
        var boatId = material + "_boat";
        var chestBoatId = material + "_chest_boat";

        boatEntity = registry.entity(boatId, () -> EntityType.Builder.<Boat>of(
                (type, level) -> new Boat(type, level, this::boatItem), MobCategory.MISC)
            .noLootTable().sized(1.375f, 0.5625f).eyeHeight(0.5625f).clientTrackingRange(10));
        chestBoatEntity = registry.entity(chestBoatId, () -> EntityType.Builder.<ChestBoat>of(
                (type, level) -> new ChestBoat(type, level, this::chestBoatItem), MobCategory.MISC)
            .noLootTable().sized(1.375f, 0.5625f).eyeHeight(0.5625f).clientTrackingRange(10));

        boat = registry.item(boatId, properties -> new BoatItem(boatEntity.get(), properties.stacksTo(1)));
        chestBoat = registry.item(chestBoatId, properties -> new BoatItem(chestBoatEntity.get(), properties.stacksTo(1)));

        registry.dispenserBehavior(boat, () -> new BoatDispenseItemBehavior(boatEntity.get()));
        registry.dispenserBehavior(chestBoat, () -> new BoatDispenseItemBehavior(chestBoatEntity.get()));
        holder.addItemToCreativeTab(chestBoat, CustomType.CHEST_BOAT);
        holder.addItemToCreativeTab(boat, CustomType.BOAT);
    }

    private Item boatItem() {
        return boat.get();
    }

    private Item chestBoatItem() {
        return chestBoat.get();
    }
}
