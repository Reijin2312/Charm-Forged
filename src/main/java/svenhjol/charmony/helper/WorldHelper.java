package svenhjol.charmony.helper;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;

public class WorldHelper {
   public static boolean isDay(Player player) {
      Level level = player.level();
      long dayTime = level.getDayTime() % 24000L;
      return dayTime >= 0L && dayTime < 12700L;
   }

   public static boolean isNight(Player player) {
      Level level = player.level();
      long dayTime = level.getDayTime() % 24000L;
      return dayTime >= 12700L;
   }

   public static boolean isThundering(Player player) {
      Level level = player.level();
      return level.isThundering();
   }

   public static boolean isOutside(Player player) {
      Level level = player.level();
      if (player.isUnderWater()) {
         return false;
      } else {
         int blocks = 24;
         int start = 1;
         BlockPos playerPos = player.blockPosition();
         if (level.canSeeSky(playerPos)) {
            return true;
         } else if (level.canSeeSkyFromBelowWater(playerPos)) {
            return true;
         } else {
            for (int i = start; i < start + blocks; i++) {
               BlockPos check = new BlockPos(playerPos.getX(), playerPos.getY() + i, playerPos.getZ());
               BlockState state = level.getBlockState(check);
               Block block = state.getBlock();
               if (!level.isEmptyBlock(check)
                  && !state.is(Blocks.GLASS)
                  && (!(block instanceof RotatedPillarBlock) || !state.is(BlockTags.LOGS))
                  && !(block instanceof LeavesBlock)
                  && !(block instanceof HugeMushroomBlock)
                  && !(block instanceof StemBlock)) {
                  if (level.canSeeSky(check)) {
                     return true;
                  }

                  if (level.canSeeSkyFromBelowWater(check)) {
                     return true;
                  }

                  if (state.canOcclude()) {
                     return false;
                  }
               }
            }

            return level.canSeeSky(playerPos.above(blocks));
         }
      }
   }

   public static float distanceFromGround(Player player, int check) {
      Level level = player.level();
      BlockPos pos = player.blockPosition();
      int playerHeight = pos.getY();
      List<BlockPos> samples = List.of(pos.east(check), pos.west(check), pos.north(check), pos.south(check));
      int avg = 0;

      for (BlockPos sample : samples) {
         avg += level.getHeight(Types.WORLD_SURFACE, sample.getX(), sample.getZ());
      }

      avg /= samples.size();
      return Math.max(0.0F, (float)(playerHeight - avg));
   }

   public static boolean isBelowSeaLevel(Player player) {
      Level level = player.level();
      return player.blockPosition().getY() < level.getSeaLevel();
   }

   public static double getDistanceSquared(BlockPos pos1, BlockPos pos2) {
      double d0 = pos1.getX();
      double d1 = pos1.getZ();
      double d2 = d0 - pos2.getX();
      double d3 = d1 - pos2.getZ();
      return d2 * d2 + d3 * d3;
   }
}
