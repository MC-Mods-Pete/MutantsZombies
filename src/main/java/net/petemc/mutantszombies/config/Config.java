package net.petemc.mutantszombies.config;

import me.shedaniel.autoconfig.AutoConfig;
import net.minecraft.util.Mth;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.ConfigHolder;
import me.shedaniel.autoconfig.annotation.ConfigEntry;
import me.shedaniel.autoconfig.serializer.JanksonConfigSerializer;
import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.Comment;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.petemc.mutantszombies.MutantsZombies;

/**
 * Main config (config/mutantszombies.json5), edited in game through Mod Menu. The getters read the current values,
 * so changes from the config screen apply at once; the spawn weights are read when a world loads (needs a world restart).
 */
@me.shedaniel.autoconfig.annotation.Config(name = MutantsZombies.MOD_ID)
public class Config implements ConfigData
{
    // a constant, not an option: Cloth Config lists every field of this class in the config screen
    @ConfigEntry.Gui.Excluded
    private static final int MAX_SPAWN_WEIGHT = 1000;

    @ConfigEntry.Gui.Excluded
    private static ConfigHolder<Config> holder;

    public static void init() {
        holder = AutoConfig.register(Config.class, JanksonConfigSerializer::new);
    }

    private static Config get() {
        return holder.getConfig();
    }

    public static boolean getBlisterZombiesSpawnNaturally() {
        return get().blisterZombiesSpawnNaturally;
    }

    public static boolean getCrawlersSpawnNaturally() {
        return get().crawlersSpawnNaturally;
    }

    public static boolean getSpittersSpawnNaturally() {
        return get().spittersSpawnNaturally;
    }

    public static boolean getZombieBrutesSpawnNaturally() {
        return get().zombieBrutesSpawnNaturally;
    }

    public static boolean getSplitHeadZombiesSpawnNaturally() {
        return get().splitHeadZombiesSpawnNaturally;
    }

    public static boolean getMutantBrutesSpawnNaturally() {
        return get().mutantBrutesSpawnNaturally;
    }

    public static boolean getRottenMutantsSpawnNaturally() {
        return get().rottenMutantsSpawnNaturally;
    }

    public static boolean getMutantZombiesSpawnNaturally() {
        return get().mutantZombiesSpawnNaturally;
    }

    /**
     * Spawn weight for natural spawning, read by {@link net.petemc.mutantszombies.world.ModSpawns} when a world loads.
     * 0 means no spawn entry.
     */
    public static int getSpawnWeight(EntityType<?> type) {
        Config config = get();
        return switch (BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath()) {
            case "blister_zombie" -> config.blisterZombiesSpawnWeight;
            case "crawler" -> config.crawlersSpawnWeight;
            case "spitter" -> config.spittersSpawnWeight;
            case "zombie_brute" -> config.zombieBrutesSpawnWeight;
            case "split_head_zombie" -> config.splitHeadZombiesSpawnWeight;
            case "mutant_brute" -> config.mutantBrutesSpawnWeight;
            case "rotten_mutant" -> config.rottenMutantsSpawnWeight;
            case "mutant_zombie" -> config.mutantZombiesSpawnWeight;
            default -> 0;
        };
    }

    public static boolean getSpittersBreakLogsAndLeavesAroundThem() {
        return get().spittersBreakLogsAndLeavesAroundThem;
    }

    public static boolean getZombieBrutesBreakLogsAndLeavesAroundThem() {
        return get().zombieBrutesBreakLogsAndLeavesAroundThem;
    }

    public static boolean getMutantBrutesBreakLogsAndLeavesAroundThem() {
        return get().mutantBrutesBreakLogsAndLeavesAroundThem;
    }

    public static boolean getZombieBrutesCharge() {
        return get().zombieBrutesCharge;
    }

    @Override
    public void validatePostLoad() {
        blisterZombiesSpawnWeight = Mth.clamp(blisterZombiesSpawnWeight, 0, MAX_SPAWN_WEIGHT);
        crawlersSpawnWeight = Mth.clamp(crawlersSpawnWeight, 0, MAX_SPAWN_WEIGHT);
        spittersSpawnWeight = Mth.clamp(spittersSpawnWeight, 0, MAX_SPAWN_WEIGHT);
        zombieBrutesSpawnWeight = Mth.clamp(zombieBrutesSpawnWeight, 0, MAX_SPAWN_WEIGHT);
        splitHeadZombiesSpawnWeight = Mth.clamp(splitHeadZombiesSpawnWeight, 0, MAX_SPAWN_WEIGHT);
        mutantBrutesSpawnWeight = Mth.clamp(mutantBrutesSpawnWeight, 0, MAX_SPAWN_WEIGHT);
        rottenMutantsSpawnWeight = Mth.clamp(rottenMutantsSpawnWeight, 0, MAX_SPAWN_WEIGHT);
        mutantZombiesSpawnWeight = Mth.clamp(mutantZombiesSpawnWeight, 0, MAX_SPAWN_WEIGHT);
    }

