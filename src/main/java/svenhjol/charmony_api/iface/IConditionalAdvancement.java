package svenhjol.charmony_api.iface;

import java.util.List;

public interface IConditionalAdvancement {
   boolean test();

   List<String> advancements();
}
