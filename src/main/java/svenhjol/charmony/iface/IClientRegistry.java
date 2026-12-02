package svenhjol.charmony.iface;

import java.util.List;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.particle.ParticleEngine.SpriteParticleRegistration;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ItemPropertyFunction;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.properties.WoodType;
import svenhjol.charmony_api.iface.IRegistry;

public interface IClientRegistry extends IRegistry {
   ResourceLocation makeId(String var1);

   String getModId();

   ILog getLog();

   void blockColor(BlockColor var1, List<Supplier<? extends Block>> var2);

   <T extends BlockEntity> void blockEntityRenderer(Supplier<BlockEntityType<T>> var1, Supplier<BlockEntityRendererProvider<T>> var2);

   <T extends Block> void blockRenderType(Supplier<T> var1, Supplier<RenderType> var2);

   <T extends Entity> void entityRenderer(Supplier<EntityType<T>> var1, Supplier<EntityRendererProvider<T>> var2);

   void itemColor(ItemColor var1, List<Supplier<? extends ItemLike>> var2);

   <T extends Item> void itemProperties(String var1, Supplier<T> var2, Supplier<ItemPropertyFunction> var3);

   <T extends ItemLike> void itemTab(Supplier<T> var1, ResourceKey<CreativeModeTab> var2, @Nullable ItemLike var3);

   Supplier<String> key(String var1, Supplier<KeyMapping> var2);

   Supplier<ModelLayerLocation> modelLayer(Supplier<ModelLayerLocation> var1, Supplier<LayerDefinition> var2);

   <T extends AbstractContainerMenu, U extends Screen & MenuAccess<T>> void menuScreen(Supplier<MenuType<T>> var1, Supplier<ScreenConstructor<T, U>> var2);

   Supplier<SpriteParticleRegistration<SimpleParticleType>> particle(
      Supplier<SimpleParticleType> var1, Supplier<SpriteParticleRegistration<SimpleParticleType>> var2
   );

   <R extends Recipe<?>> void recipeBookCategory(String var1, Supplier<RecipeType<R>> var2, Supplier<RecipeBookType> var3);

   void recipeBookCategoryEnum(String var1, Supplier<? extends ItemLike> var2);

   void resourcePack(String var1, boolean var2);

   void signMaterial(Supplier<WoodType> var1);
}
