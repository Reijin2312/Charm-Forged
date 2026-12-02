package svenhjol.charmony.helper;

import net.minecraft.core.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.gameevent.GameEvent;

public class DispenserHelper {
   public static DefaultDispenseItemBehavior getDefaultDispenseBehavior() {
      return new DefaultDispenseItemBehavior() {
         public ItemStack execute(BlockSource blockSource, ItemStack itemStack) {
            Direction direction = (Direction)blockSource.getBlockState().getValue(DispenserBlock.FACING);
            EntityType<?> entityType = ((SpawnEggItem)itemStack.getItem()).getType(itemStack.getTag());

            try {
               entityType.spawn(
                  blockSource.getLevel(), itemStack, null, blockSource.getPos().relative(direction), MobSpawnType.DISPENSER, direction != Direction.UP, false
               );
            } catch (Exception var6) {
               LOGGER.error("Error while dispensing spawn egg from dispenser at {}", blockSource.getPos(), var6);
               return ItemStack.EMPTY;
            }

            itemStack.shrink(1);
            blockSource.getLevel().gameEvent(null, GameEvent.ENTITY_PLACE, blockSource.getPos());
            return itemStack;
         }
      };
   }
}
