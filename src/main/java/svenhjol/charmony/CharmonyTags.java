package svenhjol.charmony;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class CharmonyTags {
   public static final TagKey<Block> BARRELS = TagKey.create(Registries.BLOCK, new ResourceLocation("charmony", "barrels"));
   public static final TagKey<Block> CHISELED_BOOKSHELVES = TagKey.create(Registries.BLOCK, new ResourceLocation("charmony", "chiseled_bookshelves"));
   public static final TagKey<Block> LADDERS = TagKey.create(Registries.BLOCK, new ResourceLocation("charmony", "ladders"));
   public static final TagKey<Block> MOVING_PISTONS = TagKey.create(Registries.BLOCK, new ResourceLocation("charmony", "moving_pistons"));
   public static final TagKey<Block> PISTONS = TagKey.create(Registries.BLOCK, new ResourceLocation("charmony", "pistons"));
   public static final TagKey<Block> PISTON_HEADS = TagKey.create(Registries.BLOCK, new ResourceLocation("charmony", "piston_heads"));
   public static final TagKey<Block> STICKY_PISTONS = TagKey.create(Registries.BLOCK, new ResourceLocation("charmony", "sticky_pistons"));
}
