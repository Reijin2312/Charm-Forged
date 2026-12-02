package svenhjol.charmony.client;

import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.resource.PathPackResources;
import net.minecraft.client.RecipeBookCategories;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleEngine.SpriteParticleRegistration;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.item.ItemPropertyFunction;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.properties.WoodType;
import svenhjol.charmony.helper.EnumHelper;
import svenhjol.charmony.iface.IClientMod;
import svenhjol.charmony.iface.IClientRegistry;
import svenhjol.charmony.iface.ILog;

public class ClientRegistry implements IClientRegistry {
   private final IClientMod mod;
   private final IEventBus modBus;
   private final List<Runnable> setup = new java.util.ArrayList<>();

   public void finishRegistration() {
      setup.forEach(Runnable::run);
      setup.clear();
   }
   private final Map<String, KeyMapping> keyMappings = new HashMap<>();
   private static final Map<RecipeBookType, List<RecipeBookCategories>> RECIPE_BOOK_CATEGORY_BY_TYPE = new HashMap<>();
   private static final Map<RecipeType<?>, RecipeBookCategories> RECIPE_BOOK_MAIN_CATEGORY = new HashMap<>();

   public ClientRegistry(IClientMod mod) {
      this.mod = mod;
      this.modBus = FMLJavaModLoadingContext.get().getModEventBus();
   }

   @Override
   public ResourceLocation makeId(String id) {
      return !id.contains(":") ? new ResourceLocation(this.getModId(), id) : new ResourceLocation(id);
   }

   @Override
   public void blockColor(BlockColor blockColor, List<Supplier<? extends Block>> blocks) {
      modBus.addListener((RegisterColorHandlersEvent.Block event) ->
         event.register(blockColor, blocks.stream().map(Supplier::get).toArray(Block[]::new)));
   }

