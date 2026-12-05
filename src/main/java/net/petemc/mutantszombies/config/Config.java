package net.petemc.mutantszombies.config;

import net.minecraft.world.entity.EntityType;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.petemc.mutantszombies.MutantsZombies;

import java.util.HashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = MutantsZombies.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class Config
{
    public static boolean getBlisterZombiesSpawnNaturally() {
        return blisterZombiesSpawnNaturally;
    }

    public static boolean getCrawlersSpawnNaturally() {
        return crawlersSpawnNaturally;
    }

    public static boolean getSpittersSpawnNaturally() {
        return spittersSpawnNaturally;
    }

    public static boolean getZombieBrutesSpawnNaturally() {
        return zombieBrutesSpawnNaturally;
    }

    public static boolean getSplitHeadZombiesSpawnNaturally() {
        return splitHeadZombieSpawnNaturally;
    }

    public static boolean getMutantBrutesSpawnNaturally() {
        return mutantBrutesSpawnNaturally;
    }

    public static boolean getRottenMutantsSpawnNaturally() {
        return rottenMutantsSpawnNaturally;
    }

    public static boolean getMutantZombiesSpawnNaturally() {
        return mutantZombieSpawnNaturally;
    }

    /**
     * Spawn weight for natural spawning, read by {@link net.petemc.mutantszombies.world.ConfigSpawnsBiomeModifier}
     * when the server starts (the server config is loaded before the biome modifiers run). 0 means no spawn entry.
     */
    public static int getSpawnWeight(EntityType<?> type) {
        ForgeConfigSpec.IntValue value = SPAWN_WEIGHTS.get(ForgeRegistries.ENTITY_TYPES.getKey(type).getPath());
        if (value == null) {
            return 0;
        }
        return SPEC_SERVER.isLoaded() ? value.get() : value.getDefault();
    }

    public static boolean getSpittersBreakLogsAndLeavesAroundThem() {
        return spittersBreakLogsAndLeavesAroundThem;
    }

    public static boolean getZombieBrutesBreakLogsAndLeavesAroundThem() {
        return zombieBrutesBreakLogsAndLeavesAroundThem;
    }

    public static boolean getMutantBrutesBreakLogsAndLeavesAroundThem() {
        return mutantBrutesBreakLogsAndLeavesAroundThem;
    }

    public static boolean getZombieBrutesCharge() {
        return zombieBrutesCharge;
    }

    // Server Config
    private static final ForgeConfigSpec.Builder BUILDER_SERVER = new ForgeConfigSpec.Builder();

    private static final ForgeConfigSpec.BooleanValue BLISTER_ZOMBIES_SPAWN_NATURALLY = BUILDER_SERVER
            .comment("If true, Blister Zombies will spawn naturally | default: true")
            .define("blisterZombiesSpawnNaturally", true);

    private static final ForgeConfigSpec.BooleanValue CRAWLERS_SPAWN_NATURALLY = BUILDER_SERVER
            .comment("If true, Crawlers will spawn naturally | default: true")
            .define("crawlersSpawnNaturally", true);

    private static final ForgeConfigSpec.BooleanValue SPITTERS_SPAWN_NATURALLY = BUILDER_SERVER
            .comment("If true, Spitter Zombies will spawn naturally | default: true")
            .define("spitterZombiesSpawnNaturally", true);

    private static final ForgeConfigSpec.BooleanValue ZOMBIE_BRUTES_SPAWN_NATURALLY = BUILDER_SERVER
            .comment("If true, Zombie Brutes will spawn naturally | default: true")
            .define("zombieBrutesSpawnNaturally", true);

    private static final ForgeConfigSpec.BooleanValue SPLIT_HEAD_ZOMBIES_SPAWN_NATURALLY = BUILDER_SERVER
            .comment("If true, Split Head Zombies will spawn naturally | default: true")
            .define("splitHeadZombieSpawnNaturally", true);

    private static final ForgeConfigSpec.BooleanValue MUTANT_BRUTES_SPAWN_NATURALLY = BUILDER_SERVER
            .comment("If true, Mutant Brutes will spawn naturally | default: true")
            .define("mutantBrutesSpawnNaturally", true);

    private static final ForgeConfigSpec.BooleanValue ROTTEN_MUTANTS_SPAWN_NATURALLY = BUILDER_SERVER
            .comment("If true, Rotten Mutants will spawn naturally | default: true")
            .define("rottenMutantsSpawnNaturally", true);

    private static final ForgeConfigSpec.BooleanValue MUTANT_ZOMBIES_SPAWN_NATURALLY = BUILDER_SERVER
            .comment("If true, Mutant Zombies will spawn naturally | default: true")
            .define("mutantZombieSpawnNaturally", true);

    private static final Map<String, ForgeConfigSpec.IntValue> SPAWN_WEIGHTS = new HashMap<>();

    private static void spawnWeight(String mob, String name, String key, int def) {
        SPAWN_WEIGHTS.put(mob, BUILDER_SERVER
                .comment("Spawn weight for " + name + " (higher = more common, 0 = no natural spawning, needs a world restart) | default: " + def)
                .defineInRange(key, def, 0, 1000));
    }

    static {
        spawnWeight("blister_zombie", "Blister Zombies", "blisterZombiesSpawnWeight", 12);
        spawnWeight("crawler", "Crawlers", "crawlersSpawnWeight", 10);
        spawnWeight("spitter", "Spitters", "spittersSpawnWeight", 9);
        spawnWeight("zombie_brute", "Zombie Brutes", "zombieBrutesSpawnWeight", 8);
        spawnWeight("split_head_zombie", "Split Head Zombies", "splitHeadZombiesSpawnWeight", 12);
        spawnWeight("mutant_brute", "Mutant Brutes", "mutantBrutesSpawnWeight", 5);
        spawnWeight("rotten_mutant", "Rotten Mutants", "rottenMutantsSpawnWeight", 12);
        spawnWeight("mutant_zombie", "Mutant Zombies", "mutantZombiesSpawnWeight", 12);
    }

    private static final ForgeConfigSpec.BooleanValue SPITTERS_BREAK_LOGS_AND_LEAVES = BUILDER_SERVER
            .comment("If true, Spitters will break logs and leaves in their path | default: false")
            .define("spittersBreakLogsAndLeavesAroundThem", false);

    private static final ForgeConfigSpec.BooleanValue ZOMBIE_BRUTES_BREAK_LOGS_AND_LEAVES = BUILDER_SERVER
            .comment("If true, Zombie Brutes will break logs and leaves in their path | default: false")
            .define("zombieBrutesBreakLogsAndLeavesAroundThem", false);

    private static final ForgeConfigSpec.BooleanValue MUTANT_BRUTES_BREAK_LOGS_AND_LEAVES = BUILDER_SERVER
            .comment("If true, Mutant Brutes will break logs and leaves in their path | default: false")
            .define("mutantBrutesBreakLogsAndLeavesAroundThem", false);

    private static final ForgeConfigSpec.BooleanValue ZOMBIE_BRUTES_CHARGE = BUILDER_SERVER
            .comment("If true, Zombie Brutes will charge at their target from a distance | default: true")
            .define("zombieBrutesCharge", true);

    public static final ForgeConfigSpec SPEC_SERVER = BUILDER_SERVER.build();

    private static boolean blisterZombiesSpawnNaturally = true;
    private static boolean crawlersSpawnNaturally = true;
    private static boolean spittersSpawnNaturally = true;
    private static boolean zombieBrutesSpawnNaturally = true;
    private static boolean splitHeadZombieSpawnNaturally = true;
    private static boolean mutantBrutesSpawnNaturally = true;
    private static boolean rottenMutantsSpawnNaturally = true;
    private static boolean mutantZombieSpawnNaturally = true;
    private static boolean spittersBreakLogsAndLeavesAroundThem = false;
    private static boolean zombieBrutesBreakLogsAndLeavesAroundThem = false;
    private static boolean mutantBrutesBreakLogsAndLeavesAroundThem = false;
    private static boolean zombieBrutesCharge = true;

    @SubscribeEvent
    static void onLoad(final ModConfigEvent event)
    {
        if (SPEC_SERVER.isLoaded()) {
            MutantsZombies.LOGGER.info("Loading {} server config", MutantsZombies.MOD_ID);
            blisterZombiesSpawnNaturally = BLISTER_ZOMBIES_SPAWN_NATURALLY.get();
            crawlersSpawnNaturally = CRAWLERS_SPAWN_NATURALLY.get();
            spittersSpawnNaturally = SPITTERS_SPAWN_NATURALLY.get();
            zombieBrutesSpawnNaturally = ZOMBIE_BRUTES_SPAWN_NATURALLY.get();
            splitHeadZombieSpawnNaturally = SPLIT_HEAD_ZOMBIES_SPAWN_NATURALLY.get();
            mutantBrutesSpawnNaturally = MUTANT_BRUTES_SPAWN_NATURALLY.get();
            rottenMutantsSpawnNaturally = ROTTEN_MUTANTS_SPAWN_NATURALLY.get();
            mutantZombieSpawnNaturally = MUTANT_ZOMBIES_SPAWN_NATURALLY.get();
            spittersBreakLogsAndLeavesAroundThem = SPITTERS_BREAK_LOGS_AND_LEAVES.get();
            zombieBrutesBreakLogsAndLeavesAroundThem = ZOMBIE_BRUTES_BREAK_LOGS_AND_LEAVES.get();
            mutantBrutesBreakLogsAndLeavesAroundThem = MUTANT_BRUTES_BREAK_LOGS_AND_LEAVES.get();
            zombieBrutesCharge = ZOMBIE_BRUTES_CHARGE.get();
        }
    }
}
