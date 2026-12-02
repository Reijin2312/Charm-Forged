package svenhjol.charmony.feature.custom_wood;

import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import svenhjol.charmony.feature.custom_wood.registry.CustomBoat;
import svenhjol.charmony.feature.custom_wood.registry.CustomButton;
import svenhjol.charmony.feature.custom_wood.registry.CustomDoor;
import svenhjol.charmony.feature.custom_wood.registry.CustomFence;
import svenhjol.charmony.feature.custom_wood.registry.CustomGate;
import svenhjol.charmony.feature.custom_wood.registry.CustomHangingSign;
import svenhjol.charmony.feature.custom_wood.registry.CustomLeaves;
import svenhjol.charmony.feature.custom_wood.registry.CustomLogBlock;
import svenhjol.charmony.feature.custom_wood.registry.CustomPlanks;
import svenhjol.charmony.feature.custom_wood.registry.CustomPressurePlate;
import svenhjol.charmony.feature.custom_wood.registry.CustomSapling;
import svenhjol.charmony.feature.custom_wood.registry.CustomSign;
import svenhjol.charmony.feature.custom_wood.registry.CustomSlab;
import svenhjol.charmony.feature.custom_wood.registry.CustomStairs;
import svenhjol.charmony.feature.custom_wood.registry.CustomTrapdoor;
import svenhjol.charmony.feature.custom_wood.registry.CustomWoodBlock;
import svenhjol.charmony.iface.ICommonRegistry;
import svenhjol.charmony.iface.ICustomWoodDefinition;
import svenhjol.charmony_api.iface.IVariantWoodMaterial;

public class CustomWoodHolder {
   private final ICommonRegistry registry;
   private final IVariantWoodMaterial material;
   private CustomBoat boat;
   private CustomButton button;
   private CustomDoor door;
   private CustomFence fence;
   private CustomGate gate;
   private CustomHangingSign hangingSign;
   private CustomLeaves leaves;
   private CustomLogBlock log;
   private CustomPlanks planks;
   private CustomPressurePlate pressurePlate;
   private CustomSapling sapling;
   private CustomSign sign;
   private CustomSlab slab;
   private CustomStairs stairs;
   private CustomTrapdoor trapdoor;
   private CustomWoodBlock wood;

   public CustomWoodHolder(ICommonRegistry registry, ICustomWoodDefinition definition) {
      this.registry = registry;
      this.material = definition.getMaterial();
      if (definition.boat()) {
         this.boat = new CustomBoat(this);
      }

      if (definition.button()) {
         this.button = new CustomButton(this);
      }

      if (definition.door()) {
         this.door = new CustomDoor(this);
      }

      if (definition.fence()) {
         this.fence = new CustomFence(this);
      }

      if (definition.gate()) {
         this.gate = new CustomGate(this);
      }

      if (definition.hangingSign()) {
         this.hangingSign = new CustomHangingSign(this);
      }

      if (definition.leaves()) {
         this.leaves = new CustomLeaves(this);
      }

      if (definition.log()) {
         this.log = new CustomLogBlock(this);
      }

      if (definition.planks()) {
         this.planks = new CustomPlanks(this);
      }

      if (definition.pressurePlate()) {
         this.pressurePlate = new CustomPressurePlate(this);
      }

      if (definition.sapling()) {
         this.sapling = new CustomSapling(this);
      }

      if (definition.sign()) {
         this.sign = new CustomSign(this);
      }

      if (definition.slab()) {
         this.slab = new CustomSlab(this);
      }

      if (definition.stairs()) {
         this.getPlanks().ifPresent(planks -> this.stairs = new CustomStairs(this, planks));
      }

      if (definition.trapdoor()) {
         this.trapdoor = new CustomTrapdoor(this);
      }

      if (definition.wood()) {
         this.wood = new CustomWoodBlock(this);
      }
   }

   public void addCreativeTabItem(String name, Supplier<? extends Item> item) {
      CustomWoodHelper.addCreativeTabItem(this.getModId(), name, item);
   }

   public ICommonRegistry getRegistry() {
      return this.registry;
   }

   public IVariantWoodMaterial getMaterial() {
      return this.material;
   }

   public String getMaterialName() {
      return this.material.getSerializedName();
   }

   public WoodType getWoodType() {
      return this.material.getWoodType();
   }

   public BlockSetType getBlockSetType() {
      return this.material.getBlockSetType();
   }

   public String getModId() {
      return this.registry.getModId();
   }

   public Optional<CustomBoat> getBoat() {
      return Optional.ofNullable(this.boat);
   }

   public Optional<CustomButton> getButton() {
      return Optional.ofNullable(this.button);
   }

   public Optional<CustomDoor> getDoor() {
      return Optional.ofNullable(this.door);
   }

   public Optional<CustomFence> getFence() {
      return Optional.ofNullable(this.fence);
   }

   public Optional<CustomGate> getGate() {
      return Optional.ofNullable(this.gate);
   }

   public Optional<CustomHangingSign> getHangingSign() {
      return Optional.ofNullable(this.hangingSign);
   }

   public Optional<CustomLeaves> getLeaves() {
      return Optional.ofNullable(this.leaves);
   }

   public Optional<CustomLogBlock> getLog() {
      return Optional.ofNullable(this.log);
   }

   public Optional<CustomPlanks> getPlanks() {
      return Optional.ofNullable(this.planks);
   }

   public Optional<CustomPressurePlate> getPressurePlate() {
      return Optional.ofNullable(this.pressurePlate);
   }

   public Optional<CustomSapling> getSapling() {
      return Optional.ofNullable(this.sapling);
   }

   public Optional<CustomSign> getSign() {
      return Optional.ofNullable(this.sign);
   }

   public Optional<CustomSlab> getSlab() {
      return Optional.ofNullable(this.slab);
   }

   public Optional<CustomStairs> getStairs() {
      return Optional.ofNullable(this.stairs);
   }

   public Optional<CustomTrapdoor> getTrapdoor() {
      return Optional.ofNullable(this.trapdoor);
   }

   public Optional<CustomWoodBlock> getWood() {
      return Optional.ofNullable(this.wood);
   }
}
