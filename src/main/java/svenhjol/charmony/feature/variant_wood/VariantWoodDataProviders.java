package svenhjol.charmony.feature.variant_wood;

import java.util.ArrayList;
import java.util.List;
import svenhjol.charmony_api.iface.IConditionalRecipe;
import svenhjol.charmony_api.iface.IConditionalRecipeProvider;

public class VariantWoodDataProviders implements IConditionalRecipeProvider {
   public List<IConditionalRecipe> getRecipeConditions() {
      return List.of(new IConditionalRecipe() {
         public boolean test() {
            return VariantWood.variantBarrels;
         }

         public List<String> recipes() {
            return VariantWood.BARRELS.keySet().stream().map(material -> material.getSerializedName() + "_barrel").toList();
         }
      }, new IConditionalRecipe() {
         public boolean test() {
            return VariantWood.variantBookshelves;
         }

         public List<String> recipes() {
            return VariantWood.BOOKSHELVES.keySet().stream().map(material -> material.getSerializedName() + "_bookshelf").toList();
         }
      }, new IConditionalRecipe() {
         public boolean test() {
            return VariantWood.variantChests;
         }

         public List<String> recipes() {
            List<String> out = new ArrayList<>();
            VariantWood.CHESTS.keySet().forEach(material -> {
               out.add(material.getSerializedName() + "_chest");
               out.add(material.getSerializedName() + "_trapped_chest");
            });
            return out;
         }
      }, new IConditionalRecipe() {
         public boolean test() {
            return VariantWood.variantChiseledBookshelves;
         }

         public List<String> recipes() {
            return VariantWood.CHISELED_BOOKSHELVES.keySet().stream().map(material -> material.getSerializedName() + "_chiseled_bookshelf").toList();
         }
      }, new IConditionalRecipe() {
         public boolean test() {
            return VariantWood.variantLadders;
         }

         public List<String> recipes() {
            return VariantWood.LADDERS.keySet().stream().map(material -> material.getSerializedName() + "_ladders").toList();
         }
      });
   }
}
