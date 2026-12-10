package com.enderdev.zombieapocalypse;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.StructureManager;

/**
 * A ruined safehouse: cracked walls, barricaded windows, a campfire and
 * supply chests holding apocalypse survival loot.
 */
public class SafehousePiece extends StructurePiece {
    private static final int WIDTH = 11;   // X extent (local 0..10)
    private static final int DEPTH = 11;   // Z extent (local 0..10)
    private static final int HEIGHT = 6;   // Y extent (local 0..5)

    public SafehousePiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(ZombieApocalypse.SAFEHOUSE_PIECE, tag);
        setOrientation(Direction.SOUTH);
    }

    public SafehousePiece(RandomSource random, int x, int y, int z) {
        super(ZombieApocalypse.SAFEHOUSE_PIECE, 0,
                makeBoundingBox(x, y, z, Direction.SOUTH, WIDTH, HEIGHT, DEPTH));
        setOrientation(Direction.SOUTH);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        // No extra data needed; orientation is saved by the base class.
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator chunkGenerator,
                            RandomSource random, BoundingBox box, net.minecraft.world.level.ChunkPos chunkPos,
                            BlockPos pos) {
        // Foundation
        for (int x = 0; x < WIDTH; x++) {
            for (int z = 0; z < DEPTH; z++) {
                fillColumnDown(level, Blocks.COBBLED_DEEPSLATE.defaultBlockState(), x, -1, z, box);
            }
        }

        BlockState wall = Blocks.COBBLESTONE.defaultBlockState();
        BlockState cracked = Blocks.COBBLED_DEEPSLATE.defaultBlockState();
        BlockState mossy = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState floor = Blocks.SPRUCE_PLANKS.defaultBlockState();

        // Floor
        generateBox(level, box, 1, 0, 1, WIDTH - 2, 0, DEPTH - 2, floor, floor, false);

        // Walls with random ruined/missing blocks
        for (int y = 1; y <= 4; y++) {
            for (int x = 0; x < WIDTH; x++) {
                maybeGenerateBlock(level, box, random, 0.15f, x, y, 0, random.nextBoolean() ? wall : cracked);
                maybeGenerateBlock(level, box, random, 0.15f, x, y, DEPTH - 1, random.nextBoolean() ? wall : cracked);
            }
            for (int z = 0; z < DEPTH; z++) {
                maybeGenerateBlock(level, box, random, 0.15f, 0, y, z, random.nextBoolean() ? mossy : cracked);
                maybeGenerateBlock(level, box, random, 0.15f, WIDTH - 1, y, z, random.nextBoolean() ? mossy : cracked);
            }
        }

        // South entrance gap (doorway, local x=5, z=10, y=1..2)
        generateAirBox(level, box, 5, 1, DEPTH - 1, 5, 2, DEPTH - 1);

        // Interior air space
        generateAirBox(level, box, 1, 1, 1, WIDTH - 2, 4, DEPTH - 2);

        // Barricaded windows on the north wall
        BlockState plank = Blocks.SPRUCE_FENCE.defaultBlockState();
        placeBlock(level, plank, 3, 1, 0, box);
        placeBlock(level, plank, 3, 2, 0, box);
        generateAirBox(level, box, 3, 1, 0, 3, 2, 0);
        placeBlock(level, plank, 3, 2, 0, box);

        // Campfire in the middle of the room
        placeBlock(level, Blocks.CAMPFIRE.defaultBlockState(), 5, 1, 4, box);

        // Roof (partially collapsed, stone slab-ish with gaps)
        BlockState roof = Blocks.COBBLESTONE_STAIRS.defaultBlockState();
        for (int x = 0; x < WIDTH; x++) {
            for (int z = 0; z < DEPTH; z++) {
                maybeGenerateBlock(level, box, random, 0.3f, x, 5, z, roof);
            }
        }

        // Loot chests (supply cache + medical corner)
        createChest(level, box, random, 1, 1, 1,
                BuiltInLootTables.SPAWN_BONUS_CHEST);
        createChest(level, box, random, WIDTH - 2, 1, 1,
                BuiltInLootTables.SIMPLE_DUNGEON);
    }
}
