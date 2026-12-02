package svenhjol.charm.feature.totem_of_preserving.common;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.NonNullList;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import svenhjol.charm.feature.totem_of_preserving.TotemOfPreserving;
import svenhjol.charm.charmony.Resolve;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BlockEntity extends net.minecraft.world.level.block.entity.BlockEntity {
    private static final TotemOfPreserving TOTEM_OF_PRESERVING = Resolve.feature(TotemOfPreserving.class);
    private static final String OWNER_TAG = "owner";
    private static final String MESSAGE_TAG = "message";
    private static final String DAMAGE_TAG = "damage";

    private List<ItemStack> items = new ArrayList<>();
    private String message;
    private UUID owner;
    private int damage = 0;

    public BlockEntity(BlockPos pos, BlockState state) {
        super(TOTEM_OF_PRESERVING.registers.blockEntity.get(), pos, state);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState oldState) {
        if (getLevel() instanceof ServerLevel level) {
            TOTEM_OF_PRESERVING.handlers.serverWantsToRemoveBlock(level, pos);
        }
        super.preRemoveSideEffects(pos, oldState);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        var storedItems = input.listOrEmpty(ContainerHelper.TAG_ITEMS, ItemStackWithSlot.CODEC);
        int size = storedItems.stream().mapToInt(ItemStackWithSlot::slot).max().orElse(-1) + 1;
        var restored = NonNullList.withSize(size, ItemStack.EMPTY);
        for (var entry : storedItems) {
            restored.set(entry.slot(), entry.stack());
        }
        items.clear();
        items.addAll(restored);

        message = input.getStringOr(MESSAGE_TAG, "");
        owner = input.read(OWNER_TAG, UUIDUtil.CODEC).orElse(null);
        damage = input.getIntOr(DAMAGE_TAG, 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);

        var storedItems = NonNullList.<ItemStack>create();
        storedItems.addAll(items);
        ContainerHelper.saveAllItems(output, storedItems, true);
        output.putString(MESSAGE_TAG, message == null ? "" : message);
        output.storeNullable(OWNER_TAG, UUIDUtil.CODEC, owner);
        output.putInt(DAMAGE_TAG, damage);
    }

    public void setDirty() {
        var blockState = this.getBlockState();
        if (level != null) {
            level.gameEvent(GameEvent.BLOCK_CHANGE, this.worldPosition, GameEvent.Context.of(blockState));
        }
    }

    public void setItems(List<ItemStack> items) {
        this.items = items;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setDamage(int damage) {
        this.damage = damage;
    }

    public void setOwner(UUID owner) {
        this.owner = owner;
    }

    public List<ItemStack> getItems() {
        return items;
    }

    public String getMessage() {
        return message;
    }

    public UUID getOwner() {
        return owner;
    }

    public int getDamage() {
        return damage;
    }
}
