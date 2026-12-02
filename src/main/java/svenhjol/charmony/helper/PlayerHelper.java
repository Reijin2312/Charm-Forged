package svenhjol.charmony.helper;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class PlayerHelper {
   public static List<Player> getPlayersInRange(Level level, BlockPos pos, double range) {
      return level.getEntitiesOfClass(Player.class, new AABB(pos).inflate(range));
   }
}
