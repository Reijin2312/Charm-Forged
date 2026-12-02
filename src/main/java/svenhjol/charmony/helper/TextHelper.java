package svenhjol.charmony.helper;

import com.google.common.base.CaseFormat;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class TextHelper {
   public static Component empty() {
      return Component.empty();
   }

   public static MutableComponent literal(String string) {
      return Component.literal(string);
   }

   public static MutableComponent translatable(String string) {
      return Component.translatable(string);
   }

   public static MutableComponent translatable(String string, Object... objects) {
      return Component.translatable(string, objects);
   }

   public static String snakeToUpperCamel(String string) {
      return CaseFormat.LOWER_UNDERSCORE.to(CaseFormat.UPPER_CAMEL, string);
   }

   public static String upperCamelToSnake(String string) {
      return CaseFormat.UPPER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, string);
   }

   public static String featureName(String string) {
      String snake = upperCamelToSnake(string);
      String first = snake.substring(0, 1);
      return first + snake.replace("_", " ").substring(1);
   }

   public static String capitalize(String string) {
      return string != null && !string.isEmpty() ? string.substring(0, 1).toUpperCase() + string.substring(1) : string;
   }

   public static String splitOverLines(String string) {
      return splitOverLines(string, 20);
   }

   public static String splitOverLines(String string, int lineLength) {
      StringBuilder out = new StringBuilder();
      int lineSize = 0;

      for (int i = 0; i < string.length(); i++) {
         char currentChar = string.charAt(i);
         if (lineSize++ >= lineLength && currentChar == ' ' && string.length() - i > 4) {
            currentChar = '\n';
            lineSize = 0;
         }

         out.append(currentChar);
      }

      return out.toString();
   }

   public static String createRegexFromGlob(String glob) {
      StringBuilder out = new StringBuilder();

      for (int i = 0; i < glob.length(); i++) {
         char c = glob.charAt(i);
         switch (c) {
            case '*':
               out.append(".*");
               break;
            case '.':
               out.append("\\.");
               break;
            case '?':
               out.append(".");
               break;
            case '\\':
               out.append("\\\\");
               break;
            default:
               out.append(c);
         }
      }

      return out.toString();
   }
}
