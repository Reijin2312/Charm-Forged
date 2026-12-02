package svenhjol.charm.charmony.common.item;

import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;

public class CharmHangingSignItem extends HangingSignItem {
    public CharmHangingSignItem(CeilingHangingSignBlock hanging, WallHangingSignBlock wall, Properties properties) {
        super(hanging, wall, properties.stacksTo(16).useBlockDescriptionPrefix());
    }
}
