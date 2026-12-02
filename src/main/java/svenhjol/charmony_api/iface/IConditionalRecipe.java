package svenhjol.charmony_api.iface;

import java.util.List;

public interface IConditionalRecipe {
   boolean test();

   List<String> recipes();
}
