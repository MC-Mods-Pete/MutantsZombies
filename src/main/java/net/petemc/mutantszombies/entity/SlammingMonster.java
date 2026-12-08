package net.petemc.mutantszombies.entity;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Monster with a heavy melee attack that winds up first: the attack starts with the arms going up
 * ({@link #startSlam}), the damage follows when the slam comes down, {@code slamDelay} ticks later ({@link #landSlam}),
 * and only if the target is still in reach and in sight. A new attack starts only after the attack animation of the
 * last one is over. Used by all melee mobs: the heavy ones (Zombie Brute, Mutant Brute, Rotten Mutant, the Spitter's
 * melee) wind up for long; the quick ones (Mutant Zombie, Blister Zombie, Split Head Zombie, Crawler) hit 4-5 ticks
 * after the start, when the claws, hands or jaws of their attack animation reach the target. A normal
 * {@code MeleeAttackGoal} would deal the damage at the start of the swing, before the animation shows the hit.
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

    /** Vanilla melee reach beyond the hitbox, sideways (blocks): {@code Mob.DEFAULT_ATTACK_REACH}, private there. */
    static final double VANILLA_REACH = Math.sqrt(2.04F) - 0.6F;

    /**
     * Client: progress of the attack animation, 0 at its start .. 1 at its end, or -1 when not attacking. Runs over
     * {@code attackAnimationTicks}, like the EMF animations run over their attack time.
     */
    public float getAttackProgress(float partialTick) {
        if (this.attackTicksLeft <= 0) {
            return -1.0F;
        }
        return (this.attackAnimationTicks - (this.attackTicksLeft - partialTick)) / this.attackAnimationTicks;
    }

    /**
     * How far the slam reaches beyond the hitbox, sideways (blocks). Default: the vanilla melee reach.
     * Wide mobs override it to match the arms of their model.
     */
    protected double getSlamReach() {
        return VANILLA_REACH;
    }

    /** The vanilla attack box, widened to {@link #getSlamReach()}: used for the start of the slam and when it lands. */
    @Override
    protected @NotNull AABB getAttackBoundingBox() {
        double extra = this.getSlamReach() - VANILLA_REACH;
        return super.getAttackBoundingBox().inflate(extra, 0.0, extra);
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
                && this.isWithinMeleeAttackRange(target) && this.hasLineOfSight(target)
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
            this(monster, 1.1);
        }

        public SlamAttackGoal(SlammingMonster monster, double speedModifier) {
            super(monster, speedModifier, false);
            this.monster = monster;
        }

        @Override
        protected void checkAndPerformAttack(@NotNull LivingEntity target) {
            if (this.canPerformAttack(target) && !monster.isAttacking()) {
                this.resetAttackCooldown();
                monster.startSlam(target);
            }
        }
    }
}
