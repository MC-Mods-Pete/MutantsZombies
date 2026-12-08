package net.petemc.mutantszombies.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.SpawnPlacements.Type;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.petemc.mutantszombies.config.Config;
import net.petemc.mutantszombies.util.TreeBreaker;
import net.petemc.mutantszombies.sound.ModSounds;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;

public class MutantBruteEntity extends SlammingMonster {
    /** Ticks from the start of the attack (rears up, left arm goes up) until the smash comes down and deals the damage. */
    private static final int SLAM_DELAY = 13;
    /** Length of the attack animation (up, smash, back), also the shortest time between two attacks. */
    public static final int ATTACK_ANIMATION_TICKS = 30;

    /** Where the fist lands: this far in front of the body (blocks). */
    private static final double IMPACT_DISTANCE = 2.5;
    /** Side targets within this distance of the impact point (blocks) take {@link #SIDE_DAMAGE_FACTOR} of the damage. */
    private static final double IMPACT_RADIUS = 2.5;
    private static final float SIDE_DAMAGE_FACTOR = 0.5F;
    private static final int MAX_SIDE_TARGETS = 3;

    private int treeBreakCooldown = 30;

    public MutantBruteEntity(EntityType<MutantBruteEntity> type, Level world) {
        super(type, world, SLAM_DELAY, ATTACK_ANIMATION_TICKS);
        this.setMaxUpStep(1.0F);
        this.xpReward = 16;
    }

    /** Matches the model: the left arm in front at the smash reaches about 2.2 blocks beyond the hitbox. */
    @Override
    protected double getSlamReach() {
        return 2.2;
    }

    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new SlamAttackGoal(this));
        this.goalSelector.addGoal(4, new RandomStrollGoal(this, 1.0F));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[]{MutantBruteEntity.class}).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true,true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, true, true));
    }

    /**
     * Between the eyes of its two heads (2.975 blocks).
     * Fixed, so that it does not move with the hitbox height (default 0.85 * height).
     */
    @Override
    protected float getStandingEyeHeight(@NotNull Pose pose, @NotNull EntityDimensions dimensions) {
        return 2.975F;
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

    public @NotNull SoundEvent getHurtSound(@NotNull DamageSource damageSource) {
        return SoundEvents.HUSK_HURT;
    }

    public @NotNull SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_DEATH;
    }

    @Override
    protected void onSlamStart() {
        // roars while it rears up
        this.playSound(ModSounds.ROAR_SOUND.get(), 1.6F, 0.8F + this.random.nextFloat() * 0.1F);
    }

    /** The fist hits the ground: heavy sound, dust, and half the damage to up to three others near the impact. */
    @Override
    protected void onSlamLand(@Nullable LivingEntity hitTarget) {
        Vec3 impact = this.impactPoint();
        this.level().playSound(null, impact.x, impact.y, impact.z, SoundEvents.WARDEN_ATTACK_IMPACT, this.getSoundSource(), 2.0F, 0.6F);
        this.level().playSound(null, impact.x, impact.y, impact.z, SoundEvents.GENERIC_EXPLODE, this.getSoundSource(), 0.6F, 0.5F);
        this.level().playSound(null, impact.x, impact.y, impact.z, SoundEvents.IRON_GOLEM_ATTACK, this.getSoundSource(), 1.0F, 0.6F);

        if (this.level() instanceof ServerLevel serverLevel) {
            BlockState ground = serverLevel.getBlockState(BlockPos.containing(impact.x, impact.y - 0.2, impact.z));
            if (ground.getRenderShape() != RenderShape.INVISIBLE) {
                serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground),
                        impact.x, impact.y + 0.1, impact.z, 60, 1.0, 0.1, 1.0, 0.15);
            }
        }

        float damage = (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE) * SIDE_DAMAGE_FACTOR;
        AABB area = new AABB(impact, impact).inflate(IMPACT_RADIUS, 1.5, IMPACT_RADIUS);
        List<LivingEntity> others = this.level().getEntitiesOfClass(LivingEntity.class, area, e -> e != this && e != hitTarget
                && e.isAlive() && !(e instanceof Enemy) && !(e instanceof ArmorStand) && !e.isSpectator()
                && !(e instanceof Player player && player.isCreative())
                && horizontalDistanceSqr(e, impact) <= IMPACT_RADIUS * IMPACT_RADIUS);
        others.sort(Comparator.comparingDouble(e -> horizontalDistanceSqr(e, impact)));
        for (LivingEntity other : others.subList(0, Math.min(MAX_SIDE_TARGETS, others.size()))) {
            if (other.hurt(this.damageSources().mobAttack(this), damage)) {
                other.knockback(0.8, impact.x - other.getX(), impact.z - other.getZ());
            }
        }
    }

    private static double horizontalDistanceSqr(LivingEntity e, Vec3 point) {
        double dx = e.getX() - point.x;
        double dz = e.getZ() - point.z;
        return dx * dx + dz * dz;
    }

    /** Ground point in front of the body where the fist lands. */
    private Vec3 impactPoint() {
        float yaw = this.yBodyRot * ((float)Math.PI / 180F);
        return new Vec3(this.getX() - Math.sin(yaw) * IMPACT_DISTANCE, this.getY(), this.getZ() + Math.cos(yaw) * IMPACT_DISTANCE);
    }

    @Override
    public void tick() {
        super.tick();
        if (Config.getMutantBrutesBreakLogsAndLeavesAroundThem() && !this.level().isClientSide() && --treeBreakCooldown <= 0) {
            treeBreakCooldown = 40;
            TreeBreaker.breakLogsAndLeavesAround(this, 3, 4);
        }
    }

    public static void init() {
        SpawnPlacements.register(ModEntities.MUTANT_BRUTE.get(), Type.ON_GROUND, Types.MOTION_BLOCKING_NO_LEAVES,
                (entityType, serverLevel, reason, pos, random) ->
                        Config.getMutantBrutesSpawnNaturally()
                                && !(serverLevel.getBiome(pos).is(Biomes.MUSHROOM_FIELDS))
                                && !(serverLevel.getBiome(pos).is(Biomes.DEEP_DARK))
                                && serverLevel.getDifficulty() != Difficulty.PEACEFUL
                                && Monster.isDarkEnoughToSpawn(serverLevel, pos, random)
                                && Mob.checkMobSpawnRules(entityType, serverLevel, reason, pos, random));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 120.0)
            .add(Attributes.FOLLOW_RANGE, 25.0)
            .add(Attributes.MOVEMENT_SPEED, 0.20)
            .add(Attributes.ATTACK_DAMAGE, 18.0)
            .add(Attributes.ARMOR, 18.0)
            .add(Attributes.ATTACK_KNOCKBACK, 2.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }
}
