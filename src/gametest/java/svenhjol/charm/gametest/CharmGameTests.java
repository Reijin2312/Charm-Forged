package svenhjol.charm.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.inventory.ClickType;
import svenhjol.charm.feature.woodcutters.common.Menu;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import svenhjol.charm.Charm;

@GameTestHolder(Charm.ID)
@PrefixGameTestTemplate(false)
public final class CharmGameTests {
    private CharmGameTests() {
    }

    @GameTest(template = "empty")
    public static void registersContentAndLoadsDataPacks(GameTestHelper helper) {
        helper.assertTrue(BuiltInRegistries.ITEM.containsKey(Charm.id("atlas")), "Atlas is missing");
        helper.assertTrue(BuiltInRegistries.BLOCK.containsKey(Charm.id("azalea_planks")), "Azalea planks are missing");
        helper.assertTrue(BuiltInRegistries.BLOCK.containsKey(Charm.id("ebony_log")), "Ebony log is missing");
        helper.assertTrue(BuiltInRegistries.POINT_OF_INTEREST_TYPE.containsKey(Charm.id("woodcutter")), "Woodcutter job site is missing");
        helper.assertTrue(helper.getLevel().getRecipeManager().byKey(Charm.id("atlases/atlas")).isPresent(), "Atlas recipe is missing");
        helper.assertTrue(helper.getLevel().registryAccess().registryOrThrow(Registries.PLACED_FEATURE)
            .containsKey(Charm.id("ebony_trees")), "Ebony placed feature is missing");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void radianceBrewsAndExtends(GameTestHelper helper) {
        var brewing = helper.getLevel().potionBrewing();
        var awkward = PotionContents.createItemStack(Items.POTION, Potions.AWKWARD);
        var radiance = brewing.mix(new ItemStack(Items.TORCHFLOWER), awkward);
        var content = radiance.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        helper.assertTrue(content.potion().orElseThrow().is(Charm.id("radiance")), "Torchflower did not brew Radiance");
        var extended = brewing.mix(new ItemStack(Items.REDSTONE), radiance);
        var extendedContent = extended.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        helper.assertTrue(extendedContent.potion().orElseThrow().is(Charm.id("long_radiance")), "Redstone did not extend Radiance");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void woodAndCopperBlockEntitiesAcceptTheirBlocks(GameTestHelper helper) {
        var barrel = BuiltInRegistries.BLOCK.get(Charm.id("azalea_barrel"));
        var movingPiston = BuiltInRegistries.BLOCK.get(Charm.id("moving_copper_piston"));
        var pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, barrel);
        var barrelEntity = helper.getBlockEntity(pos);
        helper.assertTrue(barrelEntity != null && barrelEntity.getType().isValid(barrel.defaultBlockState()),
            "Azalea barrel did not create a compatible block entity");
        helper.assertTrue(BlockEntityType.PISTON.isValid(movingPiston.defaultBlockState()),
            "The moving copper piston is missing from the piston block entity's valid blocks");
        helper.succeed();
    }
    @GameTest(template = "empty", timeoutTicks = 180)
    public static void kilnFiresClay(GameTestHelper helper) {
        var pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, BuiltInRegistries.BLOCK.get(Charm.id("kiln")));
        var placed = helper.getBlockEntity(pos);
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

    @GameTest(template = "empty")
    public static void woodcutterCraftsAzaleaBoat(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var menu = new Menu(1, player.getInventory());
        var planks = BuiltInRegistries.ITEM.get(Charm.id("azalea_planks"));
        var boat = BuiltInRegistries.ITEM.get(Charm.id("azalea_boat"));
        menu.getSlot(0).set(new ItemStack(planks, 2));

        var recipes = menu.getRecipes();
        var recipeId = Charm.id("azalea_wood/woodcutting/azalea_boat_from_azalea_planks");
        var index = -1;
        for (int i = 0; i < recipes.size(); i++) {
            if (recipes.get(i).id().equals(recipeId)) {
                index = i;
                break;
            }
        }
        helper.assertTrue(index >= 0, "Woodcutter did not offer the azalea boat recipe");
        menu.clickMenuButton(player, index);
        helper.assertTrue(menu.getSlot(1).getItem().is(boat), "Woodcutter selected the wrong output");
        menu.clicked(1, 0, ClickType.PICKUP, player);
        helper.assertTrue(menu.getCarried().is(boat), "Woodcutter did not give the crafted boat");
        helper.assertTrue(menu.getSlot(0).getItem().getCount() == 1, "Woodcutter did not consume one plank");
        helper.succeed();
    }
}
