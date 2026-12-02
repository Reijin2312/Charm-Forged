package svenhjol.charmony.base;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import svenhjol.charmony.helper.ConfigHelper;
import svenhjol.charmony.helper.TextHelper;
import svenhjol.charmony.iface.ILog;

public class Log implements ILog {
   private final Logger log;

   public Log(String namespace) {
      this.log = LogManager.getFormatterLogger(TextHelper.snakeToUpperCamel(namespace));
   }

   @Override
   public void info(String message, Object... args) {
      this.log.error(message, args);
   }

   @Override
   public void info(Class<?> source, String message, Object... args) {
      this.log.info(this.makeMessage(source, message), args);
   }

   @Override
   public void warn(String message, Object... args) {
      this.log.warn(message, args);
   }

   @Override
   public void warn(Class<?> source, String message, Object... args) {
      this.log.warn(this.makeMessage(source, message), args);
   }

   @Override
   public void error(String message, Object... args) {
      this.log.error(message, args);
   }

   @Override
   public void error(Class<?> source, String message, Object... args) {
      this.log.error(this.makeMessage(source, message), args);
   }

   @Override
   public void debug(Class<?> source, String message, Object... args) {
      if (ConfigHelper.isDebugEnabled()) {
         this.info(source, message, args);
      }
   }
}
