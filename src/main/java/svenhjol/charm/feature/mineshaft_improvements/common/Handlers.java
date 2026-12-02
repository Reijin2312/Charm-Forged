package svenhjol.charm.feature.mineshaft_improvements.common;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.MinecartChest;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.structures.MineshaftPieces;
import svenhjol.charm.mixin.feature.mineshaft_improvements.MineshaftPieceAccessor;
import net.minecraft.world.level.levelgen.structure.structures.MineshaftPieces.MineShaftCorridor;
import net.minecraft.world.level.levelgen.structure.structures.MineshaftStructure;
import svenhjol.charm.charmony.feature.FeatureHolder;
import svenhjol.charm.feature.mineshaft_improvements.MineshaftImprovements;

import java.util.List;

public final class Handlers extends FeatureHolder<MineshaftImprovements> {
    public Handlers(MineshaftImprovements feature) {
        super(feature);
    }

    public void generatePiece(StructurePiece piece, WorldGenLevel level, RandomSource random, BoundingBox box) {
        // Don't add any decoration to mesa mineshafts.
        if (((MineshaftPieceAccessor) piece).charm$getType() == MineshaftStructure.Type.MESA) return;

        if (piece instanceof MineShaftCorridor) {
            decorateCorridor((MineShaftCorridor)piece, level, random, box);
        } else if (piece instanceof MineshaftPieces.MineShaftRoom) {
            decorateRoom((MineshaftPieces.MineShaftRoom)piece, level, random, box);
        }
    }

    public void decorateCorridor(MineShaftCorridor piece, WorldGenLevel level, RandomSource random, BoundingBox box) {
        var registers = feature().registers;

        if (feature().floorBlockChance() > 0 || feature().ceilingBlockChance() > 0) {
            for (var x = 0; x < 3; x++) {
                if (x == 1 && random.nextFloat() < 0.08F) {
                    continue; // Rarely, spawn some block in the middle of the corridor.
                }

                for (var z = 0; z < 7; z++) {
                    var validCeiling = piece.isSupportingBox(level, box, x, x, 2, z);
                    var validFloor = validFloorBlock(piece, level, x, 0, z, box);
                    if (!validCeiling) continue;

                    if (validFloor && !registers.blocksForFloor.isEmpty() && random.nextFloat() < feature().floorBlockChance() && piece.hasSturdyNeighbours(level, box, x, 0, z, 2)) {
                        var state = getRandom(registers.blocksForFloor, random);
                        piece.placeBlock(level, state, x, 0, z, box);
                    } else if (!registers.blocksForCeiling.isEmpty() && random.nextFloat() < feature().ceilingBlockChance() && piece.hasSturdyNeighbours(level, box, x, 2, z, 2)) {
                        var state = getRandom(registers.blocksForCeiling, random);

                        // if the ceiling block is a chain then attach a hanging lantern to it
                        if (state.getBlock() == Blocks.IRON_CHAIN) {
                            piece.placeBlock(level, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true), x, 1, z, box);
                        }

                        piece.placeBlock(level, state, x, 2, z, box);
                    }
                }
            }
        }

        if (!registers.blocksForPile.isEmpty() && random.nextFloat() < feature().blockPileChance()) {
            var z = random.nextInt(7);
            if (validFloorBlock(piece, level, 1, 0, z, box)) {
                var state1 = getRandom(registers.blocksForPile, random);
                var state2 = getRandom(registers.blocksForPile, random);

                for (var iy = 0; iy < 3; iy++) {
                    for (var ix = 0; ix <= 2; ix++) {
                        for (var iz = Math.max(0, z - 1); iz <= Math.min(6, z + 1); iz++) {
                            var valid = validFloorBlock(piece, level, ix, iy, iz, box);
                            if (valid && random.nextFloat() < 0.7F) {
                                var useState = random.nextBoolean() ? state1 : state2;
                                piece.placeBlock(level, useState, ix, iy, iz, box);
                            }
                        }
                    }
                }
            }
        }

