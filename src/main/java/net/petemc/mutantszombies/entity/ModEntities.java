package net.petemc.mutantszombies.entity;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.petemc.mutantszombies.MutantsZombies;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class ModEntities {
    public static final EntityType<BlisterZombieEntity> BLISTER_ZOMBIE = register("blister_zombie",
            EntityType.Builder.of(BlisterZombieEntity::new, MobCategory.MONSTER)
                    // like vanilla monsters since 1.21.5: despawn in Peaceful, spawn eggs do not work there
                    .notInPeaceful()
                    .clientTrackingRange(8)
                    .updateInterval(3)
                    .sized(0.9F, 2.4F)
                    // in the middle of the head (it has no eyes); fixed, not 0.85 * height
                    .eyeHeight(1.955F)
                    .build(key("blister_zombie")));
    public static final EntityType<CrawlerEntity> CRAWLER = register("crawler",
            EntityType.Builder.of(CrawlerEntity::new, MobCategory.MONSTER)
                    // like vanilla monsters since 1.21.5: despawn in Peaceful, spawn eggs do not work there
                    .notInPeaceful()
                    .clientTrackingRange(8)
                    .updateInterval(3)
                    .sized(0.95F, 0.75F)
                    .build(key("crawler")));
    public static final EntityType<SpitterEntity> SPITTER = register("spitter",
            EntityType.Builder.of(SpitterEntity::new, MobCategory.MONSTER)
                    // like vanilla monsters since 1.21.5: despawn in Peaceful, spawn eggs do not work there
                    .notInPeaceful()
                    .clientTrackingRange(10)
                    .updateInterval(3)
                    .sized(1.8F, 2.5F)
                    // at the eyes of the head that looks at the target; fixed, not 0.85 * height
                    .eyeHeight(2.295F)
                    .build(key("spitter")));
    public static final EntityType<SpitterEntityProjectile> SPITTER_PROJECTILE = register("spitter_projectile",
            EntityType.Builder.<SpitterEntityProjectile>of(SpitterEntityProjectile::new, MobCategory.MISC)
                    .clientTrackingRange(4)
                    .updateInterval(20)
                    .sized(0.5F, 0.5F)
                    .noSummon()
                    .build(key("spitter_projectile")));
    public static final EntityType<ZombieBruteEntity> ZOMBIE_BRUTE = register("zombie_brute",
            EntityType.Builder.of(ZombieBruteEntity::new, MobCategory.MONSTER)
                    // like vanilla monsters since 1.21.5: despawn in Peaceful, spawn eggs do not work there
                    .notInPeaceful()
                    .clientTrackingRange(10)
                    .updateInterval(3)
                    .sized(2.0F, 2.7F)
                    .build(key("zombie_brute")));
    public static final EntityType<SplitHeadZombieEntity> SPLIT_HEAD_ZOMBIE = register("split_head_zombie",
            EntityType.Builder.of(SplitHeadZombieEntity::new, MobCategory.MONSTER)
                    // like vanilla monsters since 1.21.5: despawn in Peaceful, spawn eggs do not work there
                    .notInPeaceful()
                    .clientTrackingRange(8)
                    .updateInterval(3)
                    .sized(0.9F, 2.35F)
                    // at the eyes of the model; fixed, not 0.85 * height
                    .eyeHeight(2.125F)
                    .build(key("split_head_zombie")));
    public static final EntityType<MutantBruteEntity> MUTANT_BRUTE = register("mutant_brute",
            EntityType.Builder.of(MutantBruteEntity::new, MobCategory.MONSTER)
                    // like vanilla monsters since 1.21.5: despawn in Peaceful, spawn eggs do not work there
                    .notInPeaceful()
                    .clientTrackingRange(10)
                    .updateInterval(3)
                    .sized(3.4F, 3.85F)
                    // between the eyes of its two heads; fixed, not 0.85 * height
                    .eyeHeight(2.975F)
                    .build(key("mutant_brute")));
    public static final EntityType<RottenMutantEntity> ROTTEN_MUTANT = register("rotten_mutant",
            EntityType.Builder.of(RottenMutantEntity::new, MobCategory.MONSTER)
                    // like vanilla monsters since 1.21.5: despawn in Peaceful, spawn eggs do not work there
                    .notInPeaceful()
                    .clientTrackingRange(8)
                    .updateInterval(3)
                    .sized(0.9F, 2.7F)
                    .build(key("rotten_mutant")));
    public static final EntityType<MutantZombieEntity> MUTANT_ZOMBIE = register("mutant_zombie",
            EntityType.Builder.of(MutantZombieEntity::new, MobCategory.MONSTER)
                    // like vanilla monsters since 1.21.5: despawn in Peaceful, spawn eggs do not work there
                    .notInPeaceful()
                    .clientTrackingRange(8)
                    .updateInterval(3)
                    .sized(0.6F, 1.95F)
                    // at the eyes of the model; the default (0.85 * height = 1.66) is at the lower jaw
                    .eyeHeight(1.89F)
                    .build(key("mutant_zombie")));

    private static ResourceKey<EntityType<?>> key(String name) {
        return ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MutantsZombies.MOD_ID, name));
    }

    private static <T extends net.minecraft.world.entity.Entity> EntityType<T> register(String name, EntityType<T> type) {
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MutantsZombies.MOD_ID, name), type);
    }

    /** Spawn placements (where and when the mobs may spawn naturally), called from onInitialize. */
    public static void initModEntities() {
        BlisterZombieEntity.init();
        CrawlerEntity.init();
        ZombieBruteEntity.init();
        SpitterEntity.init();
        SplitHeadZombieEntity.init();
        MutantBruteEntity.init();
        RottenMutantEntity.init();
        MutantZombieEntity.init();
    }
}
