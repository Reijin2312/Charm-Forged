package svenhjol.charmony.helper;

import java.util.LinkedList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.tags.TagKey;

public class TagHelper {
   public static <T> List<T> getValues(Registry<T> registry, TagKey<T> tags) {
      List<T> items = new LinkedList<>();

      for (Holder<T> holder : registry.getTagOrEmpty(tags)) {
         items.add((T)holder.value());
      }

      return items;
   }
}
