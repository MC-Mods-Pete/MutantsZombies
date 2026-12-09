package net.petemc.mutantszombies.entity;

import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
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
import net.petemc.mutantszombies.config.Config;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class RottenMutantEntity extends SlammingMonster {
    /**
     * Ticks from the start of the attack (slow wind-up) until the swipe goes through and deals the damage: the arm
     * passes in front of the body late in the swipe (about tick 17.6, the swipe accelerates), and the animation on
     * the client starts up to a tick after the server.
     */
    private static final int SLAM_DELAY = 18;
    /** Length of the attack animation (wind-up, swipe, recovery), also the shortest time between two attacks. */
    public static final int ATTACK_ANIMATION_TICKS = 26;

    public RottenMutantEntity(EntityType<RottenMutantEntity> type, Level world) {
        super(type, world, SLAM_DELAY, ATTACK_ANIMATION_TICKS);
        this.xpReward = 6;
    }

    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new SlamAttackGoal(this));
        this.goalSelector.addGoal(4, new RandomStrollGoal(this, 1.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[]{RottenMutantEntity.class}).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, true, true));
    }

    public SoundEvent getAmbientSound() {
        return SoundEvents.HUSK_AMBIENT;
    }

    public void playStepSound(@NotNull BlockPos pos, @NotNull BlockState blockIn) {
        this.playSound(SoundEvents.GRAVEL.stepSound().orElseThrow().value(), 0.15F, 1.0F);
    }

    public @NotNull SoundEvent getHurtSound(@NotNull DamageSource damageSource) {
        return SoundEvents.HUSK_HURT;
    }

    public @NotNull SoundEvent getDeathSound() {
        return SoundEvents.HUSK_DEATH;
    }

    /** Heavy swish of the swipe instead of the golem slam sound. */
    @Override
    protected void onSlamLand(@Nullable LivingEntity hitTarget) {
        this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.9F, 0.6F);
        if (hitTarget != null) {
            // a deep, hard thud on a hit
            this.playSound(SoundEvents.PLAYER_ATTACK_STRONG, 1.0F, 0.6F);
            this.playSound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 0.5F, 0.7F);
        }
    }

    public static void init(RegisterSpawnPlacementsEvent event) {
        event.register(ModEntities.ROTTEN_MUTANT.get(), SpawnPlacementTypes.ON_GROUND, Types.MOTION_BLOCKING_NO_LEAVES,
                (entityType, serverLevel, reason, pos, random) ->
                        Config.getRottenMutantsSpawnNaturally()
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
            .add(Attributes.MAX_HEALTH, 30.0)
            .add(Attributes.FOLLOW_RANGE, 30.0)
            .add(Attributes.MOVEMENT_SPEED, 0.18)
            .add(Attributes.ATTACK_DAMAGE, 9.0)
            .add(Attributes.ARMOR, 0.6)
            .add(Attributes.ATTACK_KNOCKBACK, 0.1)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.1);
    }
}
