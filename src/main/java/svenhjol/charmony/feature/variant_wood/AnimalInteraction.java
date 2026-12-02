package svenhjol.charmony.feature.variant_wood;

import javax.annotation.Nullable;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.horse.AbstractChestedHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.EntityHitResult;
import svenhjol.charmony.feature.variant_wood.block.VariantChestBlock;

public class AnimalInteraction {
   public static InteractionResult handle(Player player, Level level, InteractionHand hand, Entity entity, @Nullable EntityHitResult hitResult) {
      if (entity instanceof AbstractChestedHorse horse) {
         ItemStack held = player.getItemInHand(hand);
         Item item = held.getItem();
         Block block = Block.byItem(item);
         if (block instanceof VariantChestBlock && horse.isTamed() && !horse.hasChest() && !horse.isBaby()) {
            RandomSource random = horse.getRandom();
            horse.setChest(true);
            horse.playSound(SoundEvents.DONKEY_CHEST, 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
            if (!player.getAbilities().instabuild) {
               held.shrink(1);
            }

            horse.createInventory();
            return InteractionResult.sidedSuccess(level.isClientSide);
         }
      }

      return InteractionResult.PASS;
   }
}
