package svenhjol.charm.charmony.common.mixin.event.smithing_table;

import java.util.List;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition.SlotDefinition;
import net.minecraft.world.inventory.SmithingMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import svenhjol.charm.charmony.event.SmithingTableEvents;

@Mixin(ItemCombinerMenu.class)
public class SmithingInputSlotMixin {
    @ModifyExpressionValue(method = "createInputSlots", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/inventory/ItemCombinerMenuSlotDefinition;getSlots()Ljava/util/List;"))
    private List<SlotDefinition> charm$addCustomSmithingInputs(List<SlotDefinition> slots) {
        if (!((Object)this instanceof SmithingMenu menu)) return slots;
        return slots.stream().map(slot -> new SlotDefinition(slot.slotIndex(), slot.x(), slot.y(), stack -> {
            if (slot.mayPlace().test(stack)) return true;
            if (slot.slotIndex() == 0) return SmithingTableEvents.VALIDATE_TEMPLATE.invoke(stack);
            return SmithingTableEvents.CAN_PLACE.invoke(menu.getSlot(0).getItem(), slot.slotIndex(), stack);
        })).toList();
    }
}
