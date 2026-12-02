package svenhjol.charm.gametest;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stat;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import svenhjol.charm.Charm;
import svenhjol.charm.charmony.event.PlayerTickEvent;
import svenhjol.charm.feature.atlases.common.AtlasInventory;
import svenhjol.charm.feature.glint_coloring.common.GlintColorData;

@GameTestHolder(Charm.ID)
@PrefixGameTestTemplate(false)
public final class CharmItemsGameTests {
    private static final BlockPos CENTER = new BlockPos(4, 1, 4);

    private CharmItemsGameTests() {}

    @GameTest(template = "arena")
    public static void atlasStoresFilledAndEmptyMapsAcrossSerialization(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(CENTER);
        var item = new ItemStack(BuiltInRegistries.ITEM.get(Charm.id("atlas")));
        var atlas = AtlasInventory.get(level, item);
        atlas.setItem(0, new ItemStack(Items.MAP, 4));
        atlas.addToInventory(level, MapItem.create(level, pos.getX(), pos.getZ(), (byte) atlas.getScale(), true, false));

        var copy = ItemStack.parse(level.registryAccess(), item.save(level.registryAccess())).orElseThrow();
        var restored = new AtlasInventory(copy);
        helper.assertTrue(restored.getItem(0).is(Items.MAP) && restored.getItem(0).getCount() == 4,
            "The atlas lost its blank maps");
        helper.assertTrue(restored.getCurrentDimensionMapInfos(level).size() == 1, "The atlas lost the filled map");
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void batBucketCapturesAndReleasesNamedBat(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(CENTER);
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "CharmBatTest"));
        player.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        var bat = helper.spawn(EntityType.BAT, CENTER.east());
        bat.setCustomName(Component.literal("GameTest Bat"));

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
        NeoForge.EVENT_BUS.post(new PlayerInteractEvent.EntityInteractSpecific(player, InteractionHand.MAIN_HAND, bat, Vec3.ZERO));
        helper.assertTrue(bat.isRemoved(), "The bat was not captured");
        var filled = player.getMainHandItem();
        helper.assertTrue(filled.is(BuiltInRegistries.ITEM.get(Charm.id("bat_bucket"))), "Player did not get a Bat Bucket");