        if (!registers.minecartLoot.isEmpty() && random.nextFloat() < feature().minecartChance()) {
            var y = piece.getWorldY(0);
            var x = piece.getWorldX(1, 0);
            var z = piece.getWorldZ(1, 0);
            var cartPos = new BlockPos(x, y, z);
            var loot = registers.minecartLoot
                .get(random.nextInt(registers.minecartLoot.size()));

            if (box.isInside(cartPos) && level.getBlockState(cartPos).isAir() && Blocks.RAIL.defaultBlockState().canSurvive(level, cartPos)) {
                var blockState = Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, random.nextBoolean() ? RailShape.NORTH_SOUTH : RailShape.EAST_WEST);
                piece.placeBlock(level, blockState, 1, 0, 0, box);

                EntityType<? extends AbstractMinecart> type = EntityTypes.MINECART;
                if (random.nextFloat() < 0.4F) {
                    type = EntityTypes.CHEST_MINECART;
                } else if (random.nextFloat() < 0.4F) {
                    type = EntityTypes.TNT_MINECART;
                } else if (random.nextFloat() < 0.4F) {
                    type = EntityTypes.FURNACE_MINECART;
                }
                var minecart = AbstractMinecart.createMinecart(level.getLevel(), cartPos.getX() + 0.5D,
                    cartPos.getY() + 0.5D, cartPos.getZ() + 0.5D, type, EntitySpawnReason.STRUCTURE, ItemStack.EMPTY, null);
                if (minecart != null) {
                    if (minecart instanceof MinecartChest chest) {
                        chest.setLootTable(loot, random.nextLong());
                    }
                    level.addFreshEntity(minecart);
                }
            }
        }
    }

    public void decorateRoom(MineshaftPieces.MineShaftRoom piece, WorldGenLevel level, RandomSource random, BoundingBox box) {
        var registers = feature().registers;

        if (!registers.blocksForRoom.isEmpty() && !registers.decorationsForRoom.isEmpty()) {
            var room = piece.getBoundingBox();
            int minX = Math.max(room.minX(), box.minX());
            int maxX = Math.min(room.maxX(), box.maxX());
            int minZ = Math.max(room.minZ(), box.minZ());
            int maxZ = Math.min(room.maxZ(), box.maxZ());

            for (int height = 1; height <= 2; height++) {
                int y = room.minY() + height;
                if (y < box.minY() || y > box.maxY()) continue;
                for (int x = minX; x <= maxX; x++) {
                    for (int z = minZ; z <= maxZ; z++) {
                        if (random.nextFloat() < feature().roomBlockChance()) {
                            BlockState state;

                            if (height == 1) {
                                state = random.nextFloat() < 0.5F ? getRandom(registers.blocksForRoom, random) : getRandom(registers.decorationsForRoom, random);
                            } else {
                                if (random.nextFloat() < 0.5F) continue;
                                state = getRandom(registers.blocksForRoom, random);
                            }

                            var pos = new BlockPos(x, y, z);
                            if (level.isEmptyBlock(pos)
                                && level.getBlockState(pos.below()).isCollisionShapeFullBlock(level, pos.below())
                                && !level.canSeeSkyFromBelowWater(pos)) {
                                level.setBlock(pos, state, 11);
                            }
                        }
                    }
                }
            }
        }
    }

    public boolean validFloorBlock(StructurePiece piece, WorldGenLevel level, int x, int y, int z, BoundingBox box) {
        var blockpos = new BlockPos(
            piece.getWorldX(x, z),
            piece.getWorldY(y),
            piece.getWorldZ(x, z)
        );

        if (!box.isInside(blockpos)) return false;
        var below = level.getBlockState(blockpos.below());
        return below.canOcclude()
            && !(below.getBlock() instanceof SlabBlock)
            && level.isEmptyBlock(blockpos.above());
    }

    public BlockState getRandom(List<BlockState> blocks, RandomSource random) {
        if (blocks.isEmpty()) {
            return Blocks.AIR.defaultBlockState();
        }

        return blocks.get(random.nextInt(blocks.size()));
    }
}
