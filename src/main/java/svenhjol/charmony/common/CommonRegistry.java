package svenhjol.charmony.common;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.Supplier;
import svenhjol.charmony.network.ForgePackets;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import svenhjol.charmony.forge.CharmBiomeModifier;
import com.google.common.base.Suppliers;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.stats.RecipeBookSettings;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.entity.SpawnPlacements.SpawnPredicate;
import net.minecraft.world.entity.SpawnPlacements.Type;
import net.minecraft.world.entity.ai.behavior.GiveGiftToHero;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.FireBlock;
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
import svenhjol.charmony.block.CharmonyStairBlock;
import svenhjol.charmony.block.CharmonyWallHangingSignBlock;
import svenhjol.charmony.block.CharmonyWallSignBlock;
import svenhjol.charmony.helper.DispenserHelper;
import svenhjol.charmony.helper.EnumHelper;
import svenhjol.charmony.helper.TextHelper;
import svenhjol.charmony.iface.ICommonMod;
import svenhjol.charmony.iface.ICommonRegistry;
import svenhjol.charmony.iface.IFuelProvider;
import svenhjol.charmony.iface.IIgniteProvider;
import svenhjol.charmony.iface.ILog;
import svenhjol.charmony.iface.IPacketHandler;
import svenhjol.charmony.iface.IPacketRequest;
import svenhjol.charmony_api.iface.IVariantMaterial;
import svenhjol.charmony_api.iface.IVariantWoodMaterial;

public class CommonRegistry implements ICommonRegistry {
   private final String modId;
   private final ILog log;
   private final List<Runnable> setup = new ArrayList<>();
   private boolean setupFinished;

   public void finishRegistration() {
      setupFinished = true;
      setup.forEach(Runnable::run);
      setup.clear();
   }

   private void afterRegistration(Runnable action) {
      if (setupFinished) {
         action.run();
      } else {
         setup.add(action);
      }
   }

   private <T, R extends T> Supplier<R> register(ResourceKey<? extends Registry<T>> registry, String id, Supplier<R> factory) {
      var value = Suppliers.memoize(factory::get);
      var key = makeId(id);
      FMLJavaModLoadingContext.get().getModEventBus().addListener((RegisterEvent event) ->
         event.register(registry, key, value::get));
      return value;
   }

   public CommonRegistry(ICommonMod mod) {
      this.modId = mod.modId();
      this.log = mod.log();
   }

   @Override
   public ResourceLocation makeId(String id) {
      return !id.contains(":") ? new ResourceLocation(this.getModId(), id) : new ResourceLocation(id);
   }

   @Override
   public String getModId() {
      return this.modId;
   }

   @Override
   public ILog getLog() {
      return this.log;
   }

   @Override
   public <E extends Entity> void biomeSpawn(
      Predicate<Holder<Biome>> predicate, MobCategory category, Supplier<EntityType<E>> entity, int weight, int minGroupSize, int maxGroupSize
   ) {
      CharmBiomeModifier.addSpawn(predicate, category, entity, weight, minGroupSize, maxGroupSize);
   }

   @Override
   public void biomeAddition(String id, Predicate<Holder<Biome>> predicate, Decoration step, ResourceKey<PlacedFeature> feature) {
      CharmBiomeModifier.addFeature(predicate, step, feature);
   }

   @Override
   public <T extends Block> Supplier<T> block(String id, Supplier<T> supplier) {
      this.log.debug(this.getClass(), "Registering block " + id);
      return register(Registries.BLOCK, id, supplier);
   }

   @Override
   public <T extends BlockEntity, U extends Block> Supplier<BlockEntityType<T>> blockEntity(
      String id, Supplier<BlockEntitySupplier<T>> builder, List<Supplier<U>> blocks
   ) {
      this.log.debug(this.getClass(), "Registering block entity " + id);
      return register(Registries.BLOCK_ENTITY_TYPE, id, () ->
         BlockEntityType.Builder.of(builder.get(), blocks.stream().map(Supplier::get).toArray(Block[]::new)).build(null));
   }

