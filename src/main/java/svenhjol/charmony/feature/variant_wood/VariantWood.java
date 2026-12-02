package svenhjol.charmony.feature.variant_wood;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.world.entity.vehicle.Boat.Type;
import svenhjol.charmony.annotation.Configurable;
import svenhjol.charmony.common.CommonFeature;
import svenhjol.charmony.feature.variant_wood.entity.VariantChestBlockEntity;
import svenhjol.charmony.feature.variant_wood.entity.VariantTrappedChestBlockEntity;
import svenhjol.charmony.feature.variant_wood.registry.CustomBarrel;
import svenhjol.charmony.feature.variant_wood.registry.CustomBookshelf;
import svenhjol.charmony.feature.variant_wood.registry.CustomChest;
import svenhjol.charmony.feature.variant_wood.registry.CustomChiseledBookshelf;
import svenhjol.charmony.feature.variant_wood.registry.CustomLadder;
import svenhjol.charmony.feature.variant_wood.registry.CustomTrappedChest;
import svenhjol.charmony.iface.ICommonRegistry;
import svenhjol.charmony_api.CharmonyApi;
import svenhjol.charmony_api.event.EntityUseEvent;
import svenhjol.charmony_api.iface.IVariantMaterial;

public class VariantWood extends CommonFeature {
   static final Map<IVariantMaterial, CustomBarrel> BARRELS = new LinkedHashMap<>();
   static final Map<IVariantMaterial, CustomBookshelf> BOOKSHELVES = new LinkedHashMap<>();
   static final Map<IVariantMaterial, CustomChest> CHESTS = new LinkedHashMap<>();
   static final Map<IVariantMaterial, CustomChiseledBookshelf> CHISELED_BOOKSHELVES = new LinkedHashMap<>();
   static final Map<IVariantMaterial, CustomLadder> LADDERS = new LinkedHashMap<>();
   static final Map<IVariantMaterial, CustomTrappedChest> TRAPPED_CHESTS = new LinkedHashMap<>();
   @Configurable(name = "Variant barrels", description = "If true, enables barrels made from different kinds of wood.")
   public static boolean variantBarrels = true;
   @Configurable(name = "Variant bookshelves", description = "If true, enables bookshelves made from different kinds of wood.")
   public static boolean variantBookshelves = true;
   @Configurable(name = "Variant chests", description = "If true, enables chests made from different kinds of wood.")
   public static boolean variantChests = true;
   @Configurable(name = "Variant chiseled bookshelves", description = "If true, enables chiseled bookshelves made from different kinds of wood.")
   public static boolean variantChiseledBookshelves = true;
   @Configurable(name = "Variant ladders", description = "If true, enables ladders made from different kinds of wood.")
   public static boolean variantLadders = true;

   @Override
   public String description() {
      return "Variant wood features such as barrels, chests and ladders.";
   }

   @Override
   public int priority() {
      return 1;
   }

   @Override
   public void preRegister() {
      Type[] boatTypeValues = Type.values();
   }

   @Override
   public void register() {
      CustomChest.blockEntity = this.mod().registry().blockEntity("variant_chest", () -> VariantChestBlockEntity::new);
      CustomTrappedChest.blockEntity = this.mod().registry().blockEntity("variant_trapped_chest", () -> VariantTrappedChestBlockEntity::new);
      CharmonyApi.registerProvider(new VariantWoodDataProviders());
   }

   @Override
   public void runWhenEnabled() {
      EntityUseEvent.INSTANCE.handle(AnimalInteraction::handle);
   }

   public static void registerWood(ICommonRegistry registry, IVariantMaterial material) {
      BARRELS.put(material, new CustomBarrel(registry, material));
      BOOKSHELVES.put(material, new CustomBookshelf(registry, material));
      CHESTS.put(material, new CustomChest(registry, material));
      CHISELED_BOOKSHELVES.put(material, new CustomChiseledBookshelf(registry, material));
      LADDERS.put(material, new CustomLadder(registry, material));
      TRAPPED_CHESTS.put(material, new CustomTrappedChest(registry, material));
   }
}
