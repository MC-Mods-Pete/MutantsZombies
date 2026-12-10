package net.petemc.mutantszombies.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.SpawnPlacements.Type;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;
import net.petemc.mutantszombies.config.Config;
import net.petemc.mutantszombies.sound.ModSounds;
import net.petemc.mutantszombies.util.TreeBreaker;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class SpitterEntity extends SlammingMonster implements RangedAttackMob {
    /** Target closer than this (blocks): switch from spitting to melee. */
    private static final double MELEE_START_DISTANCE = 3.0;
    /** Target farther than this (blocks): switch from melee back to spitting. */
    private static final double RANGED_START_DISTANCE = 5.0;
    /** The Spitter stops walking towards its target within this distance (blocks) and keeps spitting. */
    private static final float SPIT_RANGE = 10.0F;

    /**
     * Ticks the Spitter swells up before the slime leaves its mouth. The crouching pose during this time is the
     * signal for the animations (EMF: is_sneaking), the spit itself is the end of the pose.
     */
    public static final int SPIT_WINDUP_TICKS = 10;

    /**
     * Ticks before the spit at which the spit sound starts: the loud part of the sound (the actual spitting out) comes
     * 0.32 seconds (about 6 ticks) after its start, so it is heard when the projectile leaves the mouth; one tick more
     * so it is not late in game.
     */
    private static final int SPIT_SOUND_LEAD_TICKS = 7;

    /**
     * Ticks from the start of the melee attack until the damage: both arms go up over the heads (ticks 0-7), then
     * come down in front in one stroke (7-11) and pass the front at about tick 9.2; the animation on the client
     * starts up to a tick after the server.
     */
    private static final int SLAM_DELAY = 10;
    /** Length of the melee animation (up, down, recovery), also the shortest time between two attacks. */
    public static final int ATTACK_ANIMATION_TICKS = 20;

    private int treeBreakCooldown = 30;
    private int spitWindup;
    private LivingEntity spitTarget;
    /** Client only: tick counts of the last wind-up start and spit, for the code model. */
    private int windupStartTick = -100;
    private int spitTick = -100;
    private boolean wasWindingUp;

    public SpitterEntity(EntityType<SpitterEntity> type, Level world) {
        super(type, world, SLAM_DELAY, ATTACK_ANIMATION_TICKS);
        this.setMaxUpStep(1.0F);
        this.xpReward = 10;
    }

    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new SpitAtDistanceGoal(this));
        this.goalSelector.addGoal(3, new MeleeWhenCloseGoal(this));
        this.goalSelector.addGoal(4, new RandomStrollGoal(this, 1.0F));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[]{SpitterEntity.class}).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, true, true));
    }

    /**
     * At the eyes of the head that looks at the target, 2.295 blocks.
     * Fixed, so that it does not move with the hitbox height (default 0.85 * height).
     */
    @Override
    protected float getStandingEyeHeight(@NotNull Pose pose, @NotNull EntityDimensions dimensions) {
        return 2.295F;
    }

    public @NotNull MobType getMobType() {
        return MobType.UNDEAD;
    }

    public SoundEvent getAmbientSound() {
        return ModSounds.SPITTER_BURP_SOUND.get();
    }

    public void playStepSound(@NotNull BlockPos blockPos, @NotNull BlockState blockState) {
        this.playSound(SoundEvents.BASALT_STEP, 0.15F, 1.0F);
    }

    public @NotNull SoundEvent getHurtSound(@NotNull DamageSource damageSource) {
        return SoundEvents.ZOMBIE_HURT;
    }

    public @NotNull SoundEvent getDeathSound() {
        return SoundEvents.HUSK_DEATH;
    }

    /** Starts the wind-up, the projectile follows SPIT_WINDUP_TICKS later (see tickSpit). */
    public void performRangedAttack(@NotNull LivingEntity target, float flval) {
        if (this.spitWindup > 0 || this.isAttacking()) {
            return;
        }
        this.spitTarget = target;
        this.spitWindup = SPIT_WINDUP_TICKS;
        this.setPose(Pose.CROUCHING);
    }

    private void tickSpit() {
        if (this.spitWindup <= 0) {
            return;
        }
        LivingEntity target = this.spitTarget;
        if (target == null || !target.isAlive() || !this.isAlive()) {
            this.stopSpit();
            return;
        }
        this.getLookControl().setLookAt(target, 30.0F, 30.0F);
        if (--this.spitWindup == SPIT_SOUND_LEAD_TICKS) {
            this.playSound(ModSounds.SPITTER_SPIT_SOUND.get(), 1.0F, 0.95F + this.random.nextFloat() * 0.1F);
        } else if (this.spitWindup == 0) {
            this.spitAt(target);
            this.stopSpit();
        }
    }

    private void stopSpit() {
        this.spitWindup = 0;
        this.spitTarget = null;
        // not over the dying pose
        if (this.getPose() == Pose.CROUCHING) {
            this.setPose(Pose.STANDING);
        }
    }

    private void spitAt(LivingEntity target) {
        SpitterEntityProjectile projectile = new SpitterEntityProjectile(this, this.level());
        double d0 = target.getY() + (double)target.getEyeHeight() - 1.1;
        double d1 = target.getX() - this.getX();
        double d3 = target.getZ() - this.getZ();
        projectile.shoot(d1, d0 - projectile.getY() + Math.sqrt(d1 * d1 + d3 * d3) * (double)0.2F, d3, 1.6F, 12.0F);
        this.level().addFreshEntity(projectile);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            boolean windingUp = this.isCrouching();
            if (windingUp && !this.wasWindingUp) {
                this.windupStartTick = this.tickCount;
            } else if (!windingUp && this.wasWindingUp) {
                this.spitTick = this.tickCount;
            }
            this.wasWindingUp = windingUp;
        } else {
            this.tickSpit();
        }
        if (Config.getSpittersBreakLogsAndLeavesAroundThem() && !this.level().isClientSide() && --treeBreakCooldown <= 0) {
            treeBreakCooldown = 40;
            TreeBreaker.breakLogsAndLeavesAround(this, 2, 3);
        }
    }

    /** No golem slam sound: the Spitter slaps with its arms, the hit itself makes the sound. */
    @Override
    protected void onSlamLand(@Nullable LivingEntity hitTarget) {
    }

    /** Client: ticks since the last wind-up started (winding up = isCrouching()), for the code model. */
    public float getWindupAge(float ageInTicks) {
        return ageInTicks - this.windupStartTick;
    }

    /** Client: ticks since the last spit, for the code model. */
    public float getSpitAge(float ageInTicks) {
        return ageInTicks - this.spitTick;
    }

    public static void init() {
        SpawnPlacements.register(ModEntities.SPITTER.get(), Type.ON_GROUND, Types.MOTION_BLOCKING_NO_LEAVES,
                (entityType, serverLevel, reason, pos, random) ->
                        Config.getSpittersSpawnNaturally()
                                && !(serverLevel.getBiome(pos).is(Biomes.MUSHROOM_FIELDS))
                                && !(serverLevel.getBiome(pos).is(Biomes.DEEP_DARK))
                                && serverLevel.getDifficulty() != Difficulty.PEACEFUL
                                && Monster.isDarkEnoughToSpawn(serverLevel, pos, random)
                                && Mob.checkMobSpawnRules(entityType, serverLevel, reason, pos, random));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 75.0)
            .add(Attributes.FOLLOW_RANGE, 25.0)
            .add(Attributes.MOVEMENT_SPEED, 0.2)
            .add(Attributes.ATTACK_DAMAGE, 4.0)
            .add(Attributes.ARMOR, 5.0)
            .add(Attributes.ATTACK_KNOCKBACK, 0.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    private double distanceToTargetSqr() {
        LivingEntity target = this.getTarget();
        return target == null ? Double.MAX_VALUE : this.distanceToSqr(target);
    }

    /**
     * Spits while the target is far away. Starts beyond {@link #RANGED_START_DISTANCE},
     * keeps going until the target comes closer than {@link #MELEE_START_DISTANCE}.
     * <p>
     * Works like the vanilla RangedAttackGoal, but looks for a new path to the target only every few ticks, like
     * MeleeAttackGoal does. RangedAttackGoal searches a new path in every tick while the target is out of range or
     * not in sight, which costs a lot of server time when the target keeps moving or cannot be reached (for example
     * a player on a moving ship).
     */
    private static class SpitAtDistanceGoal extends Goal {
        private static final double SPEED = 1.25;
        /** Ticks between two spits. */
        private static final int SPIT_INTERVAL = 50;
        private final SpitterEntity spitter;
        @Nullable
        private LivingEntity target;
        private int attackTime = -1;
        private int seeTime;
        private int ticksUntilNextPathRecalculation;
        /** Where the target was at the last path search, null: search at once. */
        @Nullable
        private Vec3 pathedTarget;

        SpitAtDistanceGoal(SpitterEntity spitter) {
            this.spitter = spitter;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = spitter.getTarget();
            if (target == null || !target.isAlive()) {
                return false;
            }
            this.target = target;
            return spitter.distanceToTargetSqr() > RANGED_START_DISTANCE * RANGED_START_DISTANCE;
        }

        @Override
        public boolean canContinueToUse() {
            return (this.canUse() || this.target != null && this.target.isAlive() && !spitter.getNavigation().isDone())
                    && spitter.distanceToTargetSqr() > MELEE_START_DISTANCE * MELEE_START_DISTANCE;
        }

        @Override
        public void start() {
            this.ticksUntilNextPathRecalculation = 0;
            this.pathedTarget = null;
        }

        @Override
        public void stop() {
            this.target = null;
            this.seeTime = 0;
            this.attackTime = -1;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity target = this.target;
            if (target == null) {
                return;
            }
            double distanceSqr = spitter.distanceToSqr(target.getX(), target.getY(), target.getZ());
            boolean canSee = spitter.getSensing().hasLineOfSight(target);
            this.seeTime = canSee ? this.seeTime + 1 : 0;
            this.ticksUntilNextPathRecalculation = Math.max(this.ticksUntilNextPathRecalculation - 1, 0);
            if (distanceSqr <= SPIT_RANGE * SPIT_RANGE && this.seeTime >= 5) {
                spitter.getNavigation().stop();
                // walk again at once when the target leaves the range
                this.pathedTarget = null;
                this.ticksUntilNextPathRecalculation = 0;
            } else if (this.ticksUntilNextPathRecalculation <= 0
                    && (this.pathedTarget == null || target.distanceToSqr(this.pathedTarget) >= 1.0
                        || spitter.getRandom().nextFloat() < 0.05F)) {
                this.pathedTarget = target.position();
                int delay = 4 + spitter.getRandom().nextInt(7);
                if (distanceSqr > 1024.0) {
                    delay += 10;
                } else if (distanceSqr > 256.0) {
                    delay += 5;
                }
                if (!spitter.getNavigation().moveTo(target, SPEED)) {
                    delay += 15;
                }
                this.ticksUntilNextPathRecalculation = delay;
            }
            spitter.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (--this.attackTime == 0) {
                if (!canSee) {
                    return;
                }
                float distanceFactor = (float)Math.sqrt(distanceSqr) / SPIT_RANGE;
                spitter.performRangedAttack(target, Mth.clamp(distanceFactor, 0.1F, 1.0F));
                this.attackTime = SPIT_INTERVAL;
            } else if (this.attackTime < 0) {
                this.attackTime = SPIT_INTERVAL;
            }
        }
    }

    /**
     * Melee attack while the target is close. Takes over from {@link SpitAtDistanceGoal}
     * and hands back once the target is farther away than {@link #RANGED_START_DISTANCE}.
     */
    private static class MeleeWhenCloseGoal extends SlamAttackGoal {
        private final SpitterEntity spitter;

        MeleeWhenCloseGoal(SpitterEntity spitter) {
            super(spitter);
            this.spitter = spitter;
        }

        @Override
        public boolean canUse() {
            return spitter.distanceToTargetSqr() <= RANGED_START_DISTANCE * RANGED_START_DISTANCE && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return spitter.distanceToTargetSqr() <= RANGED_START_DISTANCE * RANGED_START_DISTANCE && super.canContinueToUse();
        }
    }
}
