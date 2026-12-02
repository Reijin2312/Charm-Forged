package svenhjol.charm.charmony.common;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.advancements.triggers.CriterionTrigger;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.behavior.GiveGiftToHero;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import svenhjol.charm.charmony.common.villages.TradeListings;
import svenhjol.charm.charmony.common.villages.TradeListings.ItemListing;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.BlockTransformers;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.stateproviders.CopyPropertiesProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedStateProvider;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import svenhjol.charm.charmony.Feature;
import svenhjol.charm.charmony.network.CharmPayloads;
import svenhjol.charm.charmony.Log;
import svenhjol.charm.charmony.common.block.CharmStairBlock;
import svenhjol.charm.charmony.common.block.CharmWallHangingSignBlock;
import svenhjol.charm.charmony.common.block.CharmWallSignBlock;
import svenhjol.charm.charmony.common.deferred.DeferredPotionMix;
import svenhjol.charm.charmony.common.dispenser.ConditionalDispenseItemBehavior;
import svenhjol.charm.charmony.common.helper.DispenserHelper;
import svenhjol.charm.charmony.helper.ConfigHelper;
import svenhjol.charm.charmony.helper.EnumHelper;
import svenhjol.charm.charmony.helper.TextHelper;
import svenhjol.charm.charmony.iface.CustomMaterial;
import svenhjol.charm.charmony.iface.CustomWoodMaterial;
import svenhjol.charm.charmony.iface.FuelProvider;
import svenhjol.charm.charmony.iface.IgniteProvider;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;


@SuppressWarnings({"unused", "UnusedReturnValue", "UnnecessaryLocalVariable"})
public final class CommonRegistry implements svenhjol.charm.charmony.Registry {
    private static final Map<ItemLike, List<ConditionalDispenseItemBehavior>> CONDITIONAL_DISPENSER_BEHAVIORS = new HashMap<>();
    private final CommonLoader loader;
    private final Log log;

    private final IEventBus modBus;
    private final Map<Supplier<? extends Block>, Supplier<? extends Block>> stripping = new java.util.LinkedHashMap<>();
    private final Map<ResourceKey<? extends Registry<?>>, List<Runnable>> registryEntries = new HashMap<>();
    private final List<BiConsumer<Holder<Biome>, ModifiableBiomeInfo.BiomeInfo.Builder>> biomeSpawns = new ArrayList<>();
    private final List<FeatureAddition> biomeFeatures = new ArrayList<>();

    public CommonRegistry(CommonLoader loader, IEventBus modBus) {
        this.modBus = modBus;
        modBus.addListener(this::registerEntries);
        modBus.addListener(this::registerStripping);
        this.loader = loader;
        this.log = new Log(loader.id(), "CommonRegistry");
    }

    @Override
    public String id() {
        return this.loader.id();
    }

    @Override
    public Identifier id(String path) {
        return loader.id(path);
    }

    public Register<Holder<Attribute>> attribute(String id, Supplier<Attribute> supplier) {
        return new Register<>(Registries.ATTRIBUTE, () -> {
            log("Attribute " + id);
            return Registry.registerForHolder(BuiltInRegistries.ATTRIBUTE, id(id), supplier.get());
        });
    }

    public <E extends Entity> void biomeSpawn(Predicate<Holder<Biome>> predicate, MobCategory category, Supplier<EntityType<E>> entity, int weight, int minGroupSize, int maxGroupSize) {
        biomeSpawns.add((biome, builder) -> {
            if (predicate.test(biome)) {
                builder.getMobSpawnSettings().addSpawn(entity.get(), category, weight, net.minecraft.util.valueproviders.UniformInt.of(minGroupSize, maxGroupSize));
            }
        });
    }

    public void biomeAddition(String id, Predicate<Holder<Biome>> predicate, GenerationStep.Decoration step, ResourceKey<PlacedFeature> feature) {
        log("Biome addition " + id);
        biomeFeatures.add(new FeatureAddition(predicate, step, feature));
    }

