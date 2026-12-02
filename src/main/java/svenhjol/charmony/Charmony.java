package svenhjol.charmony;

import java.util.List;
import svenhjol.charmony.common.CommonFeature;
import svenhjol.charmony.common.CommonMod;
import svenhjol.charmony.feature.advancements.Advancements;
import svenhjol.charmony.feature.colored_glints.ColoredGlints;
import svenhjol.charmony.feature.custom_wood.CustomWood;
import svenhjol.charmony.feature.diagnostics.Diagnostics;
import svenhjol.charmony.feature.recipes.Recipes;
import svenhjol.charmony.feature.variant_pistons.VariantPistons;
import svenhjol.charmony.feature.variant_wood.VariantWood;

public class Charmony extends CommonMod {
   public static final String ID = "charmony";

   @Override
   public String modId() {
      return "charmony";
   }

   @Override
   public List<Class<? extends CommonFeature>> features() {
      return List.of(Advancements.class, ColoredGlints.class, CustomWood.class, Diagnostics.class, Recipes.class, VariantPistons.class, VariantWood.class);
   }
}
