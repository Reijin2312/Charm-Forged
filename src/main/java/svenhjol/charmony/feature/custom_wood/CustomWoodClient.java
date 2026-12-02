package svenhjol.charmony.feature.custom_wood;

import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.ChestBoatModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.properties.WoodType;
import svenhjol.charmony.client.ClientFeature;
import svenhjol.charmony.common.CommonFeature;
import svenhjol.charmony.iface.IClientRegistry;

public class CustomWoodClient extends ClientFeature {
   @Override
   public int priority() {
      return -10;
   }

   @Override
   public Class<? extends CommonFeature> commonFeature() {
      return CustomWood.class;
   }

   @Override
   public void register() {
      IClientRegistry registry = this.mod().registry();
      CustomWood.getHolders().forEach((material, holder) -> {
         String materialName = holder.getMaterialName();
         WoodType woodType = holder.getWoodType();
         holder.getBoat().ifPresent(boat -> {
            registry.modelLayer(() -> new ModelLayerLocation(this.mod().id("boat/" + materialName), "main"), BoatModel::createBodyModel);
            registry.modelLayer(() -> new ModelLayerLocation(this.mod().id("chest_boat/" + materialName), "main"), ChestBoatModel::createBodyModel);
         });
         holder.getSign().ifPresent(sign -> registry.signMaterial(() -> woodType));
      });
   }

   @Override
   public void runWhenEnabled() {
      IClientRegistry registry = this.mod().registry();
      CustomWoodHelper.getCreativeTabItems()
         .forEach(
            (mod, map) -> {
               CustomWoodHelper.BUILDING_BLOCKS
                  .forEach(
                     name -> Optional.ofNullable((Supplier)map.get(name))
                        .ifPresent(item -> registry.itemTab((Supplier)item, CreativeModeTabs.BUILDING_BLOCKS, Items.ACACIA_BUTTON))
                  );
               Optional.ofNullable(map.get("boats")).ifPresent(item -> registry.itemTab(item, CreativeModeTabs.TOOLS_AND_UTILITIES, Items.ACACIA_BOAT));
               Optional.ofNullable(map.get("chest_boats"))
                  .ifPresent(item -> registry.itemTab(item, CreativeModeTabs.TOOLS_AND_UTILITIES, Items.ACACIA_CHEST_BOAT));
               Optional.ofNullable(map.get("hanging_signs"))
                  .ifPresent(item -> registry.itemTab(item, CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.ACACIA_HANGING_SIGN));
               Optional.ofNullable(map.get("leaves")).ifPresent(item -> registry.itemTab(item, CreativeModeTabs.NATURAL_BLOCKS, Items.ACACIA_LEAVES));
               Optional.ofNullable(map.get("logs")).ifPresent(item -> registry.itemTab(item, CreativeModeTabs.NATURAL_BLOCKS, Items.ACACIA_LOG));
               Optional.ofNullable(map.get("saplings")).ifPresent(item -> registry.itemTab(item, CreativeModeTabs.NATURAL_BLOCKS, Items.ACACIA_SAPLING));
               Optional.ofNullable(map.get("signs")).ifPresent(item -> registry.itemTab(item, CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.ACACIA_SIGN));
            }
         );
   }
}
