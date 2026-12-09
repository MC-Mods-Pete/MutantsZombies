package net.petemc.mutantszombies.entity;

import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.petemc.mutantszombies.config.Config;
import net.petemc.mutantszombies.util.TreeBreaker;
import net.petemc.mutantszombies.sound.ModSounds;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

public class ZombieBruteEntity extends SlammingMonster {
    /** Ticks from the start of the attack (arms go up) until the slam comes down and deals the damage. */
    private static final int SLAM_DELAY = 9;
    /** Length of the attack animation of the code model (up, slam, back). */
    public static final int ATTACK_ANIMATION_TICKS = 16;

    private int treeBreakCooldown = 30;
    /** Ticks until the next charge is allowed (server only). */
    private int chargeCooldown = 60;

    public ZombieBruteEntity(EntityType<ZombieBruteEntity> type, Level world) {
        super(type, world, SLAM_DELAY, ATTACK_ANIMATION_TICKS);
        this.xpReward = 15;
    }

    /** Matches the model: the arm in front at the slam reaches about 1.8 blocks beyond the hitbox. */
    @Override
    protected double getSlamReach() {
        return 1.8;
    }

    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new FloatGoal(this));
        // lower number than the slam, so it can take over from it
        this.goalSelector.addGoal(1, new ChargeGoal(this));
        this.goalSelector.addGoal(2, new SlamAttackGoal(this));
        this.goalSelector.addGoal(4, new RandomStrollGoal(this, 1.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[]{ZombieBruteEntity.class}).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true,true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, true, true));
    }

    public SoundEvent getAmbientSound() {
        return ModSounds.ROAR_SOUND.get();
    }

    public void playStepSound(@NotNull BlockPos pos, @NotNull BlockState blockIn) {
        this.playSound(SoundEvents.ROOTED_DIRT.stepSound().orElseThrow().value(), 0.15F, 1.0F);
    }

    public @NotNull SoundEvent getHurtSound(@NotNull DamageSource ds) {
        return SoundEvents.ZOMBIE_HURT;
    }

    public @NotNull SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_DEATH;
    }

    public void lavaHurt() {
        if (this.level() instanceof ServerLevel serverLevel && this.hurtServer(serverLevel, this.damageSources().lava(), 4.0F)) {
            this.playSound(SoundEvents.GENERIC_BURN, 0.4F, 2.0F + this.random.nextFloat() * 0.4F);
        }
    }

    @Override
    public void aiStep() {
        if (this.chargeCooldown > 0) {
            this.chargeCooldown--;
        }
        super.aiStep();
    }

    @Override
    public void tick() {
        super.tick();
        if (Config.getZombieBrutesBreakLogsAndLeavesAroundThem() && !this.level().isClientSide() && --treeBreakCooldown <= 0) {
            treeBreakCooldown = 40;
            TreeBreaker.breakLogsAndLeavesAround(this, 2, 3);
        }
    }

    public static void init(RegisterSpawnPlacementsEvent event) {
        event.register(ModEntities.ZOMBIE_BRUTE.get(), SpawnPlacementTypes.ON_GROUND, Types.MOTION_BLOCKING_NO_LEAVES,
                (entityType, serverLevel, reason, pos, random) ->
                        Config.getZombieBrutesSpawnNaturally()
                                && !(serverLevel.getBiome(pos).is(Biomes.MUSHROOM_FIELDS))
                                && !(serverLevel.getBiome(pos).is(Biomes.DEEP_DARK))
                                && serverLevel.getDifficulty() != Difficulty.PEACEFUL
                                && Monster.isDarkEnoughToSpawn(serverLevel, pos, random)
                                && Mob.checkMobSpawnRules(entityType, serverLevel, reason, pos, random),
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
            .add(Attributes.STEP_HEIGHT, 1.0)
            .add(Attributes.MAX_HEALTH, 100.0)
            .add(Attributes.FOLLOW_RANGE, 25.0)
            .add(Attributes.MOVEMENT_SPEED, 0.21)
            .add(Attributes.ATTACK_DAMAGE, 16.0)
            .add(Attributes.ARMOR, 16.0)
            .add(Attributes.ATTACK_KNOCKBACK, 1.5)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    /**
     * Charge: when the target is 6-14 blocks away and in sight, the brute stops, crouches and roars (wind-up, 0.75 s),
     * then rushes straight ahead to where the target stood (at most 1.5 s, it does not steer, so the target can dodge).
     * The first player, villager or iron golem (or the target) it runs into takes the normal attack damage and is
     * thrown far back (a raised shield is disabled like by an axe), then the charge ends. Logs and leaves in the way
     * are smashed (if it may break them), anything
     * else stops it: it is stunned for 3 s. 8-12 s cooldown.
     * The animation (EMF pack and code model) reads the vanilla flags set here: crouching pose = wind-up,
     * sprinting = rush, both = stunned (crouching also stops the sprint particles while it stands still).
     */
    static class ChargeGoal extends Goal {
        private static final double MIN_DISTANCE = 6.0;
        private static final double MAX_DISTANCE = 14.0;
        private static final int WINDUP_TICKS = 15;
        private static final int RUSH_TICKS = 30;
        private static final int STUN_TICKS = 60;
        /** Blocks per tick, about 2.5 times its sprint speed when chasing */
        private static final double RUSH_SPEED = 0.55;
        private static final double EXTRA_KNOCKBACK = 1.5;

        private enum Phase { WINDUP, RUSH, STUN, DONE }

        private final ZombieBruteEntity brute;
        private Phase phase = Phase.DONE;
        private int ticks;
        private Vec3 direction = Vec3.ZERO;
        private int airTicks;

        ChargeGoal(ZombieBruteEntity brute) {
            this.brute = brute;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.brute.getTarget();
            if (!Config.getZombieBrutesCharge() || this.brute.chargeCooldown > 0 || target == null || !target.isAlive() || !this.brute.onGround()
                    || this.brute.isInWater() || this.brute.isPassenger() || this.brute.isAttacking()) {
                return false;
            }
            double distance = this.brute.distanceTo(target);
            return distance >= MIN_DISTANCE && distance <= MAX_DISTANCE
                    && Math.abs(target.getY() - this.brute.getY()) <= 2.0
                    && this.brute.getSensing().hasLineOfSight(target)
                    // not always at once: on average after half a second in range
                    && this.brute.getRandom().nextInt(10) == 0;
        }

        @Override
        public boolean canContinueToUse() {
            return this.phase != Phase.DONE && this.brute.isAlive();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            this.phase = Phase.WINDUP;
            this.ticks = 0;
            this.brute.getNavigation().stop();
            this.brute.setPose(Pose.CROUCHING);
            this.brute.playSound(ModSounds.ROAR_SOUND.get(), 2.0F, 0.8F);
        }

        @Override
        public void stop() {
            this.phase = Phase.DONE;
            this.brute.setPose(Pose.STANDING);
            this.brute.setSprinting(false);
            this.brute.chargeCooldown = 160 + this.brute.getRandom().nextInt(81);
        }

        @Override
        public void tick() {
            this.ticks++;
            switch (this.phase) {
                case WINDUP -> this.tickWindup();
                case RUSH -> this.tickRush();
                case STUN -> this.tickStun();
                default -> { }
            }
        }

        private void tickWindup() {
            LivingEntity target = this.brute.getTarget();
            if (target == null || !target.isAlive()) {
                this.phase = Phase.DONE;
                return;
            }
            this.brute.getLookControl().setLookAt(target, 30.0F, 30.0F);
            this.faceTowards(target.position().subtract(this.brute.position()));
            this.stand();
            // scrapes the ground with the foot
            if (this.ticks % 5 == 0) {
                this.brute.playSound(SoundEvents.ROOTED_DIRT.breakSound().orElseThrow().value(), 1.0F, 0.6F);
                this.groundDust(6, 0.3);
            }
            if (this.ticks >= WINDUP_TICKS) {
                Vec3 toTarget = target.position().subtract(this.brute.position());
                this.direction = new Vec3(toTarget.x, 0.0, toTarget.z).normalize();
                this.phase = Phase.RUSH;
                this.ticks = 0;
                this.airTicks = 0;
                this.brute.setPose(Pose.STANDING);
                this.brute.setSprinting(true);
                this.brute.playSound(SoundEvents.RAVAGER_ROAR, 1.2F, 0.7F);
            }
        }

        private void tickRush() {
            this.faceTowards(this.direction);
            Vec3 motion = this.brute.getDeltaMovement();
            this.brute.setDeltaMovement(this.direction.x * RUSH_SPEED, motion.y, this.direction.z * RUSH_SPEED);
            if (this.ticks % 4 == 0) {
                this.brute.playSound(SoundEvents.RAVAGER_STEP, 0.8F, 0.7F);
            }

            LivingEntity victim = this.findVictim();
            if (victim != null) {
                this.ram(victim);
                this.phase = Phase.DONE;
                return;
            }
            // something in the way (collision of the last move): smash logs and leaves, stop at anything else
            if (this.ticks > 2 && this.brute.horizontalCollision) {
                AABB ahead = this.brute.getBoundingBox().move(this.direction.scale(0.6)).deflate(0.05);
                boolean mayBreak = Config.getZombieBrutesBreakLogsAndLeavesAroundThem();
                if (!(mayBreak && TreeBreaker.breakThrough(this.brute, ahead))) {
                    this.hitWall();
                    return;
                }
            }
            this.airTicks = this.brute.onGround() ? 0 : this.airTicks + 1;
            if (this.ticks >= RUSH_TICKS || this.airTicks > 6 || this.brute.isInWater()) {
                this.phase = Phase.DONE;
            }
        }

        private void tickStun() {
            this.stand();
            if (this.ticks >= STUN_TICKS) {
                this.phase = Phase.DONE;
            }
        }

        /** keeps it in place (only falling) */
        private void stand() {
            this.brute.getNavigation().stop();
            Vec3 motion = this.brute.getDeltaMovement();
            this.brute.setDeltaMovement(0.0, motion.y, 0.0);
        }

        private void faceTowards(Vec3 direction) {
            if (direction.horizontalDistanceSqr() < 1.0E-6) {
                return;
            }
            float yaw = (float)(Math.atan2(direction.z, direction.x) * (180.0 / Math.PI)) - 90.0F;
            this.brute.setYRot(yaw);
            this.brute.yBodyRot = yaw;
            this.brute.yHeadRot = yaw;
        }

        @Nullable
        private LivingEntity findVictim() {
            LivingEntity target = this.brute.getTarget();
            List<LivingEntity> hit = this.brute.level().getEntitiesOfClass(LivingEntity.class,
                    this.brute.getBoundingBox().inflate(0.4),
                    e -> e != this.brute && e.isAlive() && (e == target || isRamTarget(e)));
            return hit.isEmpty() ? null : hit.get(0);
        }

        private static boolean isRamTarget(LivingEntity e) {
            if (e instanceof Player player) {
                return !player.isCreative() && !player.isSpectator();
            }
            return e instanceof IronGolem || e instanceof AbstractVillager;
        }

        private void ram(LivingEntity victim) {
            if (!(this.brute.level() instanceof ServerLevel level)) {
                return;
            }
            // a raised shield is knocked aside like by an axe (5 s cooldown), so the ram goes through
            if (victim instanceof Player player && player.isBlocking()) {
                ItemStack shield = player.getItemBlockingWith();
                BlocksAttacks blocksAttacks = shield != null ? shield.get(DataComponents.BLOCKS_ATTACKS) : null;
                if (blocksAttacks != null) {
                    blocksAttacks.disable(level, player, 5.0F, shield);
                }
            }
            // the normal attack: attack damage and knockback attribute, in the rush direction (the brute faces it)
            this.brute.doHurtTarget(level, victim);
            SlammingMonster.pushBack(victim, EXTRA_KNOCKBACK, -this.direction.x, -this.direction.z);
            victim.setDeltaMovement(victim.getDeltaMovement().add(0.0, 0.35 * (1.0 - victim.getAttributeValue(
                    Attributes.KNOCKBACK_RESISTANCE)), 0.0));
            victim.syncVelocity = true;
            this.brute.playSound(SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, 1.2F, 0.6F);
            this.brute.playSound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.0F, 0.7F);
            Vec3 motion = this.brute.getDeltaMovement();
            this.brute.setDeltaMovement(motion.x * 0.2, motion.y, motion.z * 0.2);
        }

        private void hitWall() {
            this.phase = Phase.STUN;
            this.ticks = 0;
            this.brute.setPose(Pose.CROUCHING);
            this.stand();
            this.brute.playSound(SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, 1.5F, 0.5F);
            this.brute.playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.4F, 1.4F);
            if (this.brute.level() instanceof ServerLevel level) {
                Vec3 front = this.brute.position().add(this.direction.scale(this.brute.getBbWidth() * 0.6))
                        .add(0.0, this.brute.getBbHeight() * 0.6, 0.0);
                BlockPos wall = BlockPos.containing(front.add(this.direction.scale(0.5)));
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(wall)),
                        front.x, front.y, front.z, 30, 0.4, 0.6, 0.4, 0.15);
            }
        }

        private void groundDust(int count, double spread) {
            if (this.brute.level() instanceof ServerLevel level) {
                BlockPos below = this.brute.blockPosition().below();
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(below)),
                        this.brute.getX(), this.brute.getY() + 0.1, this.brute.getZ(), count, spread, 0.05, spread,
                        0.1);
            }
        }
    }
}
