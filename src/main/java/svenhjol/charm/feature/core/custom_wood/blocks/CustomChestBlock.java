package svenhjol.charm.feature.core.custom_wood.blocks;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import svenhjol.charm.charmony.Resolve;
import svenhjol.charm.charmony.iface.CustomMaterial;
import svenhjol.charm.charmony.iface.FuelProvider;
import svenhjol.charm.charmony.iface.VariantMaterialHolder;
import svenhjol.charm.feature.core.custom_wood.CustomWood;
import svenhjol.charm.feature.core.custom_wood.blocks.entity.CustomChestBlockEntity;

import java.util.function.Supplier;

public class CustomChestBlock extends ChestBlock implements VariantMaterialHolder {
    private static final CustomWood CUSTOM_WOOD = Resolve.feature(CustomWood.class);
    private final CustomMaterial material;

    public CustomChestBlock(CustomMaterial material, ResourceKey<Block> key) {
        super(CUSTOM_WOOD.registers.chestBlockEntity::get, net.minecraft.sounds.SoundEvents.CHEST_OPEN,
            net.minecraft.sounds.SoundEvents.CHEST_CLOSE, Properties.ofFullCopy(Blocks.CHEST).setId(key));
        this.material = material;
    }

    @Override
    public CustomMaterial getMaterial() {
        return material;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CustomChestBlockEntity(pos, state);
    }

    public static class BlockItem extends net.minecraft.world.item.BlockItem implements FuelProvider {
        private final CustomMaterial material;

        public BlockItem(Supplier<CustomChestBlock> block, net.minecraft.world.item.Item.Properties properties) {
            super(block.get(), properties.useBlockDescriptionPrefix());
            this.material = block.get().getMaterial();
        }

        @Override
        public int fuelTime() {
            return material.fuelTime();
        }
    }
}
