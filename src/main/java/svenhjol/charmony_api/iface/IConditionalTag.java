package svenhjol.charmony_api.iface;

import java.util.List;
import java.util.Map;

public interface IConditionalTag {
   boolean test();

   Map<String, List<String>> resources();
}
