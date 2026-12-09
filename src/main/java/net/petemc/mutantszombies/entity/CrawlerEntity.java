package net.petemc.mutantszombies.entity;

import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;
import net.petemc.mutantszombies.config.Config;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class CrawlerEntity extends SlammingMonster {
    /**
     * Ticks from the start of the attack until the damage: the claw strikes and the jaws snap shut about 2.9 ticks
     * after the start of the animation. The EMF animation on the client starts about 1.5 ticks after the server
     * (measured on the Spitter).
     */
    private static final int SLAM_DELAY = 4;
    /** Length of the attack animation (0.6 s, as in CrawlerModel and the EMF animation). */
    public static final int ATTACK_ANIMATION_TICKS = 12;

    /** Bit 1: climbing (like the vanilla spider), set on the server from horizontalCollision. */
    private static final EntityDataAccessor<Byte> DATA_FLAGS_ID = SynchedEntityData.defineId(CrawlerEntity.class, EntityDataSerializers.BYTE);

    /** Ticks the Crawler crouches before it leaps (PounceGoal). */
    public static final int POUNCE_WINDUP_TICKS = 6;
    // client: start ticks of the animation phases (from the synced pose/sprint flags and the swing)
    private int crouchStartTick = -100;
    private int crouchEndTick = -100;
    private int leapStartTick = -100;
    private int landTick = -100;
    private int attackStartTick = -100;
    private int attackCount = 0;
    private boolean wasCrouching;
    private boolean wasLeaping;
    private boolean wasSwinging;

    public CrawlerEntity(EntityType<CrawlerEntity> type, Level world) {
        super(type, world, SLAM_DELAY, ATTACK_ANIMATION_TICKS);
        this.xpReward = 5;
    }

    // Climbing like the vanilla spider: up walls only, no ceilings, the body stays upright.

    @Override
    protected @NotNull PathNavigation createNavigation(@NotNull Level level) {
        return new WallClimberNavigation(this, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_FLAGS_ID, (byte) 0);
    }

    @Override
    public boolean onClimbable() {
        return this.isClimbing();
    }

    public boolean isClimbing() {
        return (this.entityData.get(DATA_FLAGS_ID) & 1) != 0;
    }

    public void setClimbing(boolean climbing) {
        byte flags = this.entityData.get(DATA_FLAGS_ID);
        this.entityData.set(DATA_FLAGS_ID, climbing ? (byte) (flags | 1) : (byte) (flags & ~1));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            this.setClimbing(this.horizontalCollision);
        } else {
            tickAnimationPhases();
        }
    }

    /** Client: remembers when the wind-up, the leap, the landing and each attack started (for CrawlerModel). */
    private void tickAnimationPhases() {
        boolean crouching = this.isCrouching();
        if (crouching != this.wasCrouching) {
            if (crouching) {
                this.crouchStartTick = this.tickCount;
            } else {
                this.crouchEndTick = this.tickCount;
            }
            this.wasCrouching = crouching;
        }
        boolean leaping = this.isSprinting();
        if (leaping != this.wasLeaping) {
            if (leaping) {
                this.leapStartTick = this.tickCount;
            } else {
                this.landTick = this.tickCount;
            }
            this.wasLeaping = leaping;
        }
        if (this.isSwinging() && !this.wasSwinging) {
            this.attackStartTick = this.tickCount;
            this.attackCount++;
        }
        this.wasSwinging = this.isSwinging();
    }

    public float getCrouchAge(float ageInTicks) { return ageInTicks - this.crouchStartTick; }

    public float getCrouchEndAge(float ageInTicks) { return ageInTicks - this.crouchEndTick; }

    public float getLeapAge(float ageInTicks) { return ageInTicks - this.leapStartTick; }

    public float getLandAge(float ageInTicks) { return ageInTicks - this.landTick; }

    public float getAttackAge(float ageInTicks) { return ageInTicks - this.attackStartTick; }

    /** 1 or -1: the arm that claws flips with every attack. */
    public int getClawSide() { return (this.attackCount & 1) == 1 ? 1 : -1; }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new PounceGoal(this));
        this.goalSelector.addGoal(3, new SlamAttackGoal(this, 1.2));
        this.goalSelector.addGoal(4, new RandomStrollGoal(this, 1.0F));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[]{CrawlerEntity.class}).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, true));
    }

    /** No slam sound: the bite itself (hurt sound of the target) is enough. */
    @Override
    protected void onSlamLand(@Nullable LivingEntity hitTarget) {
    }

    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.HORSE_BREATHE;
    }

    @Override
    public void playStepSound(@NotNull BlockPos blockPos, @NotNull BlockState blockState) {
        this.playSound(SoundEvents.CAVE_VINES.stepSound().orElseThrow().value(), 0.15F, 1.0F);
    }

    @Override
    public @NotNull SoundEvent getHurtSound(@NotNull DamageSource damageSource) {
        return SoundEvents.ZOMBIE_HURT;
    }

    @Override
    public @NotNull SoundEvent getDeathSound() {
        return SoundEvents.HUSK_DEATH;
    }

    @Override
    public boolean hurtServer(@NotNull ServerLevel level, @NotNull DamageSource damageSource, float amount) {
        if (damageSource.is(DamageTypes.FALL)) return false;
        return super.hurtServer(level, damageSource, amount);
    }

    /**
     * Like LeapAtTargetGoal (same range, chance and jump), but the Crawler first crouches for POUNCE_WINDUP_TICKS
     * (crouching pose = EMF is_sneaking) and is sprinting while in the air (EMF is_sprinting), both are the signals
     * for the animation. The leap aims at where the target is when the wind-up ends.
     */
    static class PounceGoal extends Goal {
        private final CrawlerEntity mob;
        private LivingEntity target;
        private int windup;
        private int airTicks;

        PounceGoal(CrawlerEntity mob) {
            this.mob = mob;
            this.setFlags(EnumSet.of(Goal.Flag.JUMP, Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.mob.isVehicle()) {
                return false;
            }
            this.target = this.mob.getTarget();
            if (this.target == null) {
                return false;
            }
            double distance = this.mob.distanceToSqr(this.target);
            if (distance < 4.0 || distance > 25.0 || !this.mob.onGround()) {
                return false;
            }
            return this.mob.getRandom().nextInt(reducedTickDelay(5)) == 0;
        }

        @Override
        public boolean canContinueToUse() {
            if (this.windup > 0) {
                return this.target.isAlive() && this.mob.isAlive();
            }
            return this.airTicks < 40 && (this.airTicks < 3 || !this.mob.onGround());
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            this.windup = POUNCE_WINDUP_TICKS;
            this.airTicks = 0;
            this.mob.getNavigation().stop();
            this.mob.setPose(Pose.CROUCHING);
        }

        @Override
        public void tick() {
            if (this.windup > 0) {
                this.mob.getLookControl().setLookAt(this.target, 30.0F, 30.0F);
                if (--this.windup == 0) {
                    leap();
                }
            } else {
                this.airTicks++;
            }
        }

        private void leap() {
            if (this.mob.getPose() == Pose.CROUCHING) {
                this.mob.setPose(Pose.STANDING);
            }
            // flat and far: the horizontal speed grows with the distance so it comes down at the target (about 2.4
            // blocks from 2 blocks away, 5 blocks from 5 away; 10 ticks in the air)
            Vec3 motion = this.mob.getDeltaMovement();
            Vec3 jump = new Vec3(this.target.getX() - this.mob.getX(), 0.0, this.target.getZ() - this.mob.getZ());
            double distance = jump.length();
            if (distance > 1.0E-4) {
                double speed = Math.clamp(0.2 * distance + 0.15, 0.55, 1.15);
                jump = jump.scale(speed / distance).add(motion.scale(0.2));
            }
            this.mob.setDeltaMovement(jump.x, 0.35F, jump.z);
            this.mob.setSprinting(true);
        }

        @Override
        public void stop() {
            if (this.mob.getPose() == Pose.CROUCHING) {
                this.mob.setPose(Pose.STANDING);
            }
            this.mob.setSprinting(false);
            this.windup = 0;
            this.target = null;
        }
    }

    public static void init(RegisterSpawnPlacementsEvent event) {
        event.register(ModEntities.CRAWLER.get(), SpawnPlacementTypes.ON_GROUND, Types.MOTION_BLOCKING_NO_LEAVES,
                (entityType, serverLevel, reason, pos, random) ->
                        Config.getCrawlersSpawnNaturally()
                                && !(serverLevel.getBiome(pos).is(Biomes.MUSHROOM_FIELDS))
                                && !(serverLevel.getBiome(pos).is(Biomes.DEEP_DARK))
                                && serverLevel.getDifficulty() != Difficulty.PEACEFUL
                                && Monster.isDarkEnoughToSpawn(serverLevel, pos, random)
                                && Mob.checkMobSpawnRules(entityType, serverLevel, reason, pos, random),
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 6.0)
            .add(Attributes.FOLLOW_RANGE, 35.0)
            .add(Attributes.MOVEMENT_SPEED, 0.3)
            .add(Attributes.ATTACK_DAMAGE, 3.0)
            .add(Attributes.ARMOR, 0.0)
            .add(Attributes.ATTACK_KNOCKBACK, 0.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.0);
    }
}