   @Override
   public <T extends BlockEntity> Supplier<BlockEntityType<T>> blockEntity(String id, Supplier<BlockEntitySupplier<T>> builder) {
      return this.blockEntity(id, builder, List.of());
   }

   @Override
   public <T extends BlockEntity> void blockEntityBlocks(Supplier<BlockEntityType<T>> supplier, List<Supplier<? extends Block>> blocks) {
      afterRegistration(() -> {
         Set<Block> blockEntityBlocks = supplier.get().validBlocks;
         List<Block> mutable = new ArrayList<>(blockEntityBlocks);

         for (Supplier<? extends Block> blockSupplier : blocks) {
            Block block = blockSupplier.get();
            if (!mutable.contains(block)) {
               mutable.add(block);
            }
         }

         supplier.get().validBlocks = new HashSet<>(mutable);
      });
   }

   @Override
   public Supplier<BlockSetType> blockSetType(IVariantWoodMaterial material) {
      BlockSetType registered = BlockSetType.register(new BlockSetType(material.getSerializedName()));
      return () -> registered;
   }

   @Override
   public void brewingRecipe(Supplier<Potion> input, Supplier<Item> reagent, Supplier<Potion> output) {
      afterRegistration(() -> {
         PotionBrewing.addMix(input.get(), reagent.get(), output.get());
      });
   }

   @Override
   public <I extends ItemLike, D extends DispenseItemBehavior> Supplier<D> dispenserBehavior(Supplier<I> item, Supplier<D> dispenserBehavior) {
      var behavior = Suppliers.memoize(dispenserBehavior::get);
      afterRegistration(() -> DispenserBlock.registerBehavior(item.get(), behavior.get()));
      return behavior;
   }

   @Override
   public <T extends Enchantment> Supplier<T> enchantment(String id, Supplier<T> enchantment) {
      this.log.debug(this.getClass(), "Registering enchantment " + id);
      return register(Registries.ENCHANTMENT, id, enchantment);
   }

   @Override
   public <T extends Entity> Supplier<EntityType<T>> entity(String id, Supplier<Builder<T>> builder) {
      this.log.debug(this.getClass(), "Registering entity " + id);
      return register(Registries.ENTITY_TYPE, id, () -> builder.get().build(makeId(id).toString()));
   }

   @Override
   public <T extends LivingEntity> void entityAttributes(
      Supplier<EntityType<T>> entity, Supplier<net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder> builder
   ) {
      FMLJavaModLoadingContext.get().getModEventBus().addListener((EntityAttributeCreationEvent event) ->
         event.put(entity.get(), builder.get().build()));
   }

   @Override
   public <T extends Mob> void entitySpawnPlacement(Supplier<EntityType<T>> entity, Type placementType, Types heightmapType, SpawnPredicate<T> predicate) {
      afterRegistration(() -> SpawnPlacements.register(entity.get(), placementType, heightmapType, predicate));
   }

   @Override
   public <T extends IFuelProvider> void fuel(Supplier<T> provider) {
      MinecraftForge.EVENT_BUS.addListener((FurnaceFuelBurnTimeEvent event) -> {
         var supplied = provider.get();
         if (event.getItemStack().is(((ItemLike)supplied).asItem())) {
            event.setBurnTime(supplied.fuelTime());
         }
      });
   }

   @Override
   public <T extends IIgniteProvider> void ignite(Supplier<T> provider) {
      afterRegistration(() -> {
         T block = (T)provider.get();
         ((FireBlock)Blocks.FIRE).setFlammable((Block)block, block.igniteChance(), block.burnChance());
      });
   }

   @Override
   public <T extends Item> Supplier<T> item(String id, Supplier<T> supplier) {
      this.log.debug(this.getClass(), "Registering item " + id);
      return register(Registries.ITEM, id, supplier);
   }

