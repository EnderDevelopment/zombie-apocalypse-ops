package com.enderdev.zombieapocalypse;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.StructureType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Zombie Apocalypse mod entrypoint.
 * Registers the abandoned safehouse structure and its piece type.
 */
public class ZombieApocalypse implements ModInitializer {
    public static final String MOD_ID = "zombieapocalypse";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final StructureType<AbandonedSafehouseStructure> ABANDONED_SAFEHOUSE =
            Registry.register(
                    BuiltInRegistries.STRUCTURE_TYPE,
                    Identifier.fromNamespaceAndPath(MOD_ID, "abandoned_safehouse"),
                    new StructureType<>() {
                        @Override
                        public com.mojang.serialization.MapCodec<AbandonedSafehouseStructure> codec() {
                            return AbandonedSafehouseStructure.CODEC;
                        }
                    });

    public static final StructurePieceType SAFEHOUSE_PIECE = Registry.register(
            BuiltInRegistries.STRUCTURE_PIECE,
            Identifier.fromNamespaceAndPath(MOD_ID, "safehouse"),
            SafehousePiece::new);

    @Override
    public void onInitialize() {
        LOGGER.info("Zombie Apocalypse structures registered - good luck out there.");
    }
}
