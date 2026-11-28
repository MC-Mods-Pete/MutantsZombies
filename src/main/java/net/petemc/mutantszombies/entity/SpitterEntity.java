package net.petemc.mutantszombies.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.petemc.mutantszombies.config.Config;
import net.petemc.mutantszombies.util.TreeBreaker;
import org.jetbrains.annotations.NotNull;

public class SpitterEntity extends Monster implements RangedAttackMob {
    /** Target closer than this (blocks): switch from spitting to melee. */
    private static final double MELEE_START_DISTANCE = 3.0;
    /** Target farther than this (blocks): switch from melee back to spitting. */
    private static final double RANGED_START_DISTANCE = 5.0;
    /** The Spitter stops walking towards its target within this distance (blocks) and keeps spitting. */
    private static final float SPIT_RANGE = 10.0F;

    private int treeBreakCooldown = 30;

    public SpitterEntity(EntityType<SpitterEntity> type, Level world) {
        super(type, world);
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

    public @NotNull MobType getMobType() {
        return MobType.UNDEAD;
    }

    protected void dropCustomDeathLoot(@NotNull DamageSource source, int looting, boolean recentlyHitIn) {
        super.dropCustomDeathLoot(source, looting, recentlyHitIn);
        this.spawnAtLocation(new ItemStack(Items.SLIME_BALL, 2 + this.random.nextInt(3)));
    }

    public SoundEvent getAmbientSound() {
        return SoundEvents.PLAYER_BURP;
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

    public void performRangedAttack(LivingEntity target, float flval) {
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
        if (Config.getSpittersBreakLogsAndLeavesAroundThem() && !this.level().isClientSide() && --treeBreakCooldown <= 0) {
            treeBreakCooldown = 40;
            TreeBreaker.breakLogsAndLeavesAround(this, 2, 3);
        }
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
     */
    private static class SpitAtDistanceGoal extends RangedAttackGoal {
        private final SpitterEntity spitter;

        SpitAtDistanceGoal(SpitterEntity spitter) {
            super(spitter, 1.25, 50, SPIT_RANGE);
            this.spitter = spitter;
        }

        @Override
        public boolean canUse() {
            return super.canUse() && spitter.distanceToTargetSqr() > RANGED_START_DISTANCE * RANGED_START_DISTANCE;
        }

        @Override
        public boolean canContinueToUse() {
            return super.canContinueToUse() && spitter.distanceToTargetSqr() > MELEE_START_DISTANCE * MELEE_START_DISTANCE;
        }
    }

    /**
     * Melee attack while the target is close. Takes over from {@link SpitAtDistanceGoal}
     * and hands back once the target is farther away than {@link #RANGED_START_DISTANCE}.
     */
    private static class MeleeWhenCloseGoal extends MeleeAttackGoal {
        private final SpitterEntity spitter;

        MeleeWhenCloseGoal(SpitterEntity spitter) {
            super(spitter, 1.1, false);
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
