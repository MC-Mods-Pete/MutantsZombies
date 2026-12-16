package net.petemc.mutantszombies.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;

/**
 * Villagers and wandering traders flee from our mobs like from vanilla zombies. Vanilla keeps both lists closed:
 * villagers only fear the entity types in VillagerHostilesSensor (see VillagerHostilesSensorMixin), wandering traders
 * only avoid the classes their own goals name (see WanderingTraderMixin).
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
        if (type == ModEntities.ZOMBIE_BRUTE || type == ModEntities.MUTANT_BRUTE
                || type == ModEntities.ROTTEN_MUTANT || type == ModEntities.SPITTER) {
            return FAR;
        }
        if (type == ModEntities.BLISTER_ZOMBIE || type == ModEntities.CRAWLER
                || type == ModEntities.SPLIT_HEAD_ZOMBIE || type == ModEntities.MUTANT_ZOMBIE) {
            return NEAR;
        }
        return 0.0F;
    }

    /** Wandering traders: the same avoid goals as for vanilla zombies (priority 1, speed 0.5), one per distance. */
    public static void addTraderGoals(WanderingTrader trader, GoalSelector goals) {
        for (float distance : new float[]{NEAR, FAR}) {
            goals.addGoal(1, new AvoidEntityGoal<>(trader, SlammingMonster.class, distance, 0.5, 0.5,
                    entity -> fleeDistance(entity) == distance));
        }
    }
}