   @Override
   public Supplier<LootItemFunctionType> lootFunctionType(String id, Supplier<LootItemFunctionType> supplier) {
      this.log.debug(this.getClass(), "Registering loot function type " + id);
      return register(Registries.LOOT_FUNCTION_TYPE, id, supplier);
   }

   @Override
   public <T extends MenuType<U>, U extends AbstractContainerMenu> Supplier<T> menuType(String id, Supplier<T> supplier) {
      this.log.debug(this.getClass(), "Registering menu type " + id);
      return register(Registries.MENU, id, supplier);
   }

   @Override
   public <T extends MobEffect> Supplier<T> mobEffect(String id, Supplier<T> supplier) {
      this.log.debug(this.getClass(), "Registering mob effect " + id);
      return register(Registries.MOB_EFFECT, id, supplier);
   }

   @Override
   public <T extends IPacketRequest, U extends IPacketHandler<T>> Supplier<ResourceLocation> packet(T packet, Supplier<U> handler) {
      ResourceLocation id = packet.id();
      this.log.debug(this.getClass(), "Registering packet " + id);
      ForgePackets.register(packet, handler);
      return () -> id;
   }

   @Override
   public Supplier<SimpleParticleType> particleType(String id, Supplier<SimpleParticleType> supplier) {
      this.log.debug(this.getClass(), "Registering particle type " + id);
      return register(Registries.PARTICLE_TYPE, id, supplier);
   }

