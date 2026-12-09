package net.petemc.mutantszombies.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import net.minecraft.core.registries.BuiltInRegistries;
import net.petemc.mutantszombies.config.Config;
import org.jetbrains.annotations.NotNull;

/**
 * Like forge:add_spawns, but the weight comes from the server config ({@link Config#getSpawnWeight}).
 * Biome modifiers run on every server start, so a changed weight applies after a world restart.
 */
public record ConfigSpawnsBiomeModifier(HolderSet<Biome> biomes, EntityType<?> entity, int minCount, int maxCount)
        implements BiomeModifier {

    public static final MapCodec<ConfigSpawnsBiomeModifier> CODEC = RecordCodecBuilder.mapCodec(builder -> builder.group(
            Biome.LIST_CODEC.fieldOf("biomes").forGetter(ConfigSpawnsBiomeModifier::biomes),
            BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("entity").forGetter(ConfigSpawnsBiomeModifier::entity),
            Codec.intRange(1, 64).fieldOf("min_count").forGetter(ConfigSpawnsBiomeModifier::minCount),
            Codec.intRange(1, 64).fieldOf("max_count").forGetter(ConfigSpawnsBiomeModifier::maxCount)
    ).apply(builder, ConfigSpawnsBiomeModifier::new));

    @Override
    public void modify(RegistryAccess registries, Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase != Phase.ADD || !this.biomes.contains(biome)) {
            return;
        }
        int weight = Config.getSpawnWeight(this.entity);
        if (weight > 0) {
            builder.getMobSpawnSettings().addSpawn(this.entity, this.entity.getCategory(), weight,
                    UniformInt.of(this.minCount, this.maxCount));
        }
    }

    @Override
    public @NotNull MapCodec<? extends BiomeModifier> codec() {
        return ModBiomeModifiers.CONFIG_SPAWNS.get();
    }
}