    @ConfigEntry.Gui.Tooltip()
    @Comment("If true, Blister Zombies will spawn naturally | default: true")
    public boolean blisterZombiesSpawnNaturally = true;

    @ConfigEntry.Gui.Tooltip()
    @Comment("If true, Crawlers will spawn naturally | default: true")
    public boolean crawlersSpawnNaturally = true;

    @ConfigEntry.Gui.Tooltip()
    @Comment("If true, Spitter Zombies will spawn naturally | default: true")
    public boolean spittersSpawnNaturally = true;

    @ConfigEntry.Gui.Tooltip()
    @Comment("If true, Zombie Brutes will spawn naturally | default: true")
    public boolean zombieBrutesSpawnNaturally = true;

    @ConfigEntry.Gui.Tooltip()
    @Comment("If true, Split Head Zombies will spawn naturally | default: true")
    public boolean splitHeadZombiesSpawnNaturally = true;

    @ConfigEntry.Gui.Tooltip()
    @Comment("If true, Mutant Brutes will spawn naturally | default: true")
    public boolean mutantBrutesSpawnNaturally = true;

    @ConfigEntry.Gui.Tooltip()
    @Comment("If true, Rotten Mutants will spawn naturally | default: true")
    public boolean rottenMutantsSpawnNaturally = true;

    @ConfigEntry.Gui.Tooltip()
    @Comment("If true, Mutant Zombies will spawn naturally | default: true")
    public boolean mutantZombiesSpawnNaturally = true;

    @ConfigEntry.Gui.Tooltip()
    @Comment("Spawn weight for Blister Zombies (higher = more common, 0 = no natural spawning, needs a world restart) | default: 12")
    public int blisterZombiesSpawnWeight = 12;

    @ConfigEntry.Gui.Tooltip()
    @Comment("Spawn weight for Crawlers (higher = more common, 0 = no natural spawning, needs a world restart) | default: 15")
    public int crawlersSpawnWeight = 15;

    @ConfigEntry.Gui.Tooltip()
    @Comment("Spawn weight for Spitters (higher = more common, 0 = no natural spawning, needs a world restart) | default: 9")
    public int spittersSpawnWeight = 9;

    @ConfigEntry.Gui.Tooltip()
    @Comment("Spawn weight for Zombie Brutes (higher = more common, 0 = no natural spawning, needs a world restart) | default: 8")
    public int zombieBrutesSpawnWeight = 8;

    @ConfigEntry.Gui.Tooltip()
    @Comment("Spawn weight for Split Head Zombies (higher = more common, 0 = no natural spawning, needs a world restart) | default: 12")
    public int splitHeadZombiesSpawnWeight = 12;

    @ConfigEntry.Gui.Tooltip()
    @Comment("Spawn weight for Mutant Brutes (higher = more common, 0 = no natural spawning, needs a world restart) | default: 5")
    public int mutantBrutesSpawnWeight = 5;

    @ConfigEntry.Gui.Tooltip()
    @Comment("Spawn weight for Rotten Mutants (higher = more common, 0 = no natural spawning, needs a world restart) | default: 12")
    public int rottenMutantsSpawnWeight = 12;

    @ConfigEntry.Gui.Tooltip()
    @Comment("Spawn weight for Mutant Zombies (higher = more common, 0 = no natural spawning, needs a world restart) | default: 14")
    public int mutantZombiesSpawnWeight = 14;

    @ConfigEntry.Gui.Tooltip()
    @Comment("If true, Spitters will break logs and leaves in their path | default: false")
    public boolean spittersBreakLogsAndLeavesAroundThem = false;

    @ConfigEntry.Gui.Tooltip()
    @Comment("If true, Zombie Brutes will break logs and leaves in their path | default: false")
    public boolean zombieBrutesBreakLogsAndLeavesAroundThem = false;

    @ConfigEntry.Gui.Tooltip()
    @Comment("If true, Mutant Brutes will break logs and leaves in their path | default: false")
    public boolean mutantBrutesBreakLogsAndLeavesAroundThem = false;

    @ConfigEntry.Gui.Tooltip()
    @Comment("If true, Zombie Brutes will charge at their target from a distance | default: true")
    public boolean zombieBrutesCharge = true;
}
