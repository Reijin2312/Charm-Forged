package svenhjol.charmony.feature.custom_wood.registry;

import com.mojang.datafixers.util.Pair;
import java.util.function.Supplier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.StairBlock;
import svenhjol.charmony.feature.custom_wood.CustomWoodHolder;

public class CustomStairs {
   public final Supplier<? extends StairBlock> block;
   public final Supplier<? extends BlockItem> item;

   public CustomStairs(CustomWoodHolder holder, CustomPlanks planks) {
      String id = holder.getMaterialName() + "_stairs";
      Pair stairs = holder.getRegistry().stairsBlock(id, holder.getMaterial(), () -> planks.block.get().defaultBlockState());
      holder.getRegistry().ignite((Supplier)stairs.getFirst());
      this.block = (Supplier<? extends StairBlock>)stairs.getFirst();
      this.item = (Supplier<? extends BlockItem>)stairs.getSecond();
      holder.addCreativeTabItem("stairs", this.item);
   }
}
