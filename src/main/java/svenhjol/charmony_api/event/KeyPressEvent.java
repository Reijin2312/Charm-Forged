package svenhjol.charmony_api.event;

public class KeyPressEvent extends CharmEvent<KeyPressEvent.Handler> {
   public static final KeyPressEvent INSTANCE = new KeyPressEvent();

   private KeyPressEvent() {
   }

   @FunctionalInterface
   public interface Handler {
      void run(String var1);
   }
}
