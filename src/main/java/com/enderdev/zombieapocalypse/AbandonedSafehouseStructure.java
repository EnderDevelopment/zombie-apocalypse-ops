package com.enderdev.zombieapocalypse;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

import java.util.Optional;

/**
 * A ruined safehouse with barricades, a campfire and loot chests.
 * Generated as a single piece, like BuriedTreasureStructure.
 */
public class AbandonedSafehouseStructure extends Structure {
    public static final MapCodec<AbandonedSafehouseStructure> CODEC = simpleCodec(AbandonedSafehouseStructure::new);

    public AbandonedSafehouseStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        return onTopOfChunkCenter(
                context,
                net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG,
                builder -> generatePieces(builder, context));
    }

    private static void generatePieces(StructurePiecesBuilder builder, GenerationContext context) {
        ChunkPos chunkPos = context.chunkPos();
        RandomSource random = context.random();
        int x = chunkPos.getMiddleBlockX();
        int z = chunkPos.getMiddleBlockZ();
        int y = context.chunkGenerator().getFirstOccupiedHeight(
                x, z, net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG,
                context.heightAccessor(), context.randomState());
        builder.addPiece(new SafehousePiece(random, x, y + 1, z));
    }

    @Override
    public StructureType<?> type() {
        return ZombieApocalypse.ABANDONED_SAFEHOUSE;
    }
}
