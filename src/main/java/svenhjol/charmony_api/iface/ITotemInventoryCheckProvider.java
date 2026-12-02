package svenhjol.charmony_api.iface;

import java.util.Optional;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import svenhjol.charmony_api.enums.TotemType;

public interface ITotemInventoryCheckProvider {
   Optional<ItemStack> findTotemFromInventory(Player var1, TotemType var2);
}
