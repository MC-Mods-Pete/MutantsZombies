package net.petemc.mutantszombies.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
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
import org.jetbrains.annotations.NotNull;

public class BlisterZombieEntity extends Monster {

    public BlisterZombieEntity(EntityType<BlisterZombieEntity> type, Level world) {
        super(type, world);
        this.setMaxUpStep(1.0F);
        this.xpReward = 6;
    }

    /**
     * Head twitch, 0..1 at the given age in ticks: a fast gate (every 1.4 s, open ~0.25 s) that only passes now and
     * then, when two slow waves line up, so the twitches come at uneven times (about every 4 s on average). Must stay
     * the same formula as var.twitch in the EMF animation (docs/emf/mkjem.py in the notes repo), which uses age too.
     */
    public static float twitch(float age) {
        float gate = Mth.clamp((float)Math.sin(age * 0.23F) * 7.0F - 6.0F, 0.0F, 1.0F);
        float allow = (float)(Math.sin(age * 0.047F + 1.0F) * Math.sin(age * 0.031F + 3.0F));
        return gate * Mth.clamp(allow * 50.0F - 16.0F, 0.0F, 1.0F);
    }

    @Override
    public void tick() {
        super.tick();
        // client only, in step with the animation: a bony click when a twitch starts
        if (this.level().isClientSide && !this.isSilent() && this.isAlive()
                && twitch(this.tickCount) > 0.0F && twitch(this.tickCount - 1) <= 0.0F) {
            this.level().playLocalSound(this.getX(), this.getEyeY(), this.getZ(), SoundEvents.BONE_BLOCK_HIT,
                    this.getSoundSource(), 0.7F, 1.5F + this.random.nextFloat() * 0.4F, false);
        }
    }

    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, false));
        this.goalSelector.addGoal(4, new RandomStrollGoal(this, 1.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[]{BlisterZombieEntity.class}).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, true, true));
    }

    public @NotNull MobType getMobType() {
        return MobType.UNDEAD;
    }

    public SoundEvent getAmbientSound() {
        return SoundEvents.SCULK_SHRIEKER_SHRIEK;
    }

    public void playStepSound(@NotNull BlockPos pos, @NotNull BlockState blockIn) {
        this.playSound(SoundEvents.GRAVEL_STEP, 0.15F, 1.0F);
    }

    public @NotNull SoundEvent getHurtSound(@NotNull DamageSource damageSource) {
        return SoundEvents.ZOMBIE_HURT;
    }

    public @NotNull SoundEvent getDeathSound() {
        return SoundEvents.HUSK_DEATH;
    }

    public static void init() {
        SpawnPlacements.register(ModEntities.BLISTER_ZOMBIE.get(), Type.ON_GROUND, Types.MOTION_BLOCKING_NO_LEAVES,
                (entityType, serverLevel, reason, pos, random) ->
                        Config.getBlisterZombiesSpawnNaturally()
                            && !(serverLevel.getBiome(pos).is(Biomes.MUSHROOM_FIELDS))
                            && !(serverLevel.getBiome(pos).is(Biomes.DEEP_DARK))
                            && serverLevel.getDifficulty() != Difficulty.PEACEFUL
                            && Monster.isDarkEnoughToSpawn(serverLevel, pos, random)
                            && Mob.checkMobSpawnRules(entityType, serverLevel, reason, pos, random));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 24.0)
            .add(Attributes.FOLLOW_RANGE, 30.0)
            .add(Attributes.MOVEMENT_SPEED, 0.28)
            .add(Attributes.ATTACK_DAMAGE, 5.0)
            .add(Attributes.ARMOR, 0.6)
            .add(Attributes.ATTACK_KNOCKBACK, 0.1)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.1);
    }
}
