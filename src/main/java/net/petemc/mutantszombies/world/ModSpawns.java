package net.petemc.mutantszombies.world;

import net.fabricmc.fabric.api.biome.v1.BiomeModificationContext;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.petemc.mutantszombies.MutantsZombies;
import net.petemc.mutantszombies.config.Config;
import net.petemc.mutantszombies.entity.ModEntities;

/**
 * Natural spawns in all overworld biomes, weight from the config ({@link Config#getSpawnWeight}). Fabric runs biome
 * modifications every time a world loads, so a changed weight applies after a world restart. The biome and
 * difficulty checks (no Mushroom Fields, no Deep Dark, not in Peaceful) are in the spawn placements of each mob.
 */
public final class ModSpawns {
    private ModSpawns() {
    }

    public static void register() {
        addSpawn(ModEntities.BLISTER_ZOMBIE, 1, 3);
        addSpawn(ModEntities.CRAWLER, 2, 4);
        addSpawn(ModEntities.SPITTER, 1, 1);
        addSpawn(ModEntities.ZOMBIE_BRUTE, 1, 1);
        addSpawn(ModEntities.SPLIT_HEAD_ZOMBIE, 1, 2);
        addSpawn(ModEntities.MUTANT_BRUTE, 1, 1);
        addSpawn(ModEntities.ROTTEN_MUTANT, 1, 2);
        addSpawn(ModEntities.MUTANT_ZOMBIE, 1, 3);
    }

    private static void addSpawn(EntityType<?> type, int minCount, int maxCount) {
        ResourceLocation id = EntityType.getKey(type);
        BiomeModifications.create(ResourceLocation.fromNamespaceAndPath(MutantsZombies.MOD_ID, id.getPath() + "_spawns"))
                .add(ModificationPhase.ADDITIONS, BiomeSelectors.tag(BiomeTags.IS_OVERWORLD), (BiomeModificationContext context) -> {
                    int weight = Config.getSpawnWeight(type);
                    if (weight > 0) {
                        context.getSpawnSettings().addSpawn(type.getCategory(),
                                new MobSpawnSettings.SpawnerData(type, weight, minCount, maxCount));
                    }
                });
    }
}
