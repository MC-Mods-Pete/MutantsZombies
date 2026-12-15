package net.petemc.mutantszombies.entity;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import net.neoforged.bus.api.IEventBus;
import net.petemc.mutantszombies.MutantsZombies;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, MutantsZombies.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<BlisterZombieEntity>> BLISTER_ZOMBIE =
            ENTITY_TYPES.register("blister_zombie", () -> EntityType.Builder.of(BlisterZombieEntity::new, MobCategory.MONSTER)
                    // like vanilla monsters since 1.21.5: despawn in Peaceful, spawn eggs do not work there
                    .notInPeaceful()
                    .setShouldReceiveVelocityUpdates(true)
                    .setTrackingRange(8)
                    .setUpdateInterval(3)
                    .sized(0.9F, 2.4F)
                    // in the middle of the head (it has no eyes); fixed, not 0.85 * height
                    .eyeHeight(1.955F)
                    .build(key("blister_zombie")));
    public static final DeferredHolder<EntityType<?>, EntityType<CrawlerEntity>> CRAWLER =
            ENTITY_TYPES.register("crawler", () -> EntityType.Builder.of(CrawlerEntity::new, MobCategory.MONSTER)
                    // like vanilla monsters since 1.21.5: despawn in Peaceful, spawn eggs do not work there
                    .notInPeaceful()
                    .setShouldReceiveVelocityUpdates(true)
                    .setTrackingRange(8)
                    .setUpdateInterval(3)
                    .sized(0.95F, 0.75F)
                    .build(key("crawler")));
    public static final DeferredHolder<EntityType<?>, EntityType<SpitterEntity>> SPITTER =
            ENTITY_TYPES.register("spitter", () -> EntityType.Builder.of(SpitterEntity::new, MobCategory.MONSTER)
                    // like vanilla monsters since 1.21.5: despawn in Peaceful, spawn eggs do not work there
                    .notInPeaceful()
                    .setShouldReceiveVelocityUpdates(true)
                    .setTrackingRange(10)
                    .setUpdateInterval(3)
                    .sized(1.8F, 2.5F)
                    // at the eyes of the head that looks at the target; fixed, not 0.85 * height
                    .eyeHeight(2.295F)
                    .build(key("spitter")));
    public static final DeferredHolder<EntityType<?>, EntityType<SpitterEntityProjectile>> SPITTER_PROJECTILE =
            ENTITY_TYPES.register("spitter_projectile", () ->
                    EntityType.Builder.<SpitterEntityProjectile>of(SpitterEntityProjectile::new, MobCategory.MISC)
                    .setShouldReceiveVelocityUpdates(true)
                    .setTrackingRange(4)
                    .setUpdateInterval(20)
                    .sized(0.5F, 0.5F)
                    .noSummon()
                    .build(key("spitter_projectile")));
    public static final DeferredHolder<EntityType<?>, EntityType<ZombieBruteEntity>> ZOMBIE_BRUTE =
            ENTITY_TYPES.register("zombie_brute", () -> EntityType.Builder.of(ZombieBruteEntity::new, MobCategory.MONSTER)
                    // like vanilla monsters since 1.21.5: despawn in Peaceful, spawn eggs do not work there
                    .notInPeaceful()
                    .setShouldReceiveVelocityUpdates(true)
                    .setTrackingRange(10)
                    .setUpdateInterval(3)
                    .sized(2.0F, 2.7F)
                    .build(key("zombie_brute")));
    public static final DeferredHolder<EntityType<?>, EntityType<SplitHeadZombieEntity>> SPLIT_HEAD_ZOMBIE =
            ENTITY_TYPES.register("split_head_zombie", () -> EntityType.Builder.of(SplitHeadZombieEntity::new, MobCategory.MONSTER)
                    // like vanilla monsters since 1.21.5: despawn in Peaceful, spawn eggs do not work there
                    .notInPeaceful()
                    .setShouldReceiveVelocityUpdates(true)
                    .setTrackingRange(8)
                    .setUpdateInterval(3)
                    .sized(0.9F, 2.35F)
                    // at the eyes of the model; fixed, not 0.85 * height
                    .eyeHeight(2.125F)
                    .build(key("split_head_zombie")));
    public static final DeferredHolder<EntityType<?>, EntityType<MutantBruteEntity>> MUTANT_BRUTE =
            ENTITY_TYPES.register("mutant_brute", () -> EntityType.Builder.of(MutantBruteEntity::new, MobCategory.MONSTER)
                    // like vanilla monsters since 1.21.5: despawn in Peaceful, spawn eggs do not work there
                    .notInPeaceful()
                    .setShouldReceiveVelocityUpdates(true)
                    .setTrackingRange(10)
                    .setUpdateInterval(3)
                    .sized(3.4F, 3.85F)
                    // between the eyes of its two heads; fixed, not 0.85 * height
                    .eyeHeight(2.975F)
                    .build(key("mutant_brute")));
    public static final DeferredHolder<EntityType<?>, EntityType<RottenMutantEntity>> ROTTEN_MUTANT =
            ENTITY_TYPES.register("rotten_mutant", () -> EntityType.Builder.of(RottenMutantEntity::new, MobCategory.MONSTER)
                    // like vanilla monsters since 1.21.5: despawn in Peaceful, spawn eggs do not work there
                    .notInPeaceful()
                    .setShouldReceiveVelocityUpdates(true)
                    .setTrackingRange(8)
                    .setUpdateInterval(3)
                    .sized(0.9F, 2.7F)
                    .build(key("rotten_mutant")));
    public static final DeferredHolder<EntityType<?>, EntityType<MutantZombieEntity>> MUTANT_ZOMBIE =
            ENTITY_TYPES.register("mutant_zombie", () -> EntityType.Builder.of(MutantZombieEntity::new, MobCategory.MONSTER)
                    // like vanilla monsters since 1.21.5: despawn in Peaceful, spawn eggs do not work there
                    .notInPeaceful()
                    .setShouldReceiveVelocityUpdates(true)
                    .setTrackingRange(8)
                    .setUpdateInterval(3)
                    .sized(0.6F, 1.95F)
                    // at the eyes of the model; the default (0.85 * height = 1.66) is at the lower jaw
                    .eyeHeight(1.89F)
                    .build(key("mutant_zombie")));

    private static ResourceKey<EntityType<?>> key(String name) {
        return ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MutantsZombies.MOD_ID, name));
    }

    public static void initModEntities(RegisterSpawnPlacementsEvent event) {
        BlisterZombieEntity.init(event);
        CrawlerEntity.init(event);
        ZombieBruteEntity.init(event);
        SpitterEntity.init(event);
        SplitHeadZombieEntity.init(event);
        MutantBruteEntity.init(event);
        RottenMutantEntity.init(event);
        MutantZombieEntity.init(event);
    }

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}

