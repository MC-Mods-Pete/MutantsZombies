package net.petemc.mutantszombies.entity;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;

/**
 * {@link MeleeAttackGoal} with the melee reach of Minecraft 1.20.5 and newer: the attacker's hitbox, widened sideways
 * by {@link #VANILLA_REACH}, has to touch the target's hitbox. The 1.20.1 goal measures from the centre and scales the
 * reach with the attacker's width, so wide mobs hit from far beyond their arms.
 */
public class ReachMeleeAttackGoal extends MeleeAttackGoal {
    /** Reach beyond the hitbox, sideways (blocks), as {@code Mob.DEFAULT_ATTACK_REACH} in 1.20.5 and newer. */
    public static final double VANILLA_REACH = Math.sqrt(2.04F) - 0.6F;

    public ReachMeleeAttackGoal(PathfinderMob mob, double speedModifier, boolean followingTargetEvenIfNotSeen) {
        super(mob, speedModifier, followingTargetEvenIfNotSeen);
    }

    /**
     * Like {@code Mob.isWithinMeleeAttackRange} in 1.20.5 and newer: the attacker's hitbox (together with its vehicle),
     * widened sideways by {@code reach} blocks, touches the target's hitbox.
     */
    public static boolean isWithinReach(Mob mob, LivingEntity target, double reach) {
        AABB box = mob.getBoundingBox();
        Entity vehicle = mob.getVehicle();
        if (vehicle != null) {
            AABB v = vehicle.getBoundingBox();
            box = new AABB(Math.min(box.minX, v.minX), box.minY, Math.min(box.minZ, v.minZ),
                    Math.max(box.maxX, v.maxX), box.maxY, Math.max(box.maxZ, v.maxZ));
        }
        return box.inflate(reach, 0.0, reach).intersects(target.getBoundingBox());
    }

    protected boolean isInReach(LivingEntity target) {
        return isWithinReach(this.mob, target, VANILLA_REACH);
    }

    /** Only used by {@link #canUse()} when no path is found: start right away if the target is in reach. */
    @Override
    protected double getAttackReachSqr(@NotNull LivingEntity target) {
        return this.isInReach(target) ? Double.MAX_VALUE : -1.0;
    }

    @Override
    protected void checkAndPerformAttack(@NotNull LivingEntity target, double distSqr) {
        if (this.isTimeToAttack() && this.isInReach(target) && this.mob.getSensing().hasLineOfSight(target)) {
            this.resetAttackCooldown();
            this.mob.swing(InteractionHand.MAIN_HAND);
            this.mob.doHurtTarget(target);
        }
    }
}
