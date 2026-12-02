package svenhjol.charmony.feature.custom_wood;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import svenhjol.charmony.common.CommonFeature;
import svenhjol.charmony.iface.ICommonRegistry;
import svenhjol.charmony.iface.ICustomWoodDefinition;
import svenhjol.charmony.item.CharmonyHangingSignItem;
import svenhjol.charmony.item.CharmonySignItem;
import svenhjol.charmony_api.event.LevelLoadEvent;
import svenhjol.charmony_api.iface.IVariantWoodMaterial;

public class CustomWood extends CommonFeature {
   static final Map<IVariantWoodMaterial, CustomWoodHolder> REGISTERED_WOOD = new HashMap<>();

   @Override
   public String description() {
      return "Handles custom wood.";
   }

   @Override
   public boolean canBeDisabled() {
      return false;
   }

   @Override
   public void runWhenEnabled() {
      LevelLoadEvent.INSTANCE.handle(this::handleLevelLoad);
   }

   private void handleLevelLoad(MinecraftServer server, ServerLevel level) {
      if (level.dimension() == Level.OVERWORLD) {
         CustomWoodHelper.getBoatPlanks().forEach((type, id) -> BuiltInRegistries.BLOCK.getOptional(id).ifPresent(block -> type.planks = block));
         CustomWoodHelper.getSignItems().forEach(supplier -> {
            CharmonySignItem sign = supplier.get();
            sign.wallBlock = (Block)sign.getWallSignBlock().get();
            sign.wallBlock.item = sign;
            sign.block = (Block)sign.getSignBlock().get();
            sign.block.item = sign;
         });
         CustomWoodHelper.getHangingSignItems().forEach(supplier -> {
            CharmonyHangingSignItem sign = supplier.get();
            sign.wallBlock = (Block)sign.getWallSignBlock().get();
            sign.wallBlock.item = sign;
            sign.block = (Block)sign.getHangingBlock().get();
            sign.block.item = sign;
         });
      }
   }

   public static Map<IVariantWoodMaterial, CustomWoodHolder> getHolders() {
      return REGISTERED_WOOD;
   }

   public static CustomWoodHolder getHolder(IVariantWoodMaterial material) {
      return Optional.of(REGISTERED_WOOD.get(material)).orElseThrow();
   }

   public static void registerWood(ICommonRegistry registry, ICustomWoodDefinition definition) {
      CustomWoodHolder holder = new CustomWoodHolder(registry, definition);
      REGISTERED_WOOD.put(definition.getMaterial(), holder);
   }
}
