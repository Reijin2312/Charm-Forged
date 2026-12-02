package svenhjol.charmony_api.iface;

import java.util.List;

public interface IWandererTradeProvider {
   default List<IWandererTrade> getWandererTrades() {
      return List.of();
   }

   default List<IWandererTrade> getRareWandererTrades() {
      return List.of();
   }
}
