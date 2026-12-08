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
import net.petemc.mutantszombies.sound.ModSounds;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BlisterZombieEntity extends SlammingMonster {
    /**
     * Ticks from the start of the attack until the damage: the hands clap together in front about 3.3 ticks after the start of the animation. The EMF animation on the
     * client starts about 1.5 ticks after the server (measured on the Spitter).
     */
    private static final int SLAM_DELAY = 5;
    /** Length of the attack animation (0.6 s, as in the EMF animation), also the shortest time between two attacks. */
    public static final int ATTACK_ANIMATION_TICKS = 12;

    public BlisterZombieEntity(EntityType<BlisterZombieEntity> type, Level world) {
        super(type, world, SLAM_DELAY, ATTACK_ANIMATION_TICKS);
        this.setMaxUpStep(1.0F);
        this.xpReward = 6;
    }

    /** Length of a twitch slot in ticks; at most one twitch per slot. */
    private static final int TWITCH_SLOT = 40;
    /** Twitch length per click variant in ticks (the rattle in blister_click1..3.ogg). */
    private static final float[] TWITCH_TICKS = {12.6F, 11.0F, 10.2F};

    /*
     * Head twitch timing. Must stay the same as var.tw_* / var.twitch in the EMF animation (docs/emf/mkjem.py in the
     * notes repo), which uses age = tickCount + partial tick: time is cut into slots of 40 ticks, about half of them
     * (irregular) get a twitch that starts at an uneven whole tick (4-24) and lasts as long as the slot's click variant.
     */
    private static boolean slotHasTwitch(int slot) {
        return Mth.sin(slot * 2.39F + 0.7F) * Mth.sin(slot * 1.13F + 2.1F) > -0.05F;
    }

    private static int twitchStart(int slot) {
        return Mth.floor(4.0F + 10.0F * (1.0F + Mth.sin(slot * 3.7F + 1.0F)));
    }

    private static int twitchVariant(int slot) {
        return Math.floorMod(slot, 3);
    }

    /** Head roll of the twitch in radians at the given age in ticks (0 outside a twitch), without any scaling. */
    public static float twitchRoll(float age) {
        int slot = Mth.floor(age / TWITCH_SLOT);
        if (!slotHasTwitch(slot)) {
            return 0.0F;
        }
        float u = age - slot * TWITCH_SLOT - twitchStart(slot);
        float length = TWITCH_TICKS[twitchVariant(slot)];
        if (u < 0.0F || u >= length) {
            return 0.0F;
        }
        float envelope = Mth.clamp(u * 3.0F, 0.0F, 1.0F) * Mth.clamp((length - u) / 2.0F, 0.0F, 1.0F);
        return envelope * (0.2F * Mth.sin(u * 2.3F) + 0.12F * Mth.sin(u * 3.9F + 1.0F));
    }

    @Override
    public void tick() {
        super.tick();
        // client only, in step with the animation: a throat click when a twitch starts
        if (this.level().isClientSide && !this.isSilent() && this.isAlive()) {
            int slot = Math.floorDiv(this.tickCount, TWITCH_SLOT);
            if (slotHasTwitch(slot) && this.tickCount - slot * TWITCH_SLOT == twitchStart(slot)) {
                SoundEvent click = ModSounds.BLISTER_TWITCH_SOUNDS.get(twitchVariant(slot)).get();
                // pitch 1: the twitch length matches the sound
                this.level().playLocalSound(this.getX(), this.getEyeY(), this.getZ(), click, this.getSoundSource(),
                        0.8F, 1.0F, false);
            }
        }
    }

    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new SlamAttackGoal(this, 1.2));
        this.goalSelector.addGoal(4, new RandomStrollGoal(this, 1.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[]{BlisterZombieEntity.class}).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, true, true));
    }

    /** No slam sound: the hit itself (hurt sound of the target) is enough. */
    @Override
    protected void onSlamLand(@Nullable LivingEntity hitTarget) {
    }

    /**
     * In the middle of the head, 1.955 blocks (it has no eyes).
     * Fixed, so that it does not move with the hitbox height (default 0.85 * height).
     */
    @Override
    protected float getStandingEyeHeight(@NotNull Pose pose, @NotNull EntityDimensions dimensions) {
        return 1.955F;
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
