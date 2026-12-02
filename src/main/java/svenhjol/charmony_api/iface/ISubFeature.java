package svenhjol.charmony_api.iface;

import java.util.List;
import java.util.function.BooleanSupplier;

public interface ISubFeature {
   <T extends IRegistry> void preRegister(T var1);

   default void register() {
   }

   boolean isEnabled();

   default List<BooleanSupplier> checks() {
      return List.of(() -> true);
   }

   default void runWhenEnabled() {
   }

   default void runWhenDisabled() {
   }
}
