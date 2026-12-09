package net.petemc.mutantszombies.item;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.petemc.mutantszombies.MutantsZombies;
import net.petemc.mutantszombies.entity.ModEntities;

/** Spawn eggs; their colors are tints in assets/mutantszombies/items/*.json. */
public class ModItems {
    public static final Item BLISTER_ZOMBIE_SPAWN_EGG = registerSpawnEgg("blister_zombie_spawn_egg", ModEntities.BLISTER_ZOMBIE);
    public static final Item CRAWLER_SPAWN_EGG = registerSpawnEgg("crawler_spawn_egg", ModEntities.CRAWLER);
    public static final Item ZOMBIE_BRUTE_SPAWN_EGG = registerSpawnEgg("zombie_brute_spawn_egg", ModEntities.ZOMBIE_BRUTE);
    public static final Item SPITTER_SPAWN_EGG = registerSpawnEgg("spitter_spawn_egg", ModEntities.SPITTER);
    public static final Item SPLIT_HEAD_ZOMBIE_SPAWN_EGG = registerSpawnEgg("split_head_zombie_spawn_egg", ModEntities.SPLIT_HEAD_ZOMBIE);
    public static final Item MUTANT_BRUTE_SPAWN_EGG = registerSpawnEgg("mutant_brute_spawn_egg", ModEntities.MUTANT_BRUTE);
    public static final Item ROTTEN_MUTANT_SPAWN_EGG = registerSpawnEgg("rotten_mutant_spawn_egg", ModEntities.ROTTEN_MUTANT);
    public static final Item MUTANT_ZOMBIE_SPAWN_EGG = registerSpawnEgg("mutant_zombie_spawn_egg", ModEntities.MUTANT_ZOMBIE);

    private static Item registerSpawnEgg(String name, EntityType<? extends Mob> type) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MutantsZombies.MOD_ID, name));
        return Registry.register(BuiltInRegistries.ITEM, key, new SpawnEggItem(new Item.Properties().spawnEgg(type).setId(key)));
    }

    /** Registers the items (class loading) and puts the spawn eggs into the Spawn Eggs creative tab. */
    public static void registerItems() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(output -> {
            output.accept(BLISTER_ZOMBIE_SPAWN_EGG);
            output.accept(CRAWLER_SPAWN_EGG);
            output.accept(ZOMBIE_BRUTE_SPAWN_EGG);
            output.accept(SPITTER_SPAWN_EGG);
            output.accept(SPLIT_HEAD_ZOMBIE_SPAWN_EGG);
            output.accept(MUTANT_BRUTE_SPAWN_EGG);
            output.accept(ROTTEN_MUTANT_SPAWN_EGG);
            output.accept(MUTANT_ZOMBIE_SPAWN_EGG);
        });
    }
}
