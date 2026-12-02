package svenhjol.charmony_api.event;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public abstract class CharmEvent<T> {
   private Map<T, Integer> handlers = new LinkedHashMap<>();

   public List<T> getHandlers() {
      return new LinkedList<>(this.handlers.keySet());
   }

   public void handle(T handler) {
      this.handle(handler, 0);
   }

   public void handle(T handler, int priority) {
      this.handlers.put(handler, priority);
      this.sortByPriority();
   }

   private void sortByPriority() {
      Map<T, Integer> sorted = new LinkedHashMap<>();
      ArrayList<Entry<T, Integer>> entries = new ArrayList<>(this.handlers.entrySet());
      entries.sort(Entry.comparingByValue());

      for (Entry<T, Integer> entry : entries) {
         sorted.put(entry.getKey(), entry.getValue());
      }

      this.handlers = sorted;
   }
}