   @Override
   public Supplier<PoiType> pointOfInterestType(String id, Supplier<PoiType> supplier) {
      var registered = register(Registries.POINT_OF_INTEREST_TYPE, id, supplier);
      afterRegistration(() -> {
         var key = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, makeId(id));
         var holder = BuiltInRegistries.POINT_OF_INTEREST_TYPE.getHolderOrThrow(key);
         PoiTypes.registerBlockStates(holder, registered.get().matchingStates());
      });
      return registered;
   }

   @Override
   public void pointOfInterestBlockStates(Supplier<PoiType> poiType, Supplier<List<BlockState>> states) {
      afterRegistration(() -> {
         ResourceKey<PoiType> resourceKey = (ResourceKey<PoiType>)BuiltInRegistries.POINT_OF_INTEREST_TYPE.getResourceKey(poiType.get()).orElseThrow();
         Reference<PoiType> holder = BuiltInRegistries.POINT_OF_INTEREST_TYPE.getHolderOrThrow(resourceKey);
         ArrayList<BlockState> blockStates = new ArrayList<>(((PoiType)holder.value()).matchingStates());
         blockStates.addAll(states.get());
         blockStates.forEach(state -> PoiTypes.TYPE_BY_STATE.put(state, holder.value()));
      });
   }

   @Override
   public Supplier<Potion> potion(String id, Supplier<Potion> supplier) {
      return register(Registries.POTION, id, supplier);
   }

   @Override
   public Supplier<RecipeBookType> recipeBookType(String id) {
      String upper = id.toUpperCase(Locale.ROOT);
      String capitalized = TextHelper.capitalize(id.toLowerCase(Locale.ROOT));
      RecipeBookType type = RecipeBookType.valueOf(upper);
      HashMap<RecipeBookType, Pair<String, String>> tagFields = new HashMap<>(RecipeBookSettings.TAG_FIELDS);
      tagFields.put(type, Pair.of("is" + capitalized + "GuiOpen", "is" + capitalized + "FilteringCraftable"));
      RecipeBookSettings.TAG_FIELDS = tagFields;
      return () -> type;
   }

   @Override
   public void recipeBookTypeEnum(String name) {
      RecipeBookType.create(name.toUpperCase(Locale.ROOT));
   }

   @Override
   public <S extends RecipeSerializer<T>, T extends Recipe<?>> Supplier<S> recipeSerializer(String id, Supplier<S> serializer) {
      this.log.debug(this.getClass(), "Registering recipe serializer " + id);
      return register(Registries.RECIPE_SERIALIZER, id, serializer);
   }

   @Override
   public <R extends Recipe<?>> Supplier<RecipeType<R>> recipeType(String id) {
      this.log.debug(this.getClass(), "Registering recipe type " + id);
      var key = makeId(id);
      return register(Registries.RECIPE_TYPE, id, () -> new RecipeType<R>() {
         @Override
         public String toString() {
            return key.toString();
         }
      });
   }

   @Override
   public <T extends SoundEvent> Supplier<T> soundEvent(String id, Supplier<T> supplier) {
      this.log.debug(this.getClass(), "Registering sound event " + id);
      return register(Registries.SOUND_EVENT, id, supplier);
   }

   @Override
   public Supplier<SoundEvent> soundEvent(String id) {
      if (id.contains(":")) {
         ResourceLocation res = new ResourceLocation(id);
         return this.soundEvent(res.getPath(), () -> SoundEvent.createVariableRangeEvent(res));
      } else {
         return this.soundEvent(id, () -> SoundEvent.createVariableRangeEvent(this.makeId(id)));
      }
   }

   @Override
   public <B extends StairBlock & IIgniteProvider, I extends BlockItem> Pair<Supplier<B>, Supplier<I>> stairsBlock(
      String id, IVariantMaterial material, Supplier<BlockState> state
   ) {
      this.log.debug(this.getClass(), "Registering stairs block " + id);
      Supplier<CharmonyStairBlock> block = this.block(id, () -> new CharmonyStairBlock(material, state.get()));
      Supplier<CharmonyStairBlock.BlockItem> item = this.item(id, () -> new CharmonyStairBlock.BlockItem(block));
      return Pair.of(() -> (B)block.get(), () -> (I)item.get());
   }

   @Override
   public <B extends Block, S extends Block> void strippable(Supplier<B> block, Supplier<S> strippedBlock) {
      afterRegistration(() -> {
         AxeItem.STRIPPABLES = new HashMap(AxeItem.STRIPPABLES);
         AxeItem.STRIPPABLES.put(block.get(), strippedBlock.get());
      });
   }

   @Override
   public <I extends Item, E extends EntityType<? extends Mob>> Supplier<I> spawnEggItem(
      String id, Supplier<E> entity, int primaryColor, int secondaryColor, Properties properties
   ) {
      Supplier<I> item = this.item(id, () -> (I)(new ForgeSpawnEggItem(entity, primaryColor, secondaryColor, properties)));
      this.dispenserBehavior(item, DispenserHelper::getDefaultDispenseBehavior);
      return item;
   }

   @Override
   public void villagerGift(String id) {
      afterRegistration(() -> {
         ResourceLocation res = this.makeId(id);
         VillagerProfession profession = (VillagerProfession)BuiltInRegistries.VILLAGER_PROFESSION.getOptional(res).orElseThrow();
         ResourceLocation lootTable = new ResourceLocation(res.getNamespace(), "gameplay/hero_of_the_village/" + res.getPath() + "_gift");
         GiveGiftToHero.GIFTS.put(profession, lootTable);
      });
   }

   @Override
   public <B extends Block> Supplier<VillagerProfession> villagerProfession(
      String professionId, String poitId, List<Supplier<B>> jobSiteBlocks, Supplier<SoundEvent> workSound
   ) {
      ResourceKey<PoiType> poitKey = ResourceKey.create(BuiltInRegistries.POINT_OF_INTEREST_TYPE.key(), this.makeId(poitId));
      var registered = register(Registries.VILLAGER_PROFESSION, professionId, () -> new VillagerProfession(
         makeId(professionId).toString(), holder -> holder.is(poitKey), holder -> holder.is(poitKey), ImmutableSet.of(),
         jobSiteBlocks.stream().map(Supplier::get).collect(ImmutableSet.toImmutableSet()), workSound.get()));
      afterRegistration(() -> VillagerTrades.TRADES.putIfAbsent(registered.get(), new Int2ObjectOpenHashMap<>()));
      return registered;
   }

   @Override
   public void villagerTrade(Supplier<VillagerProfession> supplier, int tier, Supplier<ItemListing> trade) {
      afterRegistration(() -> {
         VillagerProfession profession = supplier.get();
         Int2ObjectMap<List<ItemListing>> trades = this.getMutableTrades(profession);
         ((List)trades.get(tier)).add(trade.get());
         this.reassembleTrades(profession, trades);
      });
   }

   @Override
   public <W extends WallSignBlock, S extends SignBlock> Supplier<W> wallSignBlock(String id, IVariantWoodMaterial material, Supplier<S> drops, WoodType type) {
      this.log.debug(this.getClass(), "Registering wall sign block " + id);
      return this.block(id, () -> (W)new CharmonyWallSignBlock(material, drops.get(), type));
   }

   @Override
   public <W extends WallHangingSignBlock, S extends CeilingHangingSignBlock> Supplier<W> wallHangingSignBlock(
      String id, IVariantWoodMaterial material, Supplier<S> drops, WoodType type
   ) {
      this.log.debug(this.getClass(), "Registering wall hanging sign block " + id);
      return this.block(id, () -> (W)new CharmonyWallHangingSignBlock(material, drops.get(), type));
   }

   @Override
   public void removeVillagerTrade(VillagerProfession profession, int level, Predicate<ItemListing> match) {
      afterRegistration(() -> {
         Int2ObjectMap<List<ItemListing>> trades = this.getMutableTrades(profession);
         ((List)trades.get(level)).stream().filter(match).findFirst().ifPresent(trade -> {
            this.log.debug(this.getClass(), "Removing trade for profession " + profession.name() + ", level: " + level + ", trade: " + trade);
            ((List)trades.get(level)).remove(trade);
            this.reassembleTrades(profession, trades);
         });
      });
   }

   @Override
   public void wandererTrade(Supplier<ItemListing> supplier, boolean isRare) {
      afterRegistration(() -> {
         List<ItemListing> trades = NonNullList.create();
         int index = isRare ? 2 : 1;
         trades.addAll(Arrays.asList((ItemListing[])VillagerTrades.WANDERING_TRADER_TRADES.get(index)));
         trades.add(supplier.get());
         VillagerTrades.WANDERING_TRADER_TRADES.put(index, trades.toArray(new ItemListing[0]));
      });
   }

   @Override
   public <T extends WoodType> Supplier<T> woodType(String id, IVariantWoodMaterial material) {
      WoodType registered = WoodType.register(new WoodType(this.makeId(id).toString().replace(":", "_"), material.getBlockSetType()));
      return () -> (T)registered;
   }




   protected Int2ObjectMap<List<ItemListing>> getMutableTrades(VillagerProfession profession) {
      Int2ObjectMap<ItemListing[]> fixedTrades = (Int2ObjectMap<ItemListing[]>)VillagerTrades.TRADES.get(profession);
      Int2ObjectMap<List<ItemListing>> mutableTrades = new Int2ObjectOpenHashMap();

      for (int i = 1; i <= 5; i++) {
         mutableTrades.put(i, NonNullList.create());
      }

      fixedTrades.int2ObjectEntrySet().forEach(e -> Arrays.stream((ItemListing[])e.getValue()).forEach(a -> ((List)mutableTrades.get(e.getIntKey())).add(a)));
      return mutableTrades;
   }

   protected void reassembleTrades(VillagerProfession profession, Int2ObjectMap<List<ItemListing>> trades) {
      Int2ObjectMap<ItemListing[]> mappedTrades = new Int2ObjectOpenHashMap();
      trades.int2ObjectEntrySet().forEach(e -> mappedTrades.put(e.getIntKey(), e.getValue().toArray(ItemListing[]::new)));
      VillagerTrades.TRADES.put(profession, mappedTrades);
   }
}
