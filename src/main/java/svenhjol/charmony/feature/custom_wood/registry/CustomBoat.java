package svenhjol.charmony.feature.custom_wood.registry;

import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.core.dispenser.BoatDispenseItemBehavior;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.vehicle.Boat.Type;
import svenhjol.charmony.feature.custom_wood.CustomWoodHelper;
import svenhjol.charmony.feature.custom_wood.CustomWoodHolder;
import svenhjol.charmony.helper.EnumHelper;
import svenhjol.charmony.item.CharmonyBoatItem;

public class CustomBoat {
   public final Supplier<CharmonyBoatItem> boat;
   public final Supplier<CharmonyBoatItem> chestBoat;

   public CustomBoat(CustomWoodHolder holder) {
      String modId = holder.getModId();
      String materialName = holder.getMaterialName();
      String moddedMaterialName = (holder.getModId() + "_" + materialName).toUpperCase(Locale.ROOT);
      Type boatType = EnumHelper.getValueOrDefault(() -> Type.valueOf(moddedMaterialName), Type.OAK);
      this.boat = holder.getRegistry().item(materialName + "_boat", () -> new CharmonyBoatItem(false, boatType));
      this.chestBoat = holder.getRegistry().item(materialName + "_chest_boat", () -> new CharmonyBoatItem(true, boatType));
      CustomWoodHelper.setItemForBoat(boatType, this.boat);
      CustomWoodHelper.setItemForChestBoat(boatType, this.chestBoat);
      CustomWoodHelper.setPlanksForBoat(boatType, new ResourceLocation(modId, materialName + "_planks"));
      holder.getRegistry().dispenserBehavior(this.boat, () -> new BoatDispenseItemBehavior(boatType));
      holder.getRegistry().dispenserBehavior(this.chestBoat, () -> new BoatDispenseItemBehavior(boatType, true));
      holder.addCreativeTabItem("boats", this.boat);
      holder.addCreativeTabItem("chest_boats", this.chestBoat);
   }
}
