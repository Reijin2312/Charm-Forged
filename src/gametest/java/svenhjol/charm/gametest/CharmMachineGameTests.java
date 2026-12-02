package svenhjol.charm.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.inventory.ContainerInput;
import svenhjol.charm.feature.woodcutters.common.Menu;
import svenhjol.charm.Charm;


public final class CharmMachineGameTests {
    private CharmMachineGameTests() {
    }

    public static void kilnFiresClay(GameTestHelper helper) {
        var pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, BuiltInRegistries.BLOCK.getValue(Charm.id("kiln")));
        var placed = helper.getLevel().getBlockEntity(helper.absolutePos(pos));
        if (!(placed instanceof svenhjol.charm.feature.kilns.common.BlockEntity kiln)) {
            helper.fail("Kiln block entity was not created");
            return;
        }

        kiln.setItem(0, new ItemStack(Items.CLAY_BALL));
        kiln.setItem(1, new ItemStack(Items.COAL));

        helper.succeedWhen(() -> {
            helper.assertTrue(kiln.getItem(2).is(Items.BRICK), "Kiln did not fire the clay into a brick");
            helper.assertTrue(kiln.getItem(0).isEmpty(), "Kiln did not consume the clay");
            helper.assertTrue(kiln.getItem(1).isEmpty(), "Kiln did not consume the fuel");
        });
    }

    public static void woodcutterCraftsAzaleaBoat(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var menu = new Menu(1, player.getInventory());
        var planks = BuiltInRegistries.ITEM.getValue(Charm.id("azalea_planks"));
        var boat = BuiltInRegistries.ITEM.getValue(Charm.id("azalea_boat"));
        menu.getSlot(0).set(new ItemStack(planks, 2));

        var recipes = menu.getRecipes();
        var recipeId = Charm.id("azalea_wood/woodcutting/azalea_boat_from_azalea_planks");
        var index = -1;
        for (int i = 0; i < recipes.size(); i++) {
            if (recipes.get(i).id().identifier().equals(recipeId)) {
                index = i;
                break;
            }
        }
        helper.assertTrue(index >= 0, "Woodcutter did not offer the azalea boat recipe");
        menu.clickMenuButton(player, index);
        helper.assertTrue(menu.getSlot(1).getItem().is(boat), "Woodcutter selected the wrong output");
        menu.clicked(1, 0, ContainerInput.PICKUP, player);
        helper.assertTrue(menu.getCarried().is(boat), "Woodcutter did not give the crafted boat");
        helper.assertTrue(menu.getSlot(0).getItem().getCount() == 1, "Woodcutter did not consume one plank");
        helper.succeed();
    }
}
