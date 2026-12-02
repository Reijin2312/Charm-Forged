package svenhjol.charmony_api.iface;

import com.mojang.datafixers.util.Pair;
import java.util.List;
import net.minecraft.world.level.ItemLike;

public interface IGrindableItemProvider {
   List<Pair<ItemLike, ItemLike>> getItemGrindResults();
}
