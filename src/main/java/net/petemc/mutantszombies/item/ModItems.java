package net.petemc.mutantszombies.item;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.petemc.mutantszombies.MutantsZombies;
import net.petemc.mutantszombies.entity.ModEntities;

public class ModItems {
    public static final Item BLISTER_ZOMBIE_SPAWN_EGG = registerSpawnEgg("blister_zombie_spawn_egg",
            ModEntities.BLISTER_ZOMBIE, -9543345, -10987735);

    public static final Item CRAWLER_SPAWN_EGG = registerSpawnEgg("crawler_spawn_egg",
            ModEntities.CRAWLER, -10027264, -6684775);

    public static final Item ZOMBIE_BRUTE_SPAWN_EGG = registerSpawnEgg("zombie_brute_spawn_egg",
            ModEntities.ZOMBIE_BRUTE, -16764109, -16738048);

    public static final Item SPITTER_SPAWN_EGG = registerSpawnEgg("spitter_spawn_egg",
            ModEntities.SPITTER, -10066432, -13408768);

    public static final Item SPLIT_HEAD_ZOMBIE_SPAWN_EGG = registerSpawnEgg("split_head_zombie_spawn_egg",
            ModEntities.SPLIT_HEAD_ZOMBIE, -10063432, -13428768);

    public static final Item MUTANT_BRUTE_SPAWN_EGG = registerSpawnEgg("mutant_brute_spawn_egg",
            ModEntities.MUTANT_BRUTE, -10063452, -13448768);

    public static final Item ROTTEN_MUTANT_SPAWN_EGG = registerSpawnEgg("rotten_mutant_spawn_egg",
            ModEntities.ROTTEN_MUTANT, -10042452, -13244638);

    public static final Item MUTANT_ZOMBIE_SPAWN_EGG = registerSpawnEgg("mutant_zombie_spawn_egg",
            ModEntities.MUTANT_ZOMBIE, -10040052, -3244638);

    private static Item registerSpawnEgg(String name, EntityType<? extends Mob> type, int background, int highlight) {
        return Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(MutantsZombies.MOD_ID, name),
                new SpawnEggItem(type, background, highlight, new Item.Properties()));
    }

    /** Registers the items (class loading) and puts the spawn eggs into the Spawn Eggs creative tab. */
    public static void registerItems() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.SPAWN_EGGS).register(entries -> {
            entries.accept(BLISTER_ZOMBIE_SPAWN_EGG);
            entries.accept(CRAWLER_SPAWN_EGG);
            entries.accept(ZOMBIE_BRUTE_SPAWN_EGG);
            entries.accept(SPITTER_SPAWN_EGG);
            entries.accept(SPLIT_HEAD_ZOMBIE_SPAWN_EGG);
            entries.accept(MUTANT_BRUTE_SPAWN_EGG);
            entries.accept(ROTTEN_MUTANT_SPAWN_EGG);
            entries.accept(MUTANT_ZOMBIE_SPAWN_EGG);
        });
    }
}
