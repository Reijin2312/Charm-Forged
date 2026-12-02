package svenhjol.charmony.iface;

import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.entity.SpawnPlacements.SpawnPredicate;
import net.minecraft.world.entity.SpawnPlacements.Type;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.BlockEntitySupplier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import svenhjol.charmony_api.iface.IRegistry;
import svenhjol.charmony_api.iface.IVariantMaterial;
import svenhjol.charmony_api.iface.IVariantWoodMaterial;

public interface ICommonRegistry extends IRegistry {
   ResourceLocation makeId(String var1);

   String getModId();

   ILog getLog();

   <E extends Entity> void biomeSpawn(Predicate<Holder<Biome>> var1, MobCategory var2, Supplier<EntityType<E>> var3, int var4, int var5, int var6);

   void biomeAddition(String var1, Predicate<Holder<Biome>> var2, Decoration var3, ResourceKey<PlacedFeature> var4);

   <T extends Block> Supplier<T> block(String var1, Supplier<T> var2);

   <T extends BlockEntity> Supplier<BlockEntityType<T>> blockEntity(String var1, Supplier<BlockEntitySupplier<T>> var2);

   <T extends BlockEntity, U extends Block> Supplier<BlockEntityType<T>> blockEntity(String var1, Supplier<BlockEntitySupplier<T>> var2, List<Supplier<U>> var3);

   <T extends BlockEntity> void blockEntityBlocks(Supplier<BlockEntityType<T>> var1, List<Supplier<? extends Block>> var2);

   Supplier<BlockSetType> blockSetType(IVariantWoodMaterial var1);

   void brewingRecipe(Supplier<Potion> var1, Supplier<Item> var2, Supplier<Potion> var3);

   <I extends ItemLike, D extends DispenseItemBehavior> Supplier<D> dispenserBehavior(Supplier<I> var1, Supplier<D> var2);

   <T extends Enchantment> Supplier<T> enchantment(String var1, Supplier<T> var2);

   <T extends Entity> Supplier<EntityType<T>> entity(String var1, Supplier<Builder<T>> var2);

   <T extends LivingEntity> void entityAttributes(
      Supplier<EntityType<T>> var1, Supplier<net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder> var2
   );

   <T extends Mob> void entitySpawnPlacement(Supplier<EntityType<T>> var1, Type var2, Types var3, SpawnPredicate<T> var4);

   <T extends IFuelProvider> void fuel(Supplier<T> var1);

   <T extends IIgniteProvider> void ignite(Supplier<T> var1);

   <T extends Item> Supplier<T> item(String var1, Supplier<T> var2);

   Supplier<LootItemFunctionType> lootFunctionType(String var1, Supplier<LootItemFunctionType> var2);

   <T extends MenuType<U>, U extends AbstractContainerMenu> Supplier<T> menuType(String var1, Supplier<T> var2);

   <T extends MobEffect> Supplier<T> mobEffect(String var1, Supplier<T> var2);

   <T extends IPacketRequest, U extends IPacketHandler<T>> Supplier<ResourceLocation> packet(T var1, Supplier<U> var2);

   Supplier<SimpleParticleType> particleType(String var1, Supplier<SimpleParticleType> var2);

   Supplier<PoiType> pointOfInterestType(String var1, Supplier<PoiType> var2);

   void pointOfInterestBlockStates(Supplier<PoiType> var1, Supplier<List<BlockState>> var2);

   Supplier<RecipeBookType> recipeBookType(String var1);

   void recipeBookTypeEnum(String var1);

   <S extends RecipeSerializer<R>, R extends Recipe<?>> Supplier<S> recipeSerializer(String var1, Supplier<S> var2);

   <R extends Recipe<?>> Supplier<RecipeType<R>> recipeType(String var1);

   void removeVillagerTrade(VillagerProfession var1, int var2, Predicate<ItemListing> var3);

   <T extends SoundEvent> Supplier<T> soundEvent(String var1, Supplier<T> var2);

   Supplier<SoundEvent> soundEvent(String var1);

   <B extends StairBlock & IIgniteProvider, I extends BlockItem> Pair<Supplier<B>, Supplier<I>> stairsBlock(
      String var1, IVariantMaterial var2, Supplier<BlockState> var3
   );

   <B extends Block, S extends Block> void strippable(Supplier<B> var1, Supplier<S> var2);

   <I extends Item, E extends EntityType<? extends Mob>> Supplier<I> spawnEggItem(String var1, Supplier<E> var2, int var3, int var4, Properties var5);

   Supplier<Potion> potion(String var1, Supplier<Potion> var2);

   void villagerGift(String var1);

   <B extends Block> Supplier<VillagerProfession> villagerProfession(String var1, String var2, List<Supplier<B>> var3, Supplier<SoundEvent> var4);

   void villagerTrade(Supplier<VillagerProfession> var1, int var2, Supplier<ItemListing> var3);

   <W extends WallSignBlock, S extends SignBlock> Supplier<W> wallSignBlock(String var1, IVariantWoodMaterial var2, Supplier<S> var3, WoodType var4);

   <W extends WallHangingSignBlock, S extends CeilingHangingSignBlock> Supplier<W> wallHangingSignBlock(
      String var1, IVariantWoodMaterial var2, Supplier<S> var3, WoodType var4
   );

   void wandererTrade(Supplier<ItemListing> var1, boolean var2);

   <T extends WoodType> Supplier<T> woodType(String var1, IVariantWoodMaterial var2);
}
