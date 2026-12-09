package net.petemc.mutantszombies.item;

import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.petemc.mutantszombies.MutantsZombies;
import net.petemc.mutantszombies.entity.ModEntities;

public class ModItems {
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(MutantsZombies.MOD_ID);

    // Since 1.21.5 spawn eggs have their own texture (textures/item/<name>_spawn_egg.png, tinted in items/<name>_spawn_egg.json)
    // instead of two colors. Entity types are registered before items, so the entity types exist here.
    public static final DeferredItem<SpawnEggItem> BLISTER_ZOMBIE_SPAWN_EGG = ITEMS.registerItem("blister_zombie_spawn_egg",
            properties -> new SpawnEggItem(properties.spawnEgg(ModEntities.BLISTER_ZOMBIE.get())));

    public static final DeferredItem<SpawnEggItem> CRAWLER_SPAWN_EGG = ITEMS.registerItem("crawler_spawn_egg",
            properties -> new SpawnEggItem(properties.spawnEgg(ModEntities.CRAWLER.get())));

    public static final DeferredItem<SpawnEggItem> ZOMBIE_BRUTE_SPAWN_EGG = ITEMS.registerItem("zombie_brute_spawn_egg",
            properties -> new SpawnEggItem(properties.spawnEgg(ModEntities.ZOMBIE_BRUTE.get())));

    public static final DeferredItem<SpawnEggItem> SPITTER_SPAWN_EGG = ITEMS.registerItem("spitter_spawn_egg",
            properties -> new SpawnEggItem(properties.spawnEgg(ModEntities.SPITTER.get())));

    public static final DeferredItem<SpawnEggItem> SPLIT_HEAD_ZOMBIE_SPAWN_EGG = ITEMS.registerItem("split_head_zombie_spawn_egg",
            properties -> new SpawnEggItem(properties.spawnEgg(ModEntities.SPLIT_HEAD_ZOMBIE.get())));

    public static final DeferredItem<SpawnEggItem> MUTANT_BRUTE_SPAWN_EGG = ITEMS.registerItem("mutant_brute_spawn_egg",
            properties -> new SpawnEggItem(properties.spawnEgg(ModEntities.MUTANT_BRUTE.get())));

    public static final DeferredItem<SpawnEggItem> ROTTEN_MUTANT_SPAWN_EGG = ITEMS.registerItem("rotten_mutant_spawn_egg",
            properties -> new SpawnEggItem(properties.spawnEgg(ModEntities.ROTTEN_MUTANT.get())));

    public static final DeferredItem<SpawnEggItem> MUTANT_ZOMBIE_SPAWN_EGG = ITEMS.registerItem("mutant_zombie_spawn_egg",
            properties -> new SpawnEggItem(properties.spawnEgg(ModEntities.MUTANT_ZOMBIE.get())));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
