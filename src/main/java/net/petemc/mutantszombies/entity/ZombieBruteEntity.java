package net.petemc.mutantszombies.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.SpawnPlacements.Type;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.petemc.mutantszombies.config.Config;
import net.petemc.mutantszombies.util.TreeBreaker;
import net.petemc.mutantszombies.sound.ModSounds;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ZombieBruteEntity extends Monster {
    /** Ticks from the start of the attack (arms go up) until the slam comes down and deals the damage. */
    private static final int SLAM_DELAY = 9;
    /** Length of the attack animation of the code model (up, slam, back). */
    public static final int ATTACK_ANIMATION_TICKS = 16;

    private int attackTicksLeft;
    private int slamTicksLeft;
    @Nullable
    private LivingEntity slamTarget;
    private int treeBreakCooldown = 30;

    public ZombieBruteEntity(EntityType<ZombieBruteEntity> type, Level world) {
        super(type, world);
        this.setMaxUpStep(1.0F);
        this.xpReward = 15;
    }

    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new SlamAttackGoal(this));
        this.goalSelector.addGoal(4, new RandomStrollGoal(this, 1.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[]{ZombieBruteEntity.class}).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true,true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, true, true));
    }

    public @NotNull MobType getMobType() {
        return MobType.UNDEAD;
    }

    public SoundEvent getAmbientSound() {
        return ModSounds.ROAR_SOUND.get();
    }

    public void playStepSound(@NotNull BlockPos pos, @NotNull BlockState blockIn) {
        this.playSound(SoundEvents.ROOTED_DIRT_STEP, 0.15F, 1.0F);
    }

    public @NotNull SoundEvent getHurtSound(@NotNull DamageSource ds) {
        return SoundEvents.ZOMBIE_HURT;
    }

    public @NotNull SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_DEATH;
    }

    public void lavaHurt() {
        if (this.hurt(this.damageSources().lava(), 4.0F)) {
            this.playSound(SoundEvents.GENERIC_BURN, 0.4F, 2.0F + this.random.nextFloat() * 0.4F);
        }
    }

    public int getAttackAnimationTick() {
        return this.attackTicksLeft;
    }

    /** Melee reach, the same as {@link MeleeAttackGoal} uses. */
    double getSlamReachSqr(LivingEntity target) {
        return this.getBbWidth() * 2.0F * this.getBbWidth() * 2.0F + target.getBbWidth();
    }

    boolean isSlamming() {
        return this.slamTicksLeft > 0;
    }

    /** Starts the overhead slam: the arms go up now, the damage follows when they come down. */
    void startSlam(LivingEntity target) {
        this.slamTarget = target;
        this.slamTicksLeft = SLAM_DELAY;
        this.attackTicksLeft = ATTACK_ANIMATION_TICKS;
        this.swing(InteractionHand.MAIN_HAND);
        this.level().broadcastEntityEvent(this, (byte)4);
    }

    /** The slam lands: hits the target if it is still in reach and in sight. */
    private void landSlam() {
        LivingEntity target = this.slamTarget;
        this.slamTarget = null;
        this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.0F, 1.0F);
        if (target != null && target.isAlive() && target.level() == this.level()
                && this.distanceToSqr(target) <= this.getSlamReachSqr(target) && this.hasLineOfSight(target)) {
            this.doHurtTarget(target);
        }
    }

    @Override
    public void aiStep() {
        // before super.aiStep(): a slam started by the goal in this tick lands SLAM_DELAY ticks later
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
            this.attackTicksLeft = ATTACK_ANIMATION_TICKS;
        } else {
            super.handleEntityEvent(status);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (Config.getZombieBrutesBreakLogsAndLeavesAroundThem() && !this.level().isClientSide() && --treeBreakCooldown <= 0) {
            treeBreakCooldown = 40;
            TreeBreaker.breakLogsAndLeavesAround(this, 2, 3);
        }
    }

    public static void init() {
        SpawnPlacements.register(ModEntities.ZOMBIE_BRUTE.get(), Type.ON_GROUND, Types.MOTION_BLOCKING_NO_LEAVES,
                (entityType, serverLevel, reason, pos, random) ->
                        Config.getZombieBrutesSpawnNaturally()
                                && !(serverLevel.getBiome(pos).is(Biomes.MUSHROOM_FIELDS))
                                && !(serverLevel.getBiome(pos).is(Biomes.DEEP_DARK))
                                && serverLevel.getDifficulty() != Difficulty.PEACEFUL
                                && Monster.isDarkEnoughToSpawn(serverLevel, pos, random)
                                && Mob.checkMobSpawnRules(entityType, serverLevel, reason, pos, random));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 100.0)
            .add(Attributes.FOLLOW_RANGE, 25.0)
            .add(Attributes.MOVEMENT_SPEED, 0.21)
            .add(Attributes.ATTACK_DAMAGE, 16.0)
            .add(Attributes.ARMOR, 16.0)
            .add(Attributes.ATTACK_KNOCKBACK, 1.5)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    /**
     * Melee attack with a wind-up: starts the overhead slam when the target is in reach,
     * the damage is dealt by the entity when the arms come down ({@link #SLAM_DELAY}).
     */
    private static class SlamAttackGoal extends MeleeAttackGoal {
        private final ZombieBruteEntity brute;

        SlamAttackGoal(ZombieBruteEntity brute) {
            super(brute, 1.1, false);
            this.brute = brute;
        }

        @Override
        protected double getAttackReachSqr(@NotNull LivingEntity target) {
            return brute.getSlamReachSqr(target);
        }

        @Override
        protected void checkAndPerformAttack(@NotNull LivingEntity target, double distSqr) {
            if (distSqr <= this.getAttackReachSqr(target) && this.isTimeToAttack() && !brute.isSlamming()) {
                this.resetAttackCooldown();
                brute.startSlam(target);
            }
        }
    }
}