        for (int i = 0; i < 31; i++) {
            player.getCooldowns().tick();
        }
        player.gameMode.useItem(player, level, filled, InteractionHand.MAIN_HAND);
        helper.assertTrue(player.getMainHandItem().is(Items.BUCKET), "Player did not get the empty bucket after release");
        var bats = level.getEntities(EntityType.BAT, player.getBoundingBox().inflate(3),
            found -> Component.literal("GameTest Bat").equals(found.getCustomName()));
        helper.assertTrue(bats.size() == 1, "The named bat was not released with its saved name");
        helper.assertTrue(player.getActiveEffects().stream().anyMatch(effect ->
            BuiltInRegistries.MOB_EFFECT.getKey(effect.getEffect().value()).equals(Charm.id("echolocation"))), "Releasing the bat did not apply Echolocation");
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void inventoryTotemSavesPlayerAndHandTotemStillSavesMob(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(CENTER);
        var player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "CharmTotemTest")) {
            @Override
            public boolean isInvulnerableTo(DamageSource source) {
                return false;
            }
        };
        player.setPos(pos.getX(), pos.getY(), pos.getZ());
        // A newly constructed ServerPlayer has 60 ticks of spawn protection and FakePlayer never ticks.
        try {
            var protection = ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");
            protection.setAccessible(true);
            protection.setInt(player, 0);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Could not clear protection on the test player", error);
        }
        player.getInventory().setItem(14, new ItemStack(Items.TOTEM_OF_UNDYING));
        player.hurt(level.damageSources().generic(), 100.0f);
        helper.assertTrue(player.isAlive() && player.getHealth() == 1.0f, "Player was not saved by an inventory totem");
        helper.assertTrue(player.getInventory().getItem(14).isEmpty(), "Inventory totem was not consumed");

        var mob = helper.spawn(EntityType.PIG, CENTER.east());
        mob.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
        mob.hurt(level.damageSources().generic(), 100.0f);
        helper.assertTrue(mob.isAlive() && mob.getHealth() == 1.0f, "Vanilla offhand totem stopped working for mobs");
        helper.assertTrue(mob.getOffhandItem().isEmpty(), "Mob's offhand totem was not consumed");
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void amethystHidesAndUnhidesAnOccupiedFrame(GameTestHelper helper) {
        var level = helper.getLevel();
        var absolute = helper.absolutePos(CENTER);
        helper.setBlock(CENTER.south(), Blocks.STONE);
        var frame = new ItemFrame(level, absolute, Direction.NORTH);
        frame.setItem(new ItemStack(Items.PAPER));
        level.addFreshEntity(frame);
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "CharmFrameTest"));
        player.setPos(absolute.getX(), absolute.getY(), absolute.getZ() - 1);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.AMETHYST_SHARD));
        NeoForge.EVENT_BUS.post(new PlayerInteractEvent.EntityInteractSpecific(player, InteractionHand.MAIN_HAND, frame, Vec3.ZERO));
        helper.assertTrue(frame.isInvisible() && player.getMainHandItem().isEmpty(), "Shard did not hide the frame");
        player.attack(frame);
        helper.assertTrue(!frame.isInvisible() && frame.getItem().is(Items.PAPER), "Attack did not uncover the frame intact");
        helper.assertItemEntityCountIs(Items.AMETHYST_SHARD, CENTER, 2.0, 1);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void inventoryStacksMatchingPotionsAndSeparatesDifferentEffects(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var inventory = player.getInventory();
        var speed = PotionContents.createItemStack(Items.POTION, Potions.SWIFTNESS);
        var healing = PotionContents.createItemStack(Items.POTION, Potions.HEALING);
        for (int i = 0; i < 17; i++) {
            helper.assertTrue(inventory.add(speed.copy()), "Inventory rejected a Swiftness potion");
        }
        helper.assertTrue(inventory.add(healing.copy()), "Inventory rejected a Healing potion");
        helper.assertTrue(inventory.getItem(0).getCount() == 16, "Matching potions did not stack to sixteen");
        helper.assertTrue(ItemStack.matches(inventory.getItem(1), speed), "Seventeenth potion did not use a new slot");
        helper.assertTrue(ItemStack.matches(inventory.getItem(2), healing), "Different potion effects were merged");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void anvilStillRepairsItemsWithHighPriorWorkPenalty(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var item = new ItemStack(Items.IRON_SWORD);
        item.setDamageValue(100);
        item.set(DataComponents.REPAIR_COST, 63);
        var menu = new AnvilMenu(1, player.getInventory());
        menu.getSlot(0).set(item);
        menu.getSlot(1).set(new ItemStack(Items.IRON_INGOT));

        var repaired = menu.getSlot(2).getItem();
        helper.assertTrue(menu.getCost() >= 40, "High repair penalty did not reach the vanilla cap");
        helper.assertTrue(repaired.is(Items.IRON_SWORD) && repaired.getDamageValue() < item.getDamageValue(),
            "Anvil refused to repair a sword with an expensive prior-work penalty");
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void namedPetDropsTagAndRevivesWithTotem(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(CENTER);
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "CharmReviveTest"));
        player.setPos(pos.getX(), pos.getY(), pos.getZ() + 1);
        var name = Component.literal("GameTest Wolf");
        var wolf = helper.spawn(EntityType.WOLF, CENTER);
        wolf.tame(player);
        wolf.setCustomName(name);
        wolf.hurt(level.damageSources().generic(), 200.0f);
        helper.assertFalse(wolf.isAlive(), "The original wolf did not die");

        var tags = level.getEntities(EntityType.ITEM, wolf.getBoundingBox().inflate(2), entity ->
            entity.getItem().is(Items.NAME_TAG) && name.getString().equals(entity.getItem().getHoverName().getString()));
        helper.assertTrue(tags.size() == 1, "Named tame wolf did not drop one revival tag");
        var tag = tags.get(0);
        player.setItemInHand(InteractionHand.MAIN_HAND, tag.getItem().copy());
        tag.discard();
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
        player.gameMode.useItem(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND);

        var wolves = level.getEntities(EntityType.WOLF, player.getBoundingBox().inflate(3), animal ->
            animal.isAlive() && name.equals(animal.getCustomName()));
        helper.assertTrue(wolves.size() == 1, "The revival tag did not spawn one living named wolf");
        var revived = wolves.get(0);
        helper.assertTrue(player.getUUID().equals(revived.getOwnerUUID()) && revived.getHealth() == revived.getMaxHealth(),
            "Revived wolf did not retain its ownership and full health");
        helper.assertTrue(player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty(),
            "Revival did not consume both ingredients");
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void lastPlacedBlockRestocksFromInventory(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(CENTER);
        helper.setBlock(CENTER, Blocks.STONE);
        var player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "CharmRestockTest")) {
            @Override
            public void awardStat(Stat<?> stat, int amount) {
                getStats().increment(this, stat, amount);
            }
        };
        player.setPos(pos.getX(), pos.getY(), pos.getZ() - 3);
        var block = new ItemStack(Items.COBBLESTONE);
        player.setItemInHand(InteractionHand.MAIN_HAND, block);
        player.getInventory().setItem(12, new ItemStack(Items.COBBLESTONE, 8));
        PlayerTickEvent.INSTANCE.invoke(player);
        var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        player.gameMode.useItemOn(player, level, block, InteractionHand.MAIN_HAND, hit);
        helper.assertBlockPresent(Blocks.COBBLESTONE, CENTER.above());
        PlayerTickEvent.INSTANCE.invoke(player);
        helper.assertTrue(player.getMainHandItem().is(Items.COBBLESTONE) && player.getMainHandItem().getCount() == 8,
            "The placed block was not restocked");
        helper.assertTrue(player.getInventory().getItem(12).isEmpty(), "Restocking left a duplicate in inventory");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void endermitePowderIsPreservedOutsideEnd(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "CharmPowderTest"));
        var item = BuiltInRegistries.ITEM.get(Charm.id("endermite_powder"));
        var powder = new ItemStack(item, 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, powder);
        var result = player.gameMode.useItem(player, level, powder, InteractionHand.MAIN_HAND);
        helper.assertTrue(result == InteractionResult.FAIL, "Powder accepted Overworld use");
        helper.assertTrue(player.getMainHandItem().is(item) && player.getMainHandItem().getCount() == 2,
            "Failed use consumed an Endermite Powder");
        helper.assertFalse(player.getCooldowns().isOnCooldown(item), "Failed use applied a cooldown");
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void grindstoneRecyclesDiamondHorseArmor(GameTestHelper helper) {
        helper.setBlock(CENTER, Blocks.GRINDSTONE);
        var level = helper.getLevel();
        var pos = helper.absolutePos(CENTER);
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "CharmGrindTest"));
        player.setPos(pos.getX(), pos.getY(), pos.getZ() + 1);
        var access = ContainerLevelAccess.create(level, pos);
        var menu = new GrindstoneMenu(1, player.getInventory(), access);
        player.containerMenu = menu;
        var armor = new ItemStack(Items.DIAMOND_HORSE_ARMOR);
        helper.assertTrue(menu.getSlot(0).mayPlace(armor), "Grindstone rejected diamond horse armor");
        menu.getSlot(0).set(armor);
        helper.assertTrue(menu.getSlot(2).getItem().is(Items.DIAMOND), "Grinding the armor did not return a diamond");
        menu.clicked(2, 0, ClickType.PICKUP, player);
        helper.assertTrue(menu.getCarried().is(Items.DIAMOND), "Result could not be collected");
        helper.assertTrue(menu.getSlot(0).getItem().isEmpty(), "Recycling did not consume the armor");
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void smithingTemplateChangesGlintWithoutLosingEnchantments(GameTestHelper helper) {
        helper.setBlock(CENTER, Blocks.SMITHING_TABLE);
        var level = helper.getLevel();
        var pos = helper.absolutePos(CENTER);
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "CharmSmithTest"));
        player.setPos(pos.getX(), pos.getY(), pos.getZ() + 1);
        var access = ContainerLevelAccess.create(level, pos);
        var menu = new SmithingMenu(1, player.getInventory(), access);
        var template = new ItemStack(BuiltInRegistries.ITEM.get(Charm.id("glint_color_template")));
        var sword = new ItemStack(Items.IRON_SWORD);
        var sharpness = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.SHARPNESS);
        sword.enchant(sharpness, 2);
        menu.getSlot(0).set(template);
        menu.getSlot(1).set(sword);
        menu.getSlot(2).set(new ItemStack(Items.RED_DYE));

        var result = menu.getSlot(3).getItem();
        helper.assertTrue(result.is(Items.IRON_SWORD) && result.isEnchanted(), "Glint template did not keep the enchanted sword");
        helper.assertTrue(GlintColorData.get(result).color() == DyeColor.RED, "The sword did not receive a red glint");
        menu.clicked(3, 0, ClickType.PICKUP, player);
        helper.assertTrue(menu.getCarried().is(Items.IRON_SWORD), "Colored sword could not be collected");
        for (int slot = 0; slot < 3; slot++) {
            helper.assertTrue(menu.getSlot(slot).getItem().isEmpty(), "Smithing did not consume input " + slot);
        }
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void grindstoneTransfersEnchantmentsAndChargesExactCost(GameTestHelper helper) {
        helper.setBlock(CENTER, Blocks.GRINDSTONE);
        var level = helper.getLevel();
        var pos = helper.absolutePos(CENTER);
        var player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "CharmExtractTest"));
        player.setPos(pos.getX(), pos.getY(), pos.getZ() + 1);
        var access = ContainerLevelAccess.create(level, pos);
        var menu = new GrindstoneMenu(1, player.getInventory(), access);
        player.containerMenu = menu;
        var sword = new ItemStack(Items.IRON_SWORD);
        var sharpness = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.SHARPNESS);
        sword.enchant(sharpness, 2);
        sword.set(DataComponents.REPAIR_COST, 3);
        menu.getSlot(0).set(sword);
        menu.getSlot(1).set(new ItemStack(Items.BOOK, 2));
        helper.assertTrue(menu.getSlot(2).getItem().isEmpty(), "Extraction was offered without enough XP");

        player.giveExperienceLevels(20);
        menu.getSlot(1).set(new ItemStack(Items.BOOK, 2));
        var result = menu.getSlot(2).getItem();
        helper.assertTrue(result.is(Items.ENCHANTED_BOOK) && EnchantmentHelper.getEnchantmentsForCrafting(result).getLevel(sharpness) == 2, "Book did not receive Sharpness II");
        menu.clicked(2, 0, ClickType.PICKUP, player);
        helper.assertTrue(menu.getCarried().is(Items.ENCHANTED_BOOK), "Extraction result could not be collected");
        helper.assertTrue(menu.getSlot(0).getItem().isEmpty(), "Extraction did not consume the enchanted input");
        helper.assertTrue(menu.getSlot(1).getItem().getCount() == 1, "Extraction should consume exactly one blank book");
        helper.assertTrue(player.experienceLevel == 10, "Extraction did not charge for Sharpness and the input repair penalty");
        helper.succeed();
    }
    @GameTest(template = "arena")
    public static void preservingTotemStoresAndRestoresDeathInventory(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(CENTER);
        class DeathDropPlayer extends FakePlayer {
            DeathDropPlayer() {
                super(level, new GameProfile(UUID.randomUUID(), "CharmGraveTest"));
            }

            void dropDeathEquipment() {
                dropEquipment();
            }
        }

        var player = new DeathDropPlayer();
        player.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        var item = BuiltInRegistries.ITEM.get(Charm.id("totem_of_preserving"));
        var holder = BuiltInRegistries.BLOCK.get(Charm.id("totem_of_preserving_holder"));
        player.getInventory().setItem(11, new ItemStack(item));
        player.getInventory().setItem(12, new ItemStack(Items.DIAMOND, 3));
        player.dropDeathEquipment();

        helper.assertBlockPresent(holder, CENTER);
        helper.assertTrue(player.getInventory().isEmpty(), "Death inventory was not moved into the totem");
        helper.assertItemEntityNotPresent(Items.DIAMOND, CENTER, 2);

        var state = level.getBlockState(pos);
        state.entityInside(level, pos, player);
        helper.assertBlockPresent(Blocks.AIR, CENTER);
        helper.assertTrue(player.getMainHandItem().is(item), "The recovered totem did not return to inventory");
        var filled = player.getMainHandItem();
        player.gameMode.useItem(player, level, filled, InteractionHand.MAIN_HAND);
        helper.assertItemEntityCountIs(Items.DIAMOND, CENTER, 2, 3);
        helper.assertTrue(player.getMainHandItem().is(item) && player.getMainHandItem().getDamageValue() == 1,
            "The recovered totem did not spend one durability");
        helper.succeed();
    }

}
