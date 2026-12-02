package svenhjol.charmony_api.iface;

import java.util.List;
import net.minecraft.client.gui.screens.Screen;

public interface IInventoryTidyingBlacklistProvider {
   List<Class<? extends Screen>> getBlacklistedInventoryTidyingScreens();
}