   @Override
   public <T extends BlockEntity> void blockEntityRenderer(Supplier<BlockEntityType<T>> supplier, Supplier<BlockEntityRendererProvider<T>> provider) {
      modBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> event.registerBlockEntityRenderer(supplier.get(), provider.get()));
   }

   @Override
   public <T extends Block> void blockRenderType(Supplier<T> block, Supplier<RenderType> renderType) {
      setup.add(() -> ItemBlockRenderTypes.setRenderLayer(block.get(), renderType.get()));
   }

   @Override
   public <T extends Entity> void entityRenderer(Supplier<EntityType<T>> entity, Supplier<EntityRendererProvider<T>> provider) {
      modBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> event.registerEntityRenderer(entity.get(), provider.get()));
   }

   @Override
   public void itemColor(ItemColor itemColor, List<Supplier<? extends ItemLike>> items) {
      modBus.addListener((RegisterColorHandlersEvent.Item event) ->
         event.register(itemColor, items.stream().map(Supplier::get).toArray(ItemLike[]::new)));
   }

   @Override
   public <T extends Item> void itemProperties(String id, Supplier<T> item, Supplier<ItemPropertyFunction> function) {
      final ItemPropertyFunction itemPropertyFunction = function.get();
      var clampedItemPropertyFunction = new ClampedItemPropertyFunction() {
         public float unclampedCall(ItemStack itemStack, @Nullable ClientLevel clientLevel, @Nullable LivingEntity livingEntity, int i) {
            return itemPropertyFunction.call(itemStack, clientLevel, livingEntity, i);
         }

         public float call(ItemStack itemStack, @Nullable ClientLevel clientLevel, @Nullable LivingEntity livingEntity, int i) {
            return itemPropertyFunction.call(itemStack, clientLevel, livingEntity, i);
         }
      };
      setup.add(() -> ItemProperties.register(item.get(), makeId(id), clampedItemPropertyFunction));
   }

   @Override
   public <T extends ItemLike> void itemTab(Supplier<T> item, ResourceKey<CreativeModeTab> key, @Nullable ItemLike showAfter) {
      modBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
         if (!event.getTabKey().equals(key)) {
            return;
         }
         if (showAfter != null) {
            var previous = new net.minecraft.world.item.ItemStack(showAfter);
            if (event.getEntries().contains(previous)) {
               event.getEntries().putAfter(previous, new net.minecraft.world.item.ItemStack(item.get()),
                   CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
               return;
            }
         }
         event.accept(item);
      });
   }

   @Override
   public Supplier<String> key(String id, Supplier<KeyMapping> supplier) {
      this.getLog().debug(this.getClass(), "Registering key mapping " + id);
      modBus.addListener((RegisterKeyMappingsEvent event) -> {
         var mapping = supplier.get();
         event.register(mapping);
         keyMappings.put(id, mapping);
      });
      return () -> id;
   }

   @Override
   public Supplier<ModelLayerLocation> modelLayer(Supplier<ModelLayerLocation> location, Supplier<LayerDefinition> definition) {
      modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) ->
         event.registerLayerDefinition(location.get(), definition));
      return location;
   }

   @Override
   public <T extends AbstractContainerMenu, U extends Screen & MenuAccess<T>> void menuScreen(
      Supplier<MenuType<T>> menuType, Supplier<ScreenConstructor<T, U>> screenConstructor
   ) {
      setup.add(() -> MenuScreens.register(menuType.get(), screenConstructor.get()));
   }

   @Override
   public Supplier<SpriteParticleRegistration<SimpleParticleType>> particle(
      Supplier<SimpleParticleType> particleType, Supplier<SpriteParticleRegistration<SimpleParticleType>> particleProvider
   ) {
      modBus.addListener((RegisterParticleProvidersEvent event) ->
         event.registerSpriteSet(particleType.get(), particleProvider.get()));
      return particleProvider;
   }

   @Override
   public <R extends Recipe<?>> void recipeBookCategory(String id, Supplier<RecipeType<R>> recipeType, Supplier<RecipeBookType> recipeBookType) {
      setup.add(() -> {
         String upper = id.toUpperCase(Locale.ROOT);
         RecipeBookCategories searchCategory = RecipeBookCategories.valueOf(upper + "_SEARCH");
         RecipeBookCategories mainCategory = RecipeBookCategories.valueOf(upper);
         RECIPE_BOOK_MAIN_CATEGORY.put(recipeType.get(), mainCategory);
         RECIPE_BOOK_CATEGORY_BY_TYPE.put(recipeBookType.get(), List.of(searchCategory, mainCategory));
         HashMap<RecipeBookCategories, List<RecipeBookCategories>> aggregateCategories = new HashMap<>(RecipeBookCategories.AGGREGATE_CATEGORIES);
         aggregateCategories.put(searchCategory, List.of(mainCategory));
         RecipeBookCategories.AGGREGATE_CATEGORIES = aggregateCategories;
      });
   }

   @Override
   public void recipeBookCategoryEnum(String name, Supplier<? extends ItemLike> menuIcon) {
      setup.add(() -> RecipeBookCategories.create(name.toUpperCase(Locale.ROOT), new net.minecraft.world.item.ItemStack(menuIcon.get())));
   }

   @Override
   public void resourcePack(String id, boolean enabledByDefault) {
      var packId = makeId(id);
      modBus.addListener((AddPackFindersEvent event) -> {
         if (event.getPackType() != PackType.CLIENT_RESOURCES) {
            return;
         }
         var modFile = ModList.get().getModFileById(getModId()).getFile();
         var path = modFile.findResource("resourcepacks", packId.getPath());
         var pack = Pack.readMetaAndCreate(packId.toString(), Component.literal(packId.toString()), enabledByDefault,
             name -> new PathPackResources(name, true, path), PackType.CLIENT_RESOURCES, Pack.Position.TOP, PackSource.BUILT_IN);
         if (pack != null) {
            event.addRepositorySource(consumer -> consumer.accept(pack));
         }
      });
   }

   @Override
   public void signMaterial(Supplier<WoodType> woodType) {
      setup.add(() -> Sheets.addWoodType(woodType.get()));
   }

   @Override
   public String getModId() {
      return this.mod.modId();
   }

   @Override
   public ILog getLog() {
      return this.mod.log();
   }

   public Map<String, KeyMapping> getKeyMappings() {
      return this.keyMappings;
   }

   public static Map<RecipeType<?>, RecipeBookCategories> getRecipeBookMainCategory() {
      return RECIPE_BOOK_MAIN_CATEGORY;
   }


   public static Map<RecipeBookType, List<RecipeBookCategories>> getRecipeBookCategoryByType() {
      return RECIPE_BOOK_CATEGORY_BY_TYPE;
   }
}
