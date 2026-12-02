package svenhjol.charm.gametest;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import svenhjol.charm.Charm;
import svenhjol.charm.feature.casks.common.CaskBlockEntity;
import svenhjol.charm.feature.cooking_pots.common.CookingPotBlockEntity;

@GameTestHolder(Charm.ID)
@PrefixGameTestTemplate(false)
public final class CharmContainerGameTests {
    private static final BlockPos CENTER = new BlockPos(1, 1, 1);

    private CharmContainerGameTests() {}

    @GameTest(template = "empty")
    public static void caskFillsPersistsAndDispensesPotion(GameTestHelper helper) {
        var caskBlock = BuiltInRegistries.BLOCK.get(Charm.id("cask"));
        helper.setBlock(CENTER, caskBlock);
        var player = FakePlayerFactory.get(helper.getLevel(), new GameProfile(UUID.randomUUID(), "CharmCaskTest"));
        var pos = helper.absolutePos(CENTER);
        var level = helper.getLevel();
        var cask = (CaskBlockEntity) level.getBlockEntity(pos);

        player.setItemInHand(InteractionHand.MAIN_HAND, PotionContents.createItemStack(Items.POTION, Potions.SWIFTNESS));
        use(helper, player);
        helper.assertTrue(player.getMainHandItem().is(Items.GLASS_BOTTLE), "Cask did not return the empty bottle");
        helper.assertTrue(cask.bottles == 1, "Cask did not store the poured potion");

        var saved = cask.saveWithoutMetadata(level.registryAccess());
        helper.setBlock(CENTER, Blocks.AIR);
        helper.setBlock(CENTER, caskBlock);
        cask = (CaskBlockEntity) level.getBlockEntity(pos);
        cask.loadWithComponents(saved, level.registryAccess());
        use(helper, player);
        var result = player.getMainHandItem().getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        helper.assertTrue(result.customEffects().stream().anyMatch(effect -> effect.is(MobEffects.MOVEMENT_SPEED)),
            "Dispensed bottle did not retain the cask's Swiftness effect");
        helper.assertTrue(cask.bottles == 0, "Cask did not consume the stored potion");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 80)
    public static void cookingPotRequiresHeatAndServesStew(GameTestHelper helper) {
        helper.setBlock(CENTER, BuiltInRegistries.BLOCK.get(Charm.id("cooking_pot")));
        var pot = (CookingPotBlockEntity) helper.getBlockEntity(CENTER);
        var player = FakePlayerFactory.get(helper.getLevel(), new GameProfile(UUID.randomUUID(), "CharmPotTest"));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
        use(helper, player);
        helper.assertTrue(pot.isFull(), "Water bucket did not fill pot");

        var food = helper.spawnItem(Items.COOKED_BEEF, 1.5f, 1.4f, 1.5f);
        food.setItem(new ItemStack(Items.COOKED_BEEF, 16));
        food.setNoGravity(true);
        food.setDeltaMovement(Vec3.ZERO);
        helper.runAfterDelay(3, () -> {
            helper.assertTrue(food.getItem().getCount() == 16, "Unheated pot consumed food");
            helper.setBlock(CENTER.below(), Blocks.MAGMA_BLOCK);
            helper.succeedWhen(() -> {
                helper.assertTrue(food.getItem().getCount() < 16, "Heated pot did not consume food");
                helper.assertTrue(pot.hasFinishedCooking(), "Cooking pot did not finish the stew");
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BOWL));
                use(helper, player);
                helper.assertTrue(player.getMainHandItem().is(BuiltInRegistries.ITEM.get(Charm.id("mixed_stew"))),
                    "Cooking pot did not serve a bowl of Mixed Stew");
            });
        });
    }

    private static void use(GameTestHelper helper, Player player) {
        var pos = helper.absolutePos(CENTER);
        var level = helper.getLevel();
        level.getBlockState(pos).useItemOn(player.getMainHandItem(), level, player, InteractionHand.MAIN_HAND,
            new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
    }
}
