package com.tacloot;

import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.NoFeatureConfig;

import java.util.Random;

/**
 * O mundo e dividido em celulas de NxN chunks. Cada celula tem (com uma chance) UM ponto de loot,
 * cuja posicao e sorteada de forma deterministica a partir da seed do mundo + coordenadas da celula.
 * Assim os pontos ficam espalhados de forma uniforme e sao reproduziveis pela seed.
 */
public class LootPointFeature extends Feature<NoFeatureConfig> {
    private static final long SALT = 0x7AC10071L;

    public LootPointFeature() {
        super(NoFeatureConfig.CODEC);
    }

    @Override
    public boolean place(ISeedReader world, ChunkGenerator generator, Random unused, BlockPos origin,
                         NoFeatureConfig config) {
        if (!TacItems.hasAny()) {
            return false;
        }

        int spacing = TacLootConfig.SPACING_CHUNKS.get();
        int chunkX = origin.getX() >> 4;
        int chunkZ = origin.getZ() >> 4;
        int cellX = Math.floorDiv(chunkX, spacing);
        int cellZ = Math.floorDiv(chunkZ, spacing);

        long s = world.getSeed() ^ (cellX * 341873128712L) ^ (cellZ * 132897987541L) ^ SALT;
        Random r = new Random(mix(s));

        // Todos os sorteios sao feitos antes de qualquer "return" para manter o resultado deterministico.
        boolean exists = r.nextDouble() < TacLootConfig.SPAWN_CHANCE.get();
        int targetChunkX = cellX * spacing + r.nextInt(spacing);
        int targetChunkZ = cellZ * spacing + r.nextInt(spacing);
        int offX = r.nextInt(16);
        int offZ = r.nextInt(16);
        boolean rare = r.nextDouble() < TacLootConfig.RARE_CHANCE.get();

        if (!exists || chunkX != targetChunkX || chunkZ != targetChunkZ) {
            return false;
        }

        int x = origin.getX() + offX;
        int z = origin.getZ() + offZ;
        int y = world.getHeight(Heightmap.Type.WORLD_SURFACE_WG, x, z);
        BlockPos pos = new BlockPos(x, y, z);
        BlockState ground = world.getBlockState(pos.below());

        if (!world.isEmptyBlock(pos)
                || !ground.getFluidState().isEmpty()
                || ground.getMaterial() == Material.LEAVES) {
            return false;
        }
        Biome.Category cat = world.getBiome(pos).getBiomeCategory();
        if (cat == Biome.Category.OCEAN || cat == Biome.Category.RIVER) {
            return false;
        }

        return LootPointPlacer.place(world, pos, r, rare);
    }

    private static long mix(long z) {
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }
}
