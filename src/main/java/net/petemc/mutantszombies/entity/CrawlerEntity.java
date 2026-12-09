package net.petemc.mutantszombies.entity;

import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import com.nyfaria.awcapi.ClimberHelper;
import com.nyfaria.awcapi.entity.ClimberComponent;
import com.nyfaria.awcapi.entity.IAdvancedClimber;
import com.nyfaria.awcapi.entity.movement.ClimberPathNavigator;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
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

public class CrawlerEntity extends SlammingMonster implements IAdvancedClimber {
    /**
     * Ticks from the start of the attack until the damage: the claw strikes and the jaws snap shut about 2.9 ticks
     * after the start of the animation. The EMF animation on the client starts about 1.5 ticks after the server
     * (measured on the Spitter).
     */
    private static final int SLAM_DELAY = 4;
    /** Length of the attack animation (0.6 s, as in CrawlerModel and the EMF animation). */
    public static final int ATTACK_ANIMATION_TICKS = 12;

    private final ClimberComponent climberComponent = new ClimberComponent(this);
    private int stuckInWallTicks = 0;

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
        // initClimber sets moveControl/lookControl/jumpControl and the step height to 0.1
        ClimberHelper.initClimber(this);
        // 0.6F = standard mob step height: high enough for edge traversal while climbing,
        // but low enough to avoid being pushed into the opposite wall in a 2x2 shaft (0.9 blocks of clearance)
        // (1.0F was too large → entity got stuck in wall)
        this.getAttribute(Attributes.STEP_HEIGHT).setBaseValue(0.6);
    }

    // =========================================================================
    // IAdvancedClimber – exakt wie SpiderMixin
    // =========================================================================

    @Override
    public ClimberComponent getClimberComponent() { return climberComponent; }

    @Override
    public Mob asMob() { return this; }

    @Override
    public float getMovementSpeed() {
        return (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED);
    }

    @Override
    public float getBlockSlipperiness(BlockPos pos) {
        BlockState state = this.level().getBlockState(pos);
        return state.getBlock().getFriction() * 0.91f;
    }

    // The lerp setters are part of IAdvancedClimber, but awcapi for 26.1 does not call them (since 1.21.5 the
    // interpolation of the position and rotation lives in LivingEntity's InterpolationHandler).
    @Override
    public void setLerpYRot(Float yRot) { }

    @Override
    public void setLerpXRot(Float xRot) { }

    @Override
    public void setLerpYHeadRot(Float yHeadRot) { }

    @Override
    public void setLerpHeadSteps(int steps) { }

    // =========================================================================
    // Navigation – ClimberPathNavigator (useVanillaBehaviour=true)
    // Internally: AdvancedClimberPathNavigator(entity, level, false, true, true)
    // =========================================================================

    @Override
    protected @NotNull PathNavigation createNavigation(@NotNull Level level) {
        // useVanillaBehaviour=FALSE → awcapi uses 3D pathfinding for walls/ceilings!
        // useVanillaBehaviour=true would fall back to 2D vanilla navigation → getting stuck on corners
        ClimberPathNavigator<CrawlerEntity> nav = new ClimberPathNavigator<>(this, level, false);
        nav.setCanFloat(true);  // true = can float/swim (SpiderMixin value)
        return nav;
    }

    // =========================================================================
     // IAdvancedPathFindingEntity – exactly like SpiderMixin
    // =========================================================================

    /** Max ticks before stuck check kicks in (SpiderMixin: bipush 40) */
    @Override
    public int getMaxStuckCheckTicks() { return 40; }

    /** Disable bridge pathing (SpiderMixin: ldc -1.0F; freturn) */
    @Override
    public float getBridgePathingMalus(@NotNull Mob mob, @NotNull BlockPos pos, @NotNull Node node) { return -1.0F; }

    /** Allow climbing on ALL blocks (SpiderMixin: !blockState.is(NON_CLIMBABLE)). Since we have no NON_CLIMBABLE tag, just return true. */
    @Override
    public boolean canClimbOnBlock(@NotNull BlockState state, @NotNull BlockPos pos) { return true; }

    /** Disable debug pathing preview */
    @Override
    public boolean shouldTrackPathingTargets() { return false; }

    /**
     * Pathfinding cost calculation – exactly like SpiderMixin:
     * - If offset.getY() == 0 (horizontal movement): return standard malus
     * - If Y != 0 (vertical movement = climbing): check if any allowed direction
     *   has a climbable block; if not → -1.0F (impassable)
     */
    @Override
    public float getPathingMalus(@NotNull BlockGetter level, @NotNull Mob mob,
                                  @NotNull PathType pathType, @NotNull BlockPos pos,
                                  @NotNull Vec3i offset,
                                  @NotNull java.util.function.Predicate<Direction> allowedDirections) {
        if (offset.getY() != 0) {
            BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
            for (Direction dir : Direction.values()) {
                if (!allowedDirections.test(dir)) continue;
                mutable.set(pos.getX() + dir.getStepX(),
                            pos.getY() + dir.getStepY(),
                            pos.getZ() + dir.getStepZ());
                BlockState state = level.getBlockState(mutable);
                if (this.canClimbOnBlock(state, mutable)) {
                    return mob.getPathfindingMalus(pathType);
                }
            }
            return -1.0F;
        }
        return mob.getPathfindingMalus(pathType);
    }

    // =========================================================================
     // Physics methods – 1:1 ported from SpiderMixin bytecode
    // =========================================================================

    /**
     * onClimbable() → always false.
     * awcapi fully handles gravity and surface adhesion.
     * (SpiderMixin: iconst_0; ireturn)
     */
    @Override
    public boolean onClimbable() { return false; }

    /**
     * tickClimber MUST be called in tick() (corresponds to @Inject HEAD in SpiderMixin$onTick).
     * It updates prevAttachmentNormal, prevAttachmentOffset etc. for frame interpolation.
     * Without this call, preRenderClimber cannot compute correct orientation rotation
     * → entity doesn't rotate on walls/ceiling.
     */
    @Override
    public void tick() {
        ClimberHelper.tickClimber(this);
        super.tick();
        if (!this.level().isClientSide()) {
            tryRescueFromWall();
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

    /**
     * Detects if the crawler is stuck inside a solid block and ejects it.
     * This handles edge cases during wall/ceiling transitions where the hitbox
     * briefly overlaps with block geometry and the entity gets trapped.
     */
    private void tryRescueFromWall() {
        BlockPos center = this.blockPosition();
        BlockState centerState = this.level().getBlockState(center);

        if (centerState.isSuffocating(this.level(), center)) {
            stuckInWallTicks++;
            if (stuckInWallTicks >= 3) {
                stuckInWallTicks = 0;
                // Prefer ejecting away from the climbing surface, then try all directions
                Direction groundSide = getClimberComponent().getGroundSide();
                Direction[] preferred = new Direction[Direction.values().length];
                int i = 0;
                if (groundSide != null) preferred[i++] = groundSide.getOpposite();
                for (Direction d : Direction.values()) {
                    if (d != groundSide) preferred[i++] = d;
                }
                for (Direction dir : preferred) {
                    if (dir == null) continue;
                    BlockPos candidate = center.relative(dir);
                    if (!this.level().getBlockState(candidate).isSuffocating(this.level(), candidate)) {
                        this.setPos(candidate.getX() + 0.5, candidate.getY(), candidate.getZ() + 0.5);
                        this.setDeltaMovement(Vec3.ZERO);
                        break;
                    }
                }
            }
        } else {
            stuckInWallTicks = 0;
        }
    }

    /**
     * aiStep: call livingTickClimber BEFORE super.aiStep().
     * (SpiderMixin: invokestatic livingTickClimber → invokespecial Monster.aiStep)
     */
    @Override
    public void aiStep() {
        ClimberHelper.livingTickClimber(this);
        // awcapi 1.0.2 updates the attachment and orientation only in travel(), which Minecraft 26.x no longer calls on
        // the client, so climbing Crawlers were drawn upright. Remove once awcapi does this itself (else it runs twice).
        if (this.level().isClientSide() && !(this.isEffectiveAi() || this.isLocalInstanceAuthoritative())) {
            getClimberComponent().updateOffsetsAndOrientation();
        }
        super.aiStep();
    }

    /**
     * Minecraft 26.x computes the walk animation on the client from the horizontal movement only, so on walls and
     * ceilings the legs hardly moved. Count the height there too (client only, the server is unchanged).
     */
    @Override
    public void calculateEntityAnimation(boolean includeHeight) {
        super.calculateEntityAnimation(includeHeight || this.level().isClientSide());
    }

    /**
     * lookAt: transform lookup direction into the local coordinate system of the current surface.
     * (SpiderMixin m_7618_: diff = vec - eyePos → orientation.getLocal(diff) → super.lookAt(eyePos + diff))
     * Without this override, the entity looks in wrong directions while climbing.
     */
    @Override
    public void lookAt(@NotNull EntityAnchorArgument.Anchor anchor, @NotNull Vec3 vec) {
        Vec3 diff = vec.subtract(this.getEyePosition());
        diff = this.getOrientation().getLocal(diff);
        super.lookAt(anchor, this.getEyePosition().add(diff));
    }

    /**
      * move: handleMove(true)=PRE → super.move() → handleMove(false)=POST
      * NOTE: true=pre, false=post (SpiderMixin bytecode: iconst_1 before super, iconst_0 after super)
     */
    @Override
    public void move(@NotNull MoverType type, @NotNull Vec3 delta) {
        ClimberHelper.handleMove(this, type, delta, true);   // PRE
        super.move(type, delta);
        ClimberHelper.handleMove(this, type, delta, false);  // POST
    }

    /**
     * getOnPos: corrected block position for surface detection.
     * (SpiderMixin: super.getOnPos() → ClimberHelper.getAdjustedOnPosition)
     */
    @Override
    public @NotNull BlockPos getOnPos() {
        return ClimberHelper.getAdjustedOnPosition(this, super.getOnPos());
    }

    /**
     * travel: handleTravel → if false, super.travel(); ALWAYS postTravel.
     * (SpiderMixin: handleTravel → ifne skip_super → postTravel)
     */
    @Override
    public void travel(@NotNull Vec3 travelVector) {
        if (!ClimberHelper.handleTravel(this, travelVector)) {
            super.travel(travelVector);
        }
        ClimberHelper.postTravel(this, travelVector);
    }

    /**
     * jumpFromGround: handleJump → if false, super.jumpFromGround().
     * (SpiderMixin m_6135_: handleJump → ifne skip_super)
     */
    @Override
    public void jumpFromGround() {
        if (!ClimberHelper.handleJump(this)) {
            super.jumpFromGround();
        }
    }

    // =========================================================================
    // NBT – ClimberComponent speichern/laden (SpiderMixin: addAdditional/readAdditional)
    // =========================================================================

    @Override
    public void addAdditionalSaveData(@NotNull ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (climberComponent != null) climberComponent.writeToNbt(output);
    }

    @Override
    public void readAdditionalSaveData(@NotNull ValueInput input) {
        super.readAdditionalSaveData(input);
        if (climberComponent != null) climberComponent.readFromNbt(input);
    }

    // =========================================================================
     // Goals / Attributes / Sounds – unchanged
    // =========================================================================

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
        // Prevent suffocation: crawler crawls on walls and contacts blocks –
        // this is intentional and should not cause damage.
        if (damageSource.is(DamageTypes.IN_WALL)) return false;
        return super.hurtServer(level, damageSource, amount);
    }

    /**
     * Minecraft checks every tick whether the eye position is inside a solid block.
     * While wall climbing this is unavoidable (transition floor→wall→ceiling in tight shafts).
     * isInWall() = false prevents the check from dealing any damage.
     */
    @Override
    public boolean isInWall() {
        // While wall crawling, the crawler is intentionally
        // close to/in block geometry – disable suffocation check here.
        ClimberComponent cc = getClimberComponent();
        if (cc != null) {
            // If not on ground (DOWN), we're climbing – ignore suffocation
            Direction side = cc.getGroundSide();
            if (side != Direction.DOWN) {
                return false;
            }
        }
        return super.isInWall();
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
