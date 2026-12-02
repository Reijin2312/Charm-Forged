package svenhjol.charmony.iface;

public interface ILog {
   void info(String var1, Object... var2);

   void info(Class<?> var1, String var2, Object... var3);

   void warn(String var1, Object... var2);

   void warn(Class<?> var1, String var2, Object... var3);

   void error(String var1, Object... var2);

   void error(Class<?> var1, String var2, Object... var3);

   void debug(Class<?> var1, String var2, Object... var3);

   default String makeMessage(Class<?> source, String message) {
      return "[" + source.getSimpleName() + "] " + message;
   }
}