    public void modifyBiome(Holder<Biome> biome, ModifiableBiomeInfo.BiomeInfo.Builder builder, Holder<PlacedFeature> placedFeature) {
        for (var spawn : biomeSpawns) {
            spawn.accept(biome, builder);
        }
        for (var addition : biomeFeatures) {
            if (placedFeature.is(addition.feature()) && addition.biomes().test(biome)) {
                builder.getGenerationSettings().addFeature(addition.step(), placedFeature);
            }
        }
    }

    private record FeatureAddition(Predicate<Holder<Biome>> biomes, GenerationStep.Decoration step, ResourceKey<PlacedFeature> feature) {}

    public void modifyItemComponents(java.util.function.Consumer<net.neoforged.neoforge.event.ModifyDefaultComponentsEvent> listener) {
        modBus.addListener(listener);
    }

    public void criterionTrigger(String id, CriterionTrigger<?> trigger) {
        modBus.addListener((RegisterEvent event) ->
            event.register(Registries.TRIGGER_TYPE, id(id), () -> trigger));
    }

    public <B extends Block> Register<B> block(String id, Function<ResourceKey<Block>, B> factory) {
        return new Register<>(Registries.BLOCK, () -> {
            log("Block " + id);
            var key = ResourceKey.create(Registries.BLOCK, id(id));
            return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(key));
        });
    }

    @SuppressWarnings("DataFlowIssue")
    public <T extends BlockEntity, U extends Block> Register<BlockEntityType<T>> blockEntity(String id, Supplier<BlockEntityType.BlockEntitySupplier<T>> builder, List<Supplier<U>> blocks) {
        return new Register<>(Registries.BLOCK_ENTITY_TYPE, () -> {
            log("Block entity " + id);
            var builderToAdd = builder.get();
            var blocksToAdd = blocks.stream().<Block>map(Supplier::get).collect(java.util.stream.Collectors.toUnmodifiableSet());

            return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id(id),
                new BlockEntityType<T>(builderToAdd, blocksToAdd));
        });
    }

    public <T extends BlockEntity> Register<BlockEntityType<T>> blockEntity(String id, Supplier<BlockEntityType.BlockEntitySupplier<T>> builder) {
        return blockEntity(id, builder, List.of());
    }

    /**
     * May be run late. Use this to conditionally add blocks to a block entity if the feature is enabled.
     */
    public <T extends BlockEntity> void blockEntityBlocks(Supplier<BlockEntityType<T>> supplier, List<Supplier<? extends Block>> blocks) {
        loader.afterRegistration(() -> addValidBlocks(supplier.get(), blocks));
    }

    private void addValidBlocks(BlockEntityType<?> blockEntity, List<Supplier<? extends Block>> blocks) {
        var blockEntityBlocks = blockEntity.validBlocks;
        List<Block> mutable = new ArrayList<>(blockEntityBlocks);

        for (Supplier<? extends Block> blockSupplier : blocks) {
            var block = blockSupplier.get();
            if (!mutable.contains(block)) {
                mutable.add(block);
            }
        }

        if (ConfigHelper.isDevEnvironment()) {
            var key = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(blockEntity);
            log("Blocks for block entity " + key + ": " + mutable);
        }
        blockEntity.validBlocks = new HashSet<>(mutable);
    }

    public Register<BlockSetType> blockSetType(Supplier<CustomWoodMaterial> material) {
        return new Register<>(() -> {
            var materialName = material.get().getSerializedName();
            log("Block set type " + materialName);
            return BlockSetType.register(new BlockSetType(materialName));
        });
    }

    public <T extends CustomPacketPayload> void clientPacketSender(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
        CharmPayloads.toServer(type, codec);
    }
    
    public <I extends ItemLike, C extends ConditionalDispenseItemBehavior> void conditionalDispenserBehavior(Supplier<I> itemSupplier, Supplier<C> behaviorSupplier) {
        loader.registerDeferred(() -> {
            var item = itemSupplier.get();
            var behavior = behaviorSupplier.get();
            CONDITIONAL_DISPENSER_BEHAVIORS.computeIfAbsent(item, a -> new ArrayList<>()).add(behavior);
        });
    }
    
    public static Map<ItemLike, List<ConditionalDispenseItemBehavior>> conditionalDispenserBehaviors() {
        return CONDITIONAL_DISPENSER_BEHAVIORS;
    }

    public <T> Register<DataComponentType<T>> dataComponent(String id, Supplier<UnaryOperator<DataComponentType.Builder<T>>> dataComponent) {
        return new Register<>(Registries.DATA_COMPONENT_TYPE, () -> {
            var res = id(id);
            log("Data component " + id);
            return DataComponents.register(res.toString(), dataComponent.get());
        });
    }

    public <I extends ItemLike, D extends DispenseItemBehavior> void dispenserBehavior(Supplier<I> itemSupplier, Supplier<D> behaviorSupplier) {
        loader.registerDeferred(() -> {
            var item = itemSupplier.get();
            var behavior = behaviorSupplier.get();
            DispenserBlock.registerBehavior(item, behavior);
        });
    }

    public ResourceKey<Enchantment> enchantment(String name) {
        return ResourceKey.create(Registries.ENCHANTMENT, id(name));
    }

    public <T extends Entity> Register<EntityType<T>> entity(String id, Supplier<EntityType.Builder<T>> builder) {
        return new Register<>(Registries.ENTITY_TYPE, () -> {
            log("Entity " + id);
            return Registry.register(BuiltInRegistries.ENTITY_TYPE, id(id), builder.get().build(ResourceKey.create(Registries.ENTITY_TYPE, id(id))));
        });
    }

    public <T extends LivingEntity> void entityAttribute(Supplier<EntityType<T>> entity, Supplier<Holder<Attribute>> attribute) {
        modBus.addListener((EntityAttributeModificationEvent event) -> event.add(entity.get(), attribute.get()));
    }

    public <T extends LivingEntity> void entityAttributes(Supplier<EntityType<T>> entity, Supplier<AttributeSupplier.Builder> builder) {
        modBus.addListener((EntityAttributeCreationEvent event) -> event.put(entity.get(), builder.get().build()));
    }

    public <T extends Mob> void entitySpawnPlacement(Supplier<EntityType<T>> entity, SpawnPlacementType placementType,
                                                     Heightmap.Types heightmapType, SpawnPlacements.SpawnPredicate<T> predicate) {
        modBus.addListener((RegisterSpawnPlacementsEvent event) ->
            event.register(entity.get(), placementType, heightmapType, predicate, RegisterSpawnPlacementsEvent.Operation.REPLACE));
    }

    public <T extends FuelProvider> void fuel(Supplier<T> provider) {
        modifyItemComponents(event -> {
            var fuel = provider.get();
            event.modify((ItemLike)fuel, (builder, context, key) -> builder.set(
                net.minecraft.core.component.DataComponents.COOKING_FUEL,
                new net.minecraft.world.item.component.CookingFuel(
                    new net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt.Constant(fuel.fuelTime()),
                    new net.minecraft.world.level.storage.loot.providers.number.floats.ResolvableFloat.Constant(1.0F))));
        });
    }

    public <T extends IgniteProvider> void ignite(Supplier<T> provider) {
        loader.registerDeferred(() -> {
            var block = provider.get();
            ((FireBlock) Blocks.FIRE).setFlammable((Block)block, block.igniteChance(), block.burnChance());
        });
    }

    public <I extends Item> Register<I> item(String id, Function<Item.Properties, I> factory) {
        return new Register<>(Registries.ITEM, () -> {
            log("Item " + id);
            var key = ResourceKey.create(Registries.ITEM, id(id));
            return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(new Item.Properties().setId(key)));
        });
    }

    private void log(String message) {
        log.debug("Registering " + TextHelper.uncapitalize(message));
    }

    public ResourceKey<LootTable> lootTable(String name) {
        return ResourceKey.create(Registries.LOOT_TABLE, id(name));
    }

    public <T> Register<MemoryModuleType<T>> memoryModuleType(String id) {
        return memoryModuleType(id, () -> new MemoryModuleType<>(Optional.empty()));
    }

    public <T> Register<MemoryModuleType<T>> memoryModuleType(String id, Supplier<MemoryModuleType<T>> supplier) {
        return new Register<>(Registries.MEMORY_MODULE_TYPE, () -> {
            log("Memory module type " + id);
            return Registry.register(BuiltInRegistries.MEMORY_MODULE_TYPE, id(id), supplier.get());
        });
    }

    public <T extends MenuType<U>, U extends AbstractContainerMenu> Register<T> menuType(String id, Supplier<T> supplier) {
        return new Register<>(Registries.MENU, () -> {
            log("Menu type " + id);
            return Registry.register(BuiltInRegistries.MENU, id(id), supplier.get());
        });
    }

    public Register<Holder<MobEffect>> mobEffect(String id, Supplier<MobEffect> supplier) {
        return new Register<>(Registries.MOB_EFFECT, () -> {
            log("Mob effect " + id);
            return Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, id(id), supplier.get());
        });
    }

    public <T extends CustomPacketPayload> void packetReceiver(CustomPacketPayload.Type<T> type, Supplier<BiConsumer<Player, T>> handler) {
        CharmPayloads.serverHandler(type, handler);
    }

    public <T extends CustomPacketPayload> void serverPacketSender(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
        CharmPayloads.toClient(type, codec);
    }

    public Register<SimpleParticleType> particleType(String id, Supplier<SimpleParticleType> supplier) {
        return new Register<>(Registries.PARTICLE_TYPE, () -> {
            log("Particle type " + id);
            return Registry.register(BuiltInRegistries.PARTICLE_TYPE, id(id), supplier.get());
        });
    }

    public Register<PoiType> pointOfInterestType(String id, Supplier<PoiType> supplier) {
        return new Register<>(Registries.POINT_OF_INTEREST_TYPE, () -> {
            log("Point of interest type " + id);
            return Registry.register(BuiltInRegistries.POINT_OF_INTEREST_TYPE, id(id), supplier.get());
        });
    }

    public void pointOfInterestBlockStates(Supplier<PoiType> poiType, Supplier<List<BlockState>> states) {
        loader.registerDeferred(() -> {
            var resourceKey = BuiltInRegistries.POINT_OF_INTEREST_TYPE.getResourceKey(poiType.get()).orElseThrow();
            var holder = BuiltInRegistries.POINT_OF_INTEREST_TYPE.getOrThrow(resourceKey);
            var blockStates = new ArrayList<>(holder.value().matchingStates());
            blockStates.addAll(states.get());
            blockStates.forEach(state -> PoiTypes.TYPE_BY_STATE.put(state, holder));
            log("Point of interest block states for " + resourceKey);
        });
    }

    public Register<Holder<Potion>> potion(String id, Supplier<Potion> supplier) {
        return new Register<>(Registries.POTION, () -> {
            log("Potion " + id);
            return Registry.registerForHolder(BuiltInRegistries.POTION, id(id), supplier.get());
        });
    }

    public void declareRegistration(Runnable declaration) {
        loader.declareRegistration(declaration);
    }

    public Register<RecipeBookCategory> recipeBookCategory(String id) {
        return new Register<>(Registries.RECIPE_BOOK_CATEGORY,
            () -> Registry.register(BuiltInRegistries.RECIPE_BOOK_CATEGORY, id(id), new RecipeBookCategory()));
    }

    public <S extends RecipeSerializer<T>, T extends Recipe<?>> Register<S> recipeSerializer(String id, Supplier<S> supplier) {
        return new Register<>(Registries.RECIPE_SERIALIZER, () -> {
            log("Recipe serializer " + id);
            return Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, id(id), supplier.get());
        });
    }

    public <R extends Recipe<?>> Register<RecipeType<R>> recipeType(String id) {
        return new Register<>(Registries.RECIPE_TYPE, () -> {
            log("Recipe type " + id);
            var res = id(id);
            var recipe = Registry.register(BuiltInRegistries.RECIPE_TYPE, res, new RecipeType<R>() {
                @Override
                public String toString() {
                    return res.toString();
                }
            });
            return recipe;
        });
    }

    public <T extends SoundEvent> Register<T> soundEvent(String id, Supplier<T> supplier) {
        return new Register<>(Registries.SOUND_EVENT, () -> {
            log("Sound event " + id);
            return Registry.register(BuiltInRegistries.SOUND_EVENT, id(id), supplier.get());
        });
    }

    public Register<SoundEvent> soundEvent(String id) {
        if (id.contains(":")) {
            var res = Identifier.parse(id);
            return soundEvent(res.getPath(), () -> SoundEvent.createVariableRangeEvent(res));
        } else {
            return soundEvent(id, () -> SoundEvent.createVariableRangeEvent(id(id)));
        }
    }

    public <I extends Item, E extends EntityType<? extends Mob>> Register<SpawnEggItem> spawnEggItem(String id, Supplier<E> entity, int primaryColor, int secondaryColor, Item.Properties properties) {
        var item = item(id, itemProperties -> new SpawnEggItem(itemProperties.spawnEgg(entity.get())));
        dispenserBehavior(item, DispenserHelper::getDefaultDispenseBehavior);
        return item;
    }

    public <B extends StairBlock & IgniteProvider, I extends BlockItem> Pair<Register<CharmStairBlock>, Register<CharmStairBlock.BlockItem>> stairsBlock(String id, Supplier<CustomMaterial> material, Supplier<BlockState> state) {
        var block = block(id, key -> new CharmStairBlock(material.get(), state.get(), key));
        var item = item(id, properties -> new CharmStairBlock.BlockItem(block, properties));
        return Pair.of(block, item);
    }

    public <B extends Block, S extends Block> void strippable(Supplier<B> block, Supplier<S> strippedBlock) {
        stripping.put(block, strippedBlock);
    }

    private void registerStripping(net.neoforged.neoforge.event.ModifyDefaultComponentsEvent event) {
        event.modifyMatching((item, components) -> {
            var transformer = components.get(DataComponents.BLOCK_TRANSFORMER);
            return transformer != null && transformer.is(BlockTransformers.AXE);
        }, (builder, context, key) -> {
            var original = context.getOrThrow(BlockTransformers.AXE);
            var rules = new ArrayList<>(original.value().transforms());
            var custom = RuleBasedStateProvider.builder();
            stripping.forEach((source, target) -> custom.ifTrueThenProvide(
                BlockPredicate.matchesBlocks(source.get()), new CopyPropertiesProvider(target.get())));
            if (!stripping.isEmpty()) {
                rules.add(BlockTransformer.BlockTransformData.builder(custom.build())
                    .sound(net.minecraft.sounds.SoundEvents.AXE_STRIP)
                    .build());
                builder.set(DataComponents.BLOCK_TRANSFORMER, Holder.direct(new BlockTransformer(List.copyOf(rules))));
            }
        });
    }

    public <S extends Structure> Supplier<StructureType<S>> structure(String id, Supplier<MapCodec<S>> codec) {
        return new Register<>(Registries.STRUCTURE_TYPE, () -> {
            log("Structure " + id);
            StructureType<S> registered = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, id(id).toString(), codec::get);
            return registered;
        });
    }

    public Supplier<StructurePieceType> structurePiece(String id, Supplier<StructurePieceType> piece) {
        return new Register<>(Registries.STRUCTURE_PIECE, () -> {
            log.debug("Structure piece " + id);
            var registered = Registry.register(BuiltInRegistries.STRUCTURE_PIECE, id(id), piece.get());
            return registered;
        });
    }

    public void villagerGift(String id) {
        loader.registerDeferred(() -> {
            log("Villager gift " + id);
            var res = id(id);
            var lootTableName = res.getNamespace() + ":gameplay/hero_of_the_village/" + res.getPath() + "_gift";
            var lootTable = lootTable(lootTableName);
            var professionKey = ResourceKey.create(Registries.VILLAGER_PROFESSION, res);
            if (BuiltInRegistries.VILLAGER_PROFESSION.containsKey(professionKey)) {
                var gifts = new HashMap<>(GiveGiftToHero.GIFTS);
                gifts.put(professionKey, lootTable);
                GiveGiftToHero.GIFTS = gifts;
            }
        });
    }

    public <B extends Block> Supplier<Optional<VillagerProfession>> villagerProfession(Feature feature, String professionId,
                                                                                       String poitId, List<Supplier<B>> jobSiteBlocks,
                                                                                       Supplier<SoundEvent> workSound) {
        return new Register<>(Registries.VILLAGER_PROFESSION, () -> {
            if (!feature.isEnabled()) {
                log.warnIfDebug("Villager profession " + professionId + " is disabled");
                return Optional.empty();
            }

            log("Villager profession " + professionId + " with POIT " + poitId);
            var res = id(professionId);
            var poitKey = ResourceKey.create(BuiltInRegistries.POINT_OF_INTEREST_TYPE.key(), id(poitId));
            var jobSites = jobSiteBlocks.stream().map(b -> (Block)b.get()).collect(ImmutableSet.toImmutableSet());
            var registered = Registry.register(BuiltInRegistries.VILLAGER_PROFESSION, res, new VillagerProfession(
                Component.translatable("entity.minecraft.villager." + res.toShortLanguageKey()),
                holder -> holder.is(poitKey),
                holder -> holder.is(poitKey),
                ImmutableSet.of(),
                jobSites,
                workSound.get(),
                new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<>()
            ));
            return Optional.of(registered);
        });
    }

    /**
     * May be run late. Use this to conditionally add villager trades if the feature is enabled.
     */
    public void villagerTrade(Supplier<VillagerProfession> supplier, int tier, Supplier<ItemListing> trade) {
        var profession = BuiltInRegistries.VILLAGER_PROFESSION.getResourceKey(supplier.get()).orElseThrow();
        villagerTrade(profession, tier, trade);
    }

    public void villagerTrade(ResourceKey<VillagerProfession> profession, int tier, Supplier<ItemListing> trade) {
        TradeListings.register(profession, tier, trade);
    }

    public <W extends WallHangingSignBlock, S extends CeilingHangingSignBlock> Register<CharmWallHangingSignBlock> wallHangingSignBlock(String id, CustomWoodMaterial material, Supplier<S> drops, WoodType type) {
        return block(id, key -> new CharmWallHangingSignBlock(material, drops.get(), type, key));
    }

    public <W extends WallSignBlock, S extends SignBlock> Register<CharmWallSignBlock> wallSignBlock(String id, CustomWoodMaterial material, Supplier<S> drops, WoodType type) {
        return block(id, key -> new CharmWallSignBlock(material, drops.get(), type, key));
    }

    /**
     * May be run late. Use this to conditionally add trades to a wandering trade if the feature is enabled.
     */
    public void wandererTrade(Supplier<TradeListings.ItemListing> supplier, boolean isRare) {
        TradeListings.registerWanderingTrade(supplier, isRare);
    }

    public Register<WoodType> woodType(Supplier<CustomWoodMaterial> material) {
        return new Register<>(() -> {
            var materialName = material.get().getSerializedName();
            log("Wood type " + materialName);
            return WoodType.register(new WoodType(
                id(materialName).toString().replace(":", "_"),
                material.get().blockSetType()));
        });
    }

    private void registerEntries(RegisterEvent event) {
        var entries = registryEntries.remove(event.getRegistryKey());
        if (entries != null) {
            entries.forEach(Runnable::run);
        }
    }

    public class Register<R> implements Supplier<R> {
        private final Supplier<R> supplier;
        private R instance;

        public Register(Supplier<R> supplier) {
            this.supplier = supplier;
            loader.registerDeferred(this::get);
        }

        public Register(ResourceKey<? extends Registry<?>> key, Supplier<R> supplier) {
            this.supplier = supplier;
            registryEntries.computeIfAbsent(key, ignored -> new ArrayList<>()).add(this::get);
        }

        public R get() {
            if (instance == null) {
                instance = supplier.get();
            }
            return instance;
        }
    }

    public static class Late {

    }
}
