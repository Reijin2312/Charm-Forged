package svenhjol.charmony.feature.variant_wood;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Optional;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.ChestType;
import svenhjol.charmony.client.ClientFeature;
import svenhjol.charmony.common.CommonFeature;
import svenhjol.charmony.feature.variant_wood.block.VariantChestBlock;
import svenhjol.charmony.feature.variant_wood.block.VariantTrappedChestBlock;
import svenhjol.charmony.feature.variant_wood.entity.VariantChestBlockEntity;
import svenhjol.charmony.feature.variant_wood.entity.VariantTrappedChestBlockEntity;
import svenhjol.charmony.feature.variant_wood.registry.CustomBarrel;
import svenhjol.charmony.feature.variant_wood.registry.CustomBookshelf;
import svenhjol.charmony.feature.variant_wood.registry.CustomChest;
import svenhjol.charmony.feature.variant_wood.registry.CustomChiseledBookshelf;
import svenhjol.charmony.feature.variant_wood.registry.CustomLadder;
import svenhjol.charmony.feature.variant_wood.registry.CustomTrappedChest;
import svenhjol.charmony.feature.variant_wood.renderer.VariantChestBlockEntityRenderer;
import svenhjol.charmony.iface.IClientRegistry;
import svenhjol.charmony_api.event.BlockItemRenderEvent;

public class VariantWoodClient extends ClientFeature {
   private VariantChestBlockEntity cachedNormalChest;
   private VariantTrappedChestBlockEntity cachedTrappedChest;

   @Override
   public Class<? extends CommonFeature> commonFeature() {
      return VariantWood.class;
   }

   @Override
   public void register() {
      this.setupChestBlockEntityRenderers();
   }

   private void setupChestBlockEntityRenderers() {
      IClientRegistry registry = this.mod().registry();
      registry.blockEntityRenderer(CustomChest.blockEntity, () -> VariantChestBlockEntityRenderer::new);
      registry.blockEntityRenderer(CustomTrappedChest.blockEntity, () -> VariantChestBlockEntityRenderer::new);
   }

   @Override
   public void runWhenEnabled() {
      IClientRegistry registry = this.mod().registry();
      if (VariantWood.variantBarrels) {
         ArrayList<CustomBarrel> barrels = new ArrayList<>(VariantWood.BARRELS.values());
         Collections.reverse(barrels);

         for (CustomBarrel barrel : barrels) {
            registry.itemTab(barrel.item, CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.BARREL);
         }
      }

      if (VariantWood.variantBookshelves) {
         ArrayList<CustomBookshelf> bookshelves = new ArrayList<>(VariantWood.BOOKSHELVES.values());
         Collections.reverse(bookshelves);

         for (CustomBookshelf bookshelf : bookshelves) {
            registry.itemTab(bookshelf.item, CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.BOOKSHELF);
         }
      }

      if (VariantWood.variantChests) {
         ArrayList<CustomChest> chests = new ArrayList<>(VariantWood.CHESTS.values());
         ArrayList<CustomTrappedChest> trappedChests = new ArrayList<>(VariantWood.TRAPPED_CHESTS.values());
         Collections.reverse(chests);
         Collections.reverse(trappedChests);

         for (CustomTrappedChest trappedChest : trappedChests) {
            registry.itemTab(trappedChest.item, CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.CHEST);
         }

         for (CustomChest chest : chests) {
            registry.itemTab(chest.item, CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.CHEST);
         }
      }

      if (VariantWood.variantChiseledBookshelves) {
         ArrayList<CustomChiseledBookshelf> chiseledBookshelves = new ArrayList<>(VariantWood.CHISELED_BOOKSHELVES.values());
         Collections.reverse(chiseledBookshelves);

         for (CustomChiseledBookshelf chiseledBookshelf : chiseledBookshelves) {
            registry.itemTab(chiseledBookshelf.item, CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.CHISELED_BOOKSHELF);
         }
      }

      if (VariantWood.variantLadders) {
         ArrayList<CustomLadder> ladders = new ArrayList<>(VariantWood.LADDERS.values());
         Collections.reverse(ladders);

         for (CustomLadder ladder : ladders) {
            registry.itemTab(ladder.item, CreativeModeTabs.FUNCTIONAL_BLOCKS, Items.LADDER);
         }
      }
   }

   @Override
   public void runAlways() {
      this.runChests();
      this.runLadders();
   }

   private void runChests() {
      this.cachedNormalChest = new VariantChestBlockEntity(BlockPos.ZERO, Blocks.CHEST.defaultBlockState());
      this.cachedTrappedChest = new VariantTrappedChestBlockEntity(BlockPos.ZERO, Blocks.TRAPPED_CHEST.defaultBlockState());
      BlockItemRenderEvent.INSTANCE.handle(this::handleRenderChestBlockItem);
      VariantWood.CHESTS.forEach((material, chest) -> {
         String[] bases = new String[]{"trapped", "normal"};
         ChestType[] chestTypes = new ChestType[]{ChestType.SINGLE, ChestType.LEFT, ChestType.RIGHT};

         for (String base : bases) {
            for (ChestType chestType : chestTypes) {
               String chestTypeName = chestType == ChestType.SINGLE ? "" : "_" + chestType.getSerializedName().toLowerCase();
               ResourceLocation textureId = new ResourceLocation(chest.modId, "entity/chest/" + material.getSerializedName() + "_" + base + chestTypeName);
               VariantChestBlockEntityRenderer.addTexture(material, chestType, textureId, base.equals("trapped"));
            }
         }
      });
   }

   private void runLadders() {
      IClientRegistry registry = this.mod().registry();
      VariantWood.LADDERS.forEach((material, ladder) -> registry.blockRenderType(ladder.block, RenderType::cutout));
   }

   private Optional<BlockEntity> handleRenderChestBlockItem(ItemStack itemStack, Block block) {
      if (block instanceof VariantChestBlock chest) {
         this.cachedNormalChest.setMaterial(chest.getMaterial());
         return Optional.of(this.cachedNormalChest);
      } else if (block instanceof VariantTrappedChestBlock trappedChest) {
         this.cachedTrappedChest.setMaterial(trappedChest.getMaterial());
         return Optional.of(this.cachedTrappedChest);
      } else {
         return Optional.empty();
      }
   }
}
