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
import net.minecraft.world.level.block.entity.BlockEntityType;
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
}
