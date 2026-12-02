package svenhjol.charmony_api.iface;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.level.block.state.BlockState;

public interface IQuickReplantProvider {
   List<Supplier<BlockState>> getHarvestableBlocks();
}
