package svenhjol.charmony.helper;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

public class GenericTradeOffers {
   public static <T extends ItemLike> ItemStack getStackFromList(RandomSource random, List<T> list, int baseCount, int extraCount) {
      if (!list.isEmpty()) {
         T value = (T)list.get(random.nextInt(list.size()));
         return new ItemStack(value, baseCount + random.nextInt(extraCount + 1));
      } else {
         throw new RuntimeException("List must be populated");
      }
   }

   public static ItemStack getStack(RandomSource random, ItemLike itemLike, int baseCount, int extraCount) {
      return new ItemStack(itemLike, baseCount + random.nextInt(extraCount + 1));
   }

   public static class EmeraldsForItems implements ItemListing {
      private final int villagerXp;
      private final int baseCost;
      private final int extraCost;
      private final int baseEmeralds;
      private final int extraEmeralds;
      private final int maxUses;
      private final ItemLike itemLike;

      public EmeraldsForItems(ItemLike itemLike, int baseCost, int baseEmeralds, int villagerXp, int maxUses) {
         this(itemLike, baseCost, 0, baseEmeralds, 0, villagerXp, maxUses);
      }

      public EmeraldsForItems(ItemLike itemLike, int baseCost, int extraCost, int baseEmeralds, int extraEmeralds, int villagerXp, int maxUses) {
         this.itemLike = itemLike;
         this.baseCost = baseCost;
         this.extraCost = extraCost;
         this.baseEmeralds = baseEmeralds;
         this.extraEmeralds = extraEmeralds;
         this.villagerXp = villagerXp;
         this.maxUses = maxUses;
      }

      @Nullable
      public MerchantOffer getOffer(Entity merchant, RandomSource random) {
         return new MerchantOffer(
            GenericTradeOffers.getStack(random, this.itemLike, this.baseCost, this.extraCost),
            GenericTradeOffers.getStack(random, Items.EMERALD, this.baseEmeralds, this.extraEmeralds),
            this.maxUses,
            this.villagerXp,
            0.05F
         );
      }
   }

   public static class EmeraldsForTag<T extends ItemLike> implements ItemListing {
      private final int villagerXp;
      private final int baseCost;
      private final int extraCost;
      private final int baseEmeralds;
      private final int extraEmeralds;
      private final int maxUses;
      private final TagKey<T> tag;

      public EmeraldsForTag(TagKey<T> tag, int baseCost, int baseEmeralds, int villagerXp, int maxUses) {
         this(tag, baseCost, 0, baseEmeralds, 0, villagerXp, maxUses);
      }

      public EmeraldsForTag(TagKey<T> tag, int baseCost, int extraCost, int baseEmeralds, int extraEmeralds, int villagerXp, int maxUses) {
         this.tag = tag;
         this.villagerXp = villagerXp;
         this.extraCost = extraCost;
         this.baseCost = baseCost;
         this.maxUses = maxUses;
         this.baseEmeralds = baseEmeralds;
         this.extraEmeralds = extraEmeralds;
      }

      @Nullable
      public MerchantOffer getOffer(Entity merchant, RandomSource random) {
         Level level = merchant.level();
         List<T> blocks = TagHelper.getValues(level.registryAccess().registryOrThrow(this.tag.registry()), this.tag);
         return blocks.isEmpty()
            ? null
            : new MerchantOffer(
               GenericTradeOffers.getStackFromList(random, blocks, this.baseCost, this.extraCost),
               GenericTradeOffers.getStack(random, Items.EMERALD, this.baseEmeralds, this.extraEmeralds),
               this.maxUses,
               this.villagerXp,
               0.05F
            );
      }
   }

   public static class EmeraldsForTwoTags<T extends ItemLike, U extends ItemLike> implements ItemListing {
      private final int villagerXp;
      private final int baseCost;
      private final int extraCost;
      private final int baseEmeralds;
      private final int extraEmeralds;
      private final int maxUses;
      private final TagKey<T> tag1;
      private final TagKey<U> tag2;

      public EmeraldsForTwoTags(TagKey<T> tag1, TagKey<U> tag2, int baseCost, int baseEmeralds, int villagerXp, int maxUses) {
         this(tag1, tag2, baseCost, 0, baseEmeralds, 0, villagerXp, maxUses);
      }

      public EmeraldsForTwoTags(TagKey<T> tag1, TagKey<U> tag2, int baseCost, int extraCost, int baseEmeralds, int extraEmeralds, int villagerXp, int maxUses) {
         this.tag1 = tag1;
         this.tag2 = tag2;
         this.villagerXp = villagerXp;
         this.extraCost = extraCost;
         this.baseCost = baseCost;
         this.maxUses = maxUses;
         this.baseEmeralds = baseEmeralds;
         this.extraEmeralds = extraEmeralds;
      }

