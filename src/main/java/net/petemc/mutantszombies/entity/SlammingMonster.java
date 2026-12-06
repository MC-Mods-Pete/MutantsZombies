package net.petemc.mutantszombies.entity;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Monster with a heavy melee attack that winds up first: the attack starts with the arms going up
 * ({@link #startSlam}), the damage follows when the slam comes down, {@code slamDelay} ticks later ({@link #landSlam}),
 * and only if the target is still in reach and in sight. A new attack starts only after the attack animation of the
 * last one is over. Used by the Zombie Brute and the Mutant Brute.
 */
public abstract class SlammingMonster extends Monster {
    private final int slamDelay;
    private final int attackAnimationTicks;

    private int attackTicksLeft;
    private int slamTicksLeft;
    @Nullable
    private LivingEntity slamTarget;

    /**
     * @param slamDelay            ticks from the start of the attack until the damage
     * @param attackAnimationTicks length of the attack animation of the code model
     */
    protected SlammingMonster(EntityType<? extends Monster> type, Level level, int slamDelay, int attackAnimationTicks) {
        super(type, level);
        this.slamDelay = slamDelay;
        this.attackAnimationTicks = attackAnimationTicks;
    }

    /** Ticks left of the attack animation of the code model, counts down from {@code attackAnimationTicks}. */
    public int getAttackAnimationTick() {
        return this.attackTicksLeft;
    }

    /** Melee reach, the same as {@link MeleeAttackGoal} used up to Minecraft 1.20. */
    double getSlamReachSqr(LivingEntity target) {
        return this.getBbWidth() * 2.0F * this.getBbWidth() * 2.0F + target.getBbWidth();
    }

    /** True from the start of an attack until its animation is over. */
    boolean isAttacking() {
        return this.slamTicksLeft > 0 || this.attackTicksLeft > 0;
    }

    /** Starts the slam: the arms go up now, the damage follows when they come down. */
    void startSlam(LivingEntity target) {
        this.slamTarget = target;
        this.slamTicksLeft = this.slamDelay;
        this.attackTicksLeft = this.attackAnimationTicks;
        this.swing(InteractionHand.MAIN_HAND);
        this.level().broadcastEntityEvent(this, (byte)4);
        this.onSlamStart();
    }

    /** Server side, when the attack starts (wind-up). */
    protected void onSlamStart() {
    }

    /**
     * Server side, when the slam lands, after the main target was hit or missed.
     * Default: the attack sound. {@code hitTarget} is the main target if it was hit, otherwise null.
     */
    protected void onSlamLand(@Nullable LivingEntity hitTarget) {
        this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.0F, 1.0F);
    }

    /** The slam lands: hits the target if it is still in reach and in sight. */
    private void landSlam() {
        LivingEntity target = this.slamTarget;
        this.slamTarget = null;
        LivingEntity hit = null;
        if (target != null && target.isAlive() && target.level() == this.level()
                && this.distanceToSqr(target) <= this.getSlamReachSqr(target) && this.hasLineOfSight(target)
                && this.doHurtTarget(target)) {
            hit = target;
        }
        this.onSlamLand(hit);
    }

    @Override
    public void aiStep() {
        // before super.aiStep(): a slam started by the goal in this tick lands slamDelay ticks later
        if (!this.level().isClientSide() && this.slamTicksLeft > 0 && --this.slamTicksLeft == 0 && this.isAlive()) {
            this.landSlam();
        }
        super.aiStep();
        if (this.attackTicksLeft > 0) {
            this.attackTicksLeft--;
        }
    }

    @Override
    public void handleEntityEvent(byte status) {
        if (status == 4) {
            this.attackTicksLeft = this.attackAnimationTicks;
        } else {
            super.handleEntityEvent(status);
        }
    }

    /**
     * Melee attack with a wind-up: starts the slam when the target is in reach,
     * the damage is dealt by the entity when the arms come down.
     */
    protected static class SlamAttackGoal extends MeleeAttackGoal {
        private final SlammingMonster monster;

        public SlamAttackGoal(SlammingMonster monster) {
            super(monster, 1.1, false);
            this.monster = monster;
        }

        @Override
        protected void checkAndPerformAttack(@NotNull LivingEntity target) {
            // own reach (as in 1.20: from the centre, scaled with the body width) instead of the 1.21 attack box,
            // which is far too short for these wide mobs
            if (this.mob.distanceToSqr(target) <= monster.getSlamReachSqr(target) && this.isTimeToAttack()
                    && this.mob.getSensing().hasLineOfSight(target) && !monster.isAttacking()) {
                this.resetAttackCooldown();
                monster.startSlam(target);
            }
        }
    }
}
