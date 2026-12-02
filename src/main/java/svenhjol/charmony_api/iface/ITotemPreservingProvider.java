package svenhjol.charmony_api.iface;

import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public interface ITotemPreservingProvider {
   List<ItemStack> getInventoryItemsForTotem(Player var1);

   void deleteInventoryItems(Player var1);
}