      @Nullable
      public MerchantOffer getOffer(Entity merchant, RandomSource random) {
         Level level = merchant.level();
         List<T> values1 = TagHelper.getValues(level.registryAccess().registryOrThrow(this.tag1.registry()), this.tag1);
         List<U> values2 = TagHelper.getValues(level.registryAccess().registryOrThrow(this.tag2.registry()), this.tag2);
         return !values1.isEmpty() && !values2.isEmpty()
            ? new MerchantOffer(
               GenericTradeOffers.getStackFromList(random, values1, this.baseCost, this.extraCost),
               GenericTradeOffers.getStackFromList(random, values2, this.baseCost, this.extraCost),
               GenericTradeOffers.getStack(random, Items.EMERALD, this.baseEmeralds, this.extraEmeralds),
               this.maxUses,
               this.villagerXp,
               0.05F
            )
            : null;
      }
   }

   public static class ItemsForEmeralds implements ItemListing {
      private final int villagerXp;
      private final int baseItems;
      private final int extraItems;
      private final int baseEmeralds;
      private final int extraEmeralds;
      private final int maxUses;
      private final ItemLike itemLike;

      public ItemsForEmeralds(ItemLike itemLike, int baseEmeralds, int baseItems, int villagerXp, int maxUses) {
         this(itemLike, baseEmeralds, 0, baseItems, 0, villagerXp, maxUses);
      }

      public ItemsForEmeralds(ItemLike itemLike, int baseEmeralds, int extraEmeralds, int baseItems, int extraItems, int villagerXp, int maxUses) {
         this.itemLike = itemLike;
         this.baseItems = baseItems;
         this.extraItems = extraItems;
         this.baseEmeralds = baseEmeralds;
         this.extraEmeralds = extraEmeralds;
         this.villagerXp = villagerXp;
         this.maxUses = maxUses;
      }

      @Nullable
      public MerchantOffer getOffer(Entity merchant, RandomSource random) {
         return new MerchantOffer(
            GenericTradeOffers.getStack(random, Items.EMERALD, this.baseEmeralds, this.extraEmeralds),
            GenericTradeOffers.getStack(random, this.itemLike, this.baseItems, this.extraItems),
            this.maxUses,
            this.villagerXp,
            0.05F
         );
      }
   }

   public static class ItemsForItems implements ItemListing {
      private final int villagerXp;
      private final int baseInput;
      private final int extraInput;
      private final int baseOutput;
      private final int extraOutput;
      private final int maxUses;
      private final ItemLike inputItem;
      private final ItemLike outputItem;

      public ItemsForItems(ItemLike inputItem, ItemLike outputItem, int baseInput, int baseOutput, int villagerXp, int maxUses) {
         this(inputItem, outputItem, baseInput, 0, baseOutput, 0, villagerXp, maxUses);
      }

      public ItemsForItems(ItemLike inputItem, ItemLike outputItem, int baseInput, int extraInput, int baseOutput, int extraOutput, int villagerXp, int maxUses) {
         this.inputItem = inputItem;
         this.outputItem = outputItem;
         this.baseInput = baseInput;
         this.extraInput = extraInput;
         this.baseOutput = baseOutput;
         this.extraOutput = extraOutput;
         this.villagerXp = villagerXp;
         this.maxUses = maxUses;
      }

      @Nullable
      public MerchantOffer getOffer(Entity merchant, RandomSource random) {
         return new MerchantOffer(
            GenericTradeOffers.getStack(random, this.inputItem, this.baseInput, this.extraInput),
            GenericTradeOffers.getStack(random, this.outputItem, this.baseOutput, this.extraOutput),
            this.maxUses,
            this.villagerXp,
            0.05F
         );
      }
   }

   public static class TagForEmeralds<T extends ItemLike> implements ItemListing {
      private final int villagerXp;
      private final int baseItems;
      private final int extraItems;
      private final int baseEmeralds;
      private final int extraEmeralds;
      private final int maxUses;
      private final TagKey<T> tag;

      public TagForEmeralds(TagKey<T> tag, int baseEmeralds, int baseItems, int villagerXp, int maxUses) {
         this(tag, baseEmeralds, 0, baseItems, 0, villagerXp, maxUses);
      }

      public TagForEmeralds(TagKey<T> tag, int baseEmeralds, int extraEmeralds, int baseItems, int extraItems, int villagerXp, int maxUses) {
         this.tag = tag;
         this.baseItems = baseItems;
         this.extraItems = extraItems;
         this.baseEmeralds = baseEmeralds;
         this.extraEmeralds = extraEmeralds;
         this.villagerXp = villagerXp;
         this.maxUses = maxUses;
      }

      @Nullable
      public MerchantOffer getOffer(Entity merchant, RandomSource random) {
         Level level = merchant.level();
         List<T> blocks = TagHelper.getValues(level.registryAccess().registryOrThrow(this.tag.registry()), this.tag);
         return new MerchantOffer(
            GenericTradeOffers.getStack(random, Items.EMERALD, this.baseEmeralds, this.extraEmeralds),
            GenericTradeOffers.getStackFromList(random, blocks, this.baseItems, this.extraItems),
            this.maxUses,
            this.villagerXp,
            0.05F
         );
      }
   }
}
