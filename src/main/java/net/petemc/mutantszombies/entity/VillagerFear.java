package net.petemc.mutantszombies.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/**
 * Villagers and wandering traders flee from our mobs like from vanilla zombies. Vanilla keeps both lists closed:
 * villagers only fear the entity types in VillagerHostilesSensor (see VillagerHostilesSensorMixin), wandering traders
 * only avoid the classes their own goals name.
 */
public final class VillagerFear {
    /** like a zombie */
    public static final float NEAR = 8.0F;
    /** the big ones and the Spitter (spits from up to 10 blocks), like a ravager or an evoker */
    public static final float FAR = 12.0F;

    private VillagerFear() {
    }

    /** Distance at which villagers and wandering traders flee from this entity, 0 if it is not one of our mobs. */
    public static float fleeDistance(Entity entity) {
        EntityType<?> type = entity.getType();
        if (type == ModEntities.ZOMBIE_BRUTE.get() || type == ModEntities.MUTANT_BRUTE.get()
                || type == ModEntities.ROTTEN_MUTANT.get() || type == ModEntities.SPITTER.get()) {
            return FAR;
        }
        if (type == ModEntities.BLISTER_ZOMBIE.get() || type == ModEntities.CRAWLER.get()
                || type == ModEntities.SPLIT_HEAD_ZOMBIE.get() || type == ModEntities.MUTANT_ZOMBIE.get()) {
            return NEAR;
        }
        return 0.0F;
    }

    /** Wandering traders: the same avoid goals as for vanilla zombies (priority 1, speed 0.5), one per distance. */
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof WanderingTrader trader)) {
            return;
        }
        for (float distance : new float[]{NEAR, FAR}) {
            trader.goalSelector.addGoal(1, new AvoidEntityGoal<>(trader, SlammingMonster.class, distance, 0.5, 0.5,
                    entity -> fleeDistance(entity) == distance));
        }
    }
}
