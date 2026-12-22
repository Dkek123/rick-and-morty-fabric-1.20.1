package dev.dkk.rickmorty.world;

import dev.dkk.rickmorty.entity.ModEntities;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.world.biome.BiomeKeys;

/** Makes the new creatures native inhabitants of the two new rift realms. */
public final class RiftMobSpawnRegistry {
    private RiftMobSpawnRegistry() {}

    public static void register() {
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(BiomeKeys.END_HIGHLANDS),
                SpawnGroup.MONSTER, ModEntities.RIFT_STALKER, 36, 1, 3);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(BiomeKeys.END_MIDLANDS),
                SpawnGroup.MONSTER, ModEntities.VOID_LEECH, 52, 1, 3);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(BiomeKeys.BADLANDS),
                SpawnGroup.MONSTER, ModEntities.CRONENBERG_BRUTE, 7, 1, 1);
    }
}
