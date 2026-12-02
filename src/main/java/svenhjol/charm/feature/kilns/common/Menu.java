package svenhjol.charm.feature.kilns.common;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.RecipeBookType;
import svenhjol.charm.feature.firing.Firing;
import svenhjol.charm.feature.kilns.Kilns;
import svenhjol.charm.charmony.Resolve;

public class Menu extends AbstractFurnaceMenu {
    private static final Kilns KILNS = Resolve.feature(Kilns.class);
    private static final Firing FIRING = Resolve.feature(Firing.class);

    private static final RecipeBookType BOOK_TYPE = RecipeBookType.valueOf("CHARM_KILN");

    public Menu(int syncId, Inventory playerInventory) {
        super(KILNS.registers.menu.get(), FIRING.registers.recipeType.get(),
            svenhjol.charm.feature.firing.common.Registers.INPUTS, BOOK_TYPE, syncId, playerInventory);
    }

    public Menu(int syncId, Inventory playerInventory, Container inventory, ContainerData propertyDelegate) {
        super(KILNS.registers.menu.get(), FIRING.registers.recipeType.get(),
            svenhjol.charm.feature.firing.common.Registers.INPUTS, BOOK_TYPE, syncId, playerInventory, inventory, propertyDelegate);
    }

    @Override
    public void clicked(int slot, int button, ContainerInput clickType, Player player) {
        if (!player.level().isClientSide()
            && slot == 2
            && clickType == ContainerInput.PICKUP) {
            KILNS.advancements.firedItem(player);
        }
        super.clicked(slot, button, clickType, player);
    }
}
