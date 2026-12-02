package svenhjol.charm.charmony.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.item.crafting.ExtendedRecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.neoforged.neoforge.client.event.RegisterRecipeBookSearchCategoriesEvent;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import svenhjol.charm.charmony.Log;
import svenhjol.charm.charmony.network.CharmPayloads;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

@SuppressWarnings("UnusedReturnValue")
public final class ClientRegistry implements svenhjol.charm.charmony.Registry {
    private final Map<String, KeyMapping> keyMappings = new HashMap<>();
    private final List<Consumer<RegisterColorHandlersEvent.Block>> blockColors = new ArrayList<>();

    private final ClientLoader loader;
    private final Log log;

    private final IEventBus modBus;

    public ClientRegistry(ClientLoader loader, IEventBus modBus) {
        this.modBus = modBus;
        this.loader = loader;
        this.log = new Log(loader.id(), this);
    }

    @Override
    public String id() {
        return loader.id();
    }

    @Override
    public Identifier id(String path) {
        return loader.id(path);
    }

    public void blockColor(BlockColor blockColor, List<Supplier<? extends Block>> blocks) {
        blockColors.add(event ->
            event.register(blockColor, blocks.stream().map(Supplier::get).toArray(Block[]::new)));
    }

    public void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        blockColors.forEach(registration -> registration.accept(event));
    }

    public <T extends BlockEntity, S extends BlockEntityRenderState> void blockEntityRenderer(Supplier<BlockEntityType<T>> supplier, Supplier<BlockEntityRendererProvider<T, S>> provider) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) ->
            event.registerBlockEntityRenderer(supplier.get(), provider.get()));
    }

    public <T extends Block> void blockRenderType(Supplier<T> block, ChunkSectionLayer layer) {
        loader.registerDeferred(() -> ItemBlockRenderTypes.setRenderLayer(block.get(), layer));
    }

    public void renderStateModifiers(java.util.function.Consumer<net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent> listener) {
        modBus.addListener(listener);
    }

    public <T extends Entity> void entityRenderer(Supplier<? extends EntityType<? extends T>> entity, Supplier<EntityRendererProvider<T>> provider) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) ->
            event.registerEntityRenderer(entity.get(), provider.get()));
    }

    /**
     * May be run late. Use this to conditionally add and item to the creative menu if the feature is enabled.
     */
    public <T extends ItemLike> void itemTab(T item, ResourceKey<CreativeModeTab> key, ItemLike showAfter) {
        modBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (!key.equals(event.getTabKey())) return;
            if (showAfter != null) {
                var preceding = new ItemStack(showAfter);
                if (event.getParentEntries().contains(preceding) && event.getSearchEntries().contains(preceding)) {
                    event.insertAfter(preceding, new ItemStack(item), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
                    return;
                }
            }
            event.accept(item);
        });
    }

    public Supplier<String> key(String id, Supplier<KeyMapping> supplier) {
        modBus.addListener((RegisterKeyMappingsEvent event) -> {
            var mapping = supplier.get();
            event.register(mapping);
            keyMappings.put(id, mapping);
        });
        return () -> id;
    }

    public Map<String, KeyMapping> keyMappings() {
        return keyMappings;
    }

    public <T extends AbstractContainerMenu, U extends Screen & MenuAccess<T>> void menuScreen(Supplier<MenuType<T>> menuType, Supplier<MenuScreens.ScreenConstructor<T, U>> screenConstructor) {
        modBus.addListener((RegisterMenuScreensEvent event) -> event.register(menuType.get(), screenConstructor.get()));
    }

    public Supplier<ModelLayerLocation> modelLayer(Supplier<ModelLayerLocation> location, Supplier<LayerDefinition> definition) {
        modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) ->
            event.registerLayerDefinition(location.get(), definition));
        return location;
    }

    public <T extends CustomPacketPayload> void packetReceiver(CustomPacketPayload.Type<T> type, Supplier<BiConsumer<Player, T>> handler) {
        loader.registerDeferred(() -> CharmPayloads.clientHandler(type, handler));
    }

    public Supplier<ParticleResources.SpriteParticleRegistration<SimpleParticleType>> particle(Supplier<SimpleParticleType> particleType,
                                                                                            Supplier<ParticleResources.SpriteParticleRegistration<SimpleParticleType>> particleProvider) {
        modBus.addListener((RegisterParticleProvidersEvent event) -> event.registerSpriteSet(particleType.get(), particleProvider.get()));
        return particleProvider;
    }

    public void recipeBookSearchCategory(ExtendedRecipeBookCategory search,
                                         Supplier<RecipeBookCategory> category) {
        modBus.addListener((RegisterRecipeBookSearchCategoriesEvent event) ->
            event.register(search, category.get()));
    }

    public void signMaterial(Supplier<WoodType> woodType) {
        loader.registerDeferred(() -> Sheets.addWoodType(woodType.get()));
    }

    public int handleLeavesColor(BlockState state, BlockAndTintGetter level, BlockPos pos, int tintIndex) {
        return level != null && pos != null ? BiomeColors.getAverageFoliageColor(level, pos) : FoliageColor.FOLIAGE_DEFAULT;
    }
}
