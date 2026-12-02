package svenhjol.charmony;

import java.util.List;
import svenhjol.charmony.client.ClientFeature;
import svenhjol.charmony.client.ClientMod;
import svenhjol.charmony.feature.colored_glints.ColoredGlintsClient;
import svenhjol.charmony.feature.custom_wood.CustomWoodClient;
import svenhjol.charmony.feature.recipes.RecipesClient;
import svenhjol.charmony.feature.variant_wood.VariantWoodClient;

public class CharmonyClient extends ClientMod {
   @Override
   public String modId() {
      return "charmony";
   }

   @Override
   public List<Class<? extends ClientFeature>> features() {
      return List.of(ColoredGlintsClient.class, CustomWoodClient.class, RecipesClient.class, VariantWoodClient.class);
   }
}
