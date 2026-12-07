package net.petemc.mutantszombies.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.petemc.mutantszombies.MutantsZombies;
import net.petemc.mutantszombies.entity.CrawlerEntity;
import org.jetbrains.annotations.NotNull;

public class CrawlerModel<T extends CrawlerEntity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(MutantsZombies.MOD_ID, "crawler"), "main");
    public final ModelPart head;
    public final ModelPart torso;
    public final ModelPart left_arm;
    public final ModelPart right_arm;
    public final ModelPart left_leg;
    public final ModelPart right_leg;
    private final ModelPart topJaw;
    private final ModelPart bottomJaw;
    private final ModelPart topTeeth;
    private final ModelPart bottomTeeth;
    private final ModelPart[] cheeks;
    private final ModelPart tongue;
    private final ModelPart[] tongueSegments;
    private final ModelPart[] shins;
    private final ModelPart[] forearms;

    // Animation: simpler twin of the EMF animation of the built-in pack (generator mkjem.py, crawler), same names.
    // Pivots of the code model; the body turns around BODY, the jaws (and teeth, cheeks, tongue) around the hinge.
    private static final float[] BODY = {0.0F, 19.0F, 3.0F};
    private static final float[] HEAD_PIVOT = {0.0F, 15.0F, -4.0F};
    private static final float[] TORSO_PIVOT = {0.0F, 19.0F, 2.0F};
    private static final float[][] ARM_PIVOTS = {{-4.0F, 16.0F, -3.0F}, {4.0F, 16.0F, -3.0F}};
    private static final float[][] LEG_PIVOTS = {{-4.0F, 17.0F, 9.0F}, {4.0F, 17.0F, 10.0F}};
    private static final float HINGE_Y = 1.0F;
    private static final float HINGE_Z = -1.0F;
    private static final float[][] CHEEK_OFFSETS = {{-3.0F, 3.0F, -4.0F}, {3.0F, 3.0F, -4.0F}};
    private static final float[] TONGUE_OFFSET = {0.0F, 2.0F, -8.0F};
    // tongue segments from the root: cube_r9, cube_r8, cube_r7
    private static final float[][] TONGUE_SEGMENT_OFFSETS = {{0.0F, -1.0F, 7.0F}, {-1.0F, 0.0F, 2.0F}, {0.0F, 0.0F, 0.0F}};
    private static final float[][] TONGUE_SEGMENT_ROTATIONS = {{0.1772F, 0.1719F, 0.0306F}, {0.3917F, -0.3564F, -0.151F},
            {0.6988F, 0.0859F, 0.0152F}};
    // shins (right cube_r17, left cube_r15) bend at the knee (their front end): offset, code rotation, columns y and z
    // of their rotation matrix (Rz Ry Rx), knee (y, z) in the shin's own frame
    private static final float[][] SHIN_OFFSETS = {{4.0F, 2.0F, 0.0F}, {-4.0F, 2.0F, -1.0F}};
    private static final float[][] SHIN_ROTATIONS = {{-0.3491F, 0.0F, 0.3491F}, {-0.3491F, 0.0F, -0.3491F}};
    private static final float[][][] SHIN_AXES = {{{-0.3214F, 0.883F, -0.3421F}, {-0.117F, 0.3214F, 0.9397F}},
            {{0.3214F, 0.883F, -0.3421F}, {0.117F, 0.3214F, 0.9397F}}};
    private static final float KNEE_Y = 4.0F;
    private static final float KNEE_Z = -3.0F;
    // (hip xRot, knee) with the foot tucked 0.6 px forward; (hip, knee) per px foot back and per px foot up
    private static final float[] LEG_REST = {-0.18F, 0.11F};
    private static final float[][] LEG_PER_PX = {{0.29F, -0.16F}, {-0.12F, 0.175F}};
    // forearms (right cube_r13, left cube_r11) bend at the elbow around their own y axis: offset, code rotation,
    // columns x and z of their rotation matrix (right, left), elbow (x of the left arm, z) in the forearm's own frame,
    // and the change of rx, ry, rz as cubic polynomials in the elbow angle (left arm; right: ry, rz negated)
    private static final float[] FOREARM_OFFSET = {0.0F, 3.0F, -1.0F};
    private static final float[][] FOREARM_ROTATIONS = {{0.897F, -0.3093F, -0.4295F}, {0.897F, 0.3093F, 0.4295F}};
    private static final float[][][] FOREARM_AXES = {{{0.866F, -0.3967F, 0.3044F}, {-0.4981F, -0.6314F, 0.5943F}},
            {{0.866F, 0.3967F, -0.3044F}, {0.4981F, -0.6314F, 0.5943F}}};
    private static final float ELBOW_X = 4.0F;
    private static final float ELBOW_Z = 1.5F;
    private static final float[][] ELBOW_EULER = {{0.2718F, 0.3042F, 0.0016F}, {0.6309F, -0.1112F, -0.104F},
            {0.8474F, 0.163F, 0.0542F}};
    private static final float ATTACK_TICKS = CrawlerEntity.ATTACK_ANIMATION_TICKS;
    private static final float LAND_TICKS = 8.0F;
    // the tongue rests pulled back in the maw and darts out briefly: idle twice every LICK_PERIOD ticks, chasing
    // once every DART_PERIOD ticks
    private static final float LICK_PERIOD = 60.0F;
    private static final float LICK_LENGTH = 8.0F;
    private static final float DART_PERIOD = 22.0F;
    private static final float DART_LENGTH = 5.0F;
    // standing: a leg (right, left) shifts every n ticks, within SHUFFLE_LENGTH ticks
    private static final float[] SHUFFLE_PERIODS = {53.0F, 67.0F};
    private static final float SHUFFLE_LENGTH = 10.0F;

    public CrawlerModel(ModelPart root) {
        this.head = root.getChild("head");
        this.torso = root.getChild("torso");
        this.left_arm = root.getChild("left_arm");
        this.right_arm = root.getChild("right_arm");
        this.left_leg = root.getChild("left_leg");
        this.right_leg = root.getChild("right_leg");
        this.topJaw = this.head.getChild("topjaw_r1");
        this.bottomJaw = this.head.getChild("bottomjaw_r1");
        ModelPart teeth = this.head.getChild("teeth");
        this.topTeeth = teeth.getChild("topteeth").getChild("cube_r2");
        this.bottomTeeth = teeth.getChild("bottomteeth").getChild("cube_r1");
        this.cheeks = new ModelPart[]{this.head.getChild("rightcheek"), this.head.getChild("leftcheek")};
        this.tongue = this.head.getChild("tounge");
        this.tongueSegments = new ModelPart[]{this.tongue.getChild("cube_r9"), this.tongue.getChild("cube_r8"),
                this.tongue.getChild("cube_r7")};
        this.shins = new ModelPart[]{this.right_leg.getChild("cube_r17"), this.left_leg.getChild("cube_r15")};
        this.forearms = new ModelPart[]{this.right_arm.getChild("cube_r13"), this.left_arm.getChild("cube_r11")};
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition head = partdefinition.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, 15.0F, -4.0F));
        head.addOrReplaceChild("bottomjaw_r1", CubeListBuilder.create().texOffs(37, 28).addBox(-3.0F, 0.0F, -5.0F, 6.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 1.0F, -1.0F, 0.48F, 0.0F, 0.0F));
        head.addOrReplaceChild("topjaw_r1", CubeListBuilder.create().texOffs(31, 0).addBox(-3.0F, -4.0F, -6.0F, 6.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 1.0F, -1.0F, -0.48F, 0.0F, 0.0F));
        PartDefinition teeth = head.addOrReplaceChild("teeth", CubeListBuilder.create(), PartPose.offset(0.0F, 1.0F, -1.0F));
        PartDefinition bottomteeth = teeth.addOrReplaceChild("bottomteeth", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        bottomteeth.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(3, 12).addBox(-1.0F, -1.0F, -5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(11, 12).addBox(-3.0F, -1.0F, -5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(4, 4).addBox(1.0F, -1.0F, -5.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.48F, 0.0F, 0.0F));
        PartDefinition topteeth = teeth.addOrReplaceChild("topteeth", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        topteeth.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(8, 11).addBox(1.0F, 0.0F, -6.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(7, 0).addBox(-2.0F, 0.0F, -6.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.48F, 0.0F, 0.0F));
        PartDefinition rightcheek = head.addOrReplaceChild("rightcheek", CubeListBuilder.create(), PartPose.offset(-3.0F, 3.0F, -4.0F));
        rightcheek.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(11, 0).addBox(0.0F, -4.0053F, -0.5374F, 0.5F, 4.0F, 0.5F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3924F, 0.0167F, 0.0403F));
        rightcheek.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(9, 5).addBox(-3.0F, -4.0F, -4.0F, 0.5F, 6.0F, 0.5F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, -2.0F, 3.0F, 0.1308F, -0.0057F, 0.0433F));
        PartDefinition leftcheek = head.addOrReplaceChild("leftcheek", CubeListBuilder.create(), PartPose.offset(3.0F, 3.0F, -4.0F));
        leftcheek.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(0, 7).addBox(-0.5F, -5.0053F, -0.5374F, 0.5F, 5.0F, 0.5F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3957F, 0.1209F, -0.0503F));
        leftcheek.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(5, 6).addBox(2.5F, -4.5F, -4.0F, 0.5F, 6.0F, 0.5F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.0F, -2.0F, 3.0F, 0.218F, 0.0094F, -0.0426F));
        PartDefinition tounge = head.addOrReplaceChild("tounge", CubeListBuilder.create(), PartPose.offset(0.0F, 2.0F, -8.0F));
        tounge.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(0, 4).addBox(-0.4F, 0.0307F, -2.0984F, 1.0F, 0.5F, 2.2F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6988F, 0.0859F, 0.0152F));
        tounge.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -0.6166F, -2.3061F, 1.5F, 0.5F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, 0.0F, 2.0F, 0.3917F, -0.3564F, -0.151F));
        tounge.addOrReplaceChild("cube_r9", CubeListBuilder.create().texOffs(46, 10).addBox(-1.0F, -0.5F, -5.0F, 2.0F, 0.5F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.0F, 7.0F, 0.1772F, 0.1719F, 0.0306F));
        PartDefinition torso = partdefinition.addOrReplaceChild("torso", CubeListBuilder.create(), PartPose.offset(0.0F, 19.0F, 2.0F));
        torso.addOrReplaceChild("cube_r10", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -7.0F, 8.0F, 3.0F, 15.0F, new CubeDeformation(0.0F)).texOffs(30, 18).addBox(-4.0F, -5.0F, -7.0F, 8.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.1745F, 0.0F, 0.0F));
        PartDefinition left_arm = partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(4.0F, 16.0F, -3.0F));
        left_arm.addOrReplaceChild("cube_r11", CubeListBuilder.create().texOffs(37, 36).addBox(3.0F, -1.0F, -5.0F, 2.0F, 2.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 3.0F, -1.0F, 0.897F, 0.3093F, 0.4295F));
        left_arm.addOrReplaceChild("cube_r12", CubeListBuilder.create().texOffs(0, 41).addBox(0.0F, -2.0F, -3.0F, 3.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 3.0F, -1.0F, 0.9964F, -0.3332F, -0.468F));
        PartDefinition right_arm = partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-4.0F, 16.0F, -3.0F));
        right_arm.addOrReplaceChild("cube_r13", CubeListBuilder.create().texOffs(11, 43).addBox(-5.0F, -1.0F, -5.0F, 2.0F, 2.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 3.0F, -1.0F, 0.897F, -0.3093F, -0.4295F));
        right_arm.addOrReplaceChild("cube_r14", CubeListBuilder.create().texOffs(29, 45).addBox(-3.0F, -2.0F, -3.0F, 3.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 3.0F, -1.0F, 0.9964F, 0.3332F, 0.468F));
        PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(4.0F, 17.0F, 10.0F));
        left_leg.addOrReplaceChild("cube_r15", CubeListBuilder.create().texOffs(15, 20).addBox(4.25F, 3.0F, -3.0F, 2.0F, 2.0F, 11.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.0F, 2.0F, -1.0F, -0.3491F, 0.0F, -0.3491F));
        left_leg.addOrReplaceChild("cube_r16", CubeListBuilder.create().texOffs(22, 33).addBox(-0.5F, -1.7934F, -2.3912F, 3.5F, 3.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 1.0F, -1.0F, -2.4871F, 0.0F, -0.3491F));
        PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-4.0F, 17.0F, 9.0F));
        right_leg.addOrReplaceChild("cube_r17", CubeListBuilder.create().texOffs(0, 18).addBox(-6.25F, 3.0F, -3.0F, 2.0F, 2.0F, 11.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.0F, 2.0F, 0.0F, -0.3491F, 0.0F, 0.3491F));
        right_leg.addOrReplaceChild("cube_r18", CubeListBuilder.create().texOffs(0, 31).addBox(-3.0F, -1.7934F, -2.3912F, 3.5F, 3.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, -2.4871F, 0.0F, 0.3491F));
        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    public void renderToBuffer(@NotNull PoseStack poseStack, @NotNull VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.head.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        this.torso.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        this.left_arm.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        this.right_arm.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        this.left_leg.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        this.right_leg.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }

    public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        float age = ageInTicks;
        float spd = Math.min(limbSwingAmount * 1.2F, 1.0F);
        float agg = entity.isAggressive() ? 1.0F : 0.0F;
        // attack (12 ticks): gape, tongue lashes, claw up, lunge, snap shut, shake the head, back
        float t = entity.getAttackAge(age) / ATTACK_TICKS;
        float act = t >= 0.0F && t < 1.0F ? 1.0F : 0.0F;
        float rec = smooth((t - 0.6F) / 0.4F);
        float w = act * smooth(t / 0.06F) * (1.0F - rec);
        float gape = act * smooth(t / 0.15F) * (1.0F - smooth((t - 0.15F) / 0.11F));
        float snap = act * smooth((t - 0.15F) / 0.11F) * (1.0F - rec);
        float lunge = act * smooth((t - 0.1F) / 0.12F) * (1.0F - rec);
        float shake = act * smooth((t - 0.25F) / 0.08F) * (1.0F - rec);
        float raise = act * smooth(t / 0.14F) * (1.0F - smooth((t - 0.14F) / 0.1F));
        float strike = act * smooth((t - 0.14F) / 0.1F) * (1.0F - rec);
        float lash = act * smooth(t / 0.08F) * (1.0F - smooth((t - 0.14F) / 0.08F));
        // pounce: wind-up (crouching), in the air (sprinting), landing
        float crouch = entity.isCrouching() ? smooth(entity.getCrouchAge(age) / 4.0F)
                : 1.0F - smooth(entity.getCrouchEndAge(age) / 3.3F);
        float air = entity.isSprinting() ? smooth(entity.getLeapAge(age) / 2.5F)
                : 1.0F - smooth(entity.getLandAge(age) / 2.5F);
        // time in the air (held after landing), arc 0 = take-off .. 1 = coming down (10 ticks)
        float flight = entity.isSprinting() ? entity.getLeapAge(age) : entity.getLeapAge(age) - entity.getLandAge(age);
        float arc = Mth.clamp(flight / 10.0F, 0.0F, 1.0F);
        float tl = entity.getLandAge(age) / LAND_TICKS;
        float land = tl >= 0.0F && tl < 1.0F ? smooth(tl / 0.12F) * (1.0F - smooth((tl - 0.3F) / 0.7F)) : 0.0F;
        float hurt = entity.hurtTime > 0 ? Mth.sin((float)Math.PI * (1.0F - entity.hurtTime / 10.0F)) : 0.0F;
        float dead = Mth.clamp(entity.deathTime / 4.0F, 0.0F, 1.0F);
        float spasm = dead * (1.0F - Mth.clamp(entity.deathTime / 20.0F, 0.0F, 1.0F)) * Mth.sin(age * 3.3F);
        float breath = Mth.sin(age * (agg > 0.0F ? 0.25F : 0.1F));
        float p = limbSwing * 1.5F;
        float busy = Mth.clamp(crouch + air + w + land + dead, 0.0F, 1.0F);
        float gait = spd * (1.0F - busy);

        // body: snakes and surges with the gait, presses down for the pounce, stretches in the air
        float lean = 0.04F * agg + 0.12F * crouch + air * (0.05F + 0.3F * arc) + 0.1F * land + 0.12F * lunge - 0.08F * gape - 0.15F * hurt;
        float twist = 0.1F * Mth.sin(p) * gait + 0.12F * Mth.sin(age * 0.9F) * crouch + 0.06F * Mth.sin(age * 2.2F) * shake;
        float roll = 0.05F * Mth.sin(p) * gait + 0.1F * Mth.sin(age * 2.9F) * hurt + 0.06F * spasm;
        float drop = 0.15F * (1.0F + Mth.cos(p * 2.0F)) * gait + 0.8F * agg * (1.0F - busy) + 2.0F * crouch - air + 1.5F * land
                + 0.5F * lunge - 0.6F * hurt;
        float surge = -0.2F * (1.0F + Mth.sin(p * 2.0F)) * gait - 2.5F * lunge + crouch + 0.8F * hurt;
        follow(this.torso, TORSO_PIVOT, lean, twist, roll, drop, surge);
        this.torso.xRot = lean;
        this.torso.yRot = twist;
        this.torso.zRot = roll;
        this.torso.xScale = 1.0F + 0.025F * breath;
        this.torso.yScale = 1.0F + 0.04F * breath;

        // head: steady on the target, sudden twitches now and then (offset per mob)
        float seed = Mth.frac(entity.getId() * 0.618034F) * 300.0F;
        float calm = 1.0F - 0.7F * busy;
        float tilt = glance((age + seed) / 37.0F, 37.0F, 0.4F, 1.7F);
        float turn = glance((age + seed + 13.0F) / 29.0F, 29.0F, 0.3F, 4.1F);
        float nod = glance((age + seed + 26.0F) / 43.0F, 43.0F, 0.15F, 2.9F);
        follow(this.head, HEAD_PIVOT, lean, twist, roll, drop - crouch - 0.5F * gape + 0.8F * lunge + 0.5F * land,
                surge - 1.5F * lunge - air + 0.8F * gape + hurt);
        this.head.xRot = 0.8F * headPitch * Mth.DEG_TO_RAD + 0.4F * lean + 0.04F * Mth.sin(p * 2.0F - 0.7F) * gait
                + nod * calm - 0.2F * gape + 0.25F * lunge - 0.1F * crouch - 0.15F * air - 0.3F * hurt + 0.15F * land
                + 0.2F * spasm;
        this.head.yRot = 0.9F * netHeadYaw * Mth.DEG_TO_RAD + 0.3F * twist + turn * calm * (1.0F - 0.6F * agg)
                + 0.2F * Mth.sin(age * 2.2F + 1.0F) * shake + 0.03F * Mth.sin(age * 3.7F) * agg;
        this.head.zRot = 0.3F * roll + tilt * calm + 0.35F * Mth.sin(age * 2.2F) * shake + 0.15F * Mth.sin(age * 2.6F) * hurt;

        // maw: -1 = shut, 0 = code pose (already open), 1 = gaping
        float jaw0 = 0.1F * breath + agg * (1.0F - busy) * (0.45F * Mth.sin(age * 1.4F) - 0.2F)
                + crouch * (0.5F + 0.1F * Mth.sin(age * 3.0F)) + 0.9F * air + 0.9F * gape + 0.6F * hurt - 0.5F * land
                + 0.8F * dead;
        float jaw = Mth.clamp(jaw0 * (1.0F - snap) - snap, -1.0F, 1.0F);
        float dt = 0.48F * Math.min(jaw, 0.0F) + 0.3F * Math.max(jaw, 0.0F);
        float db = 0.48F * Math.min(jaw, 0.0F) + 0.45F * Math.max(jaw, 0.0F);
        this.topJaw.xRot = -0.48F - dt;
        this.topTeeth.xRot = -0.48F - dt;
        this.bottomJaw.xRot = 0.48F + db;
        this.bottomTeeth.xRot = 0.48F + db;
        // flesh strands between the jaws: turn with the lower jaw, stretch with the opening
        for (int i = 0; i < 2; i++) {
            jawTurn(this.cheeks[i], CHEEK_OFFSETS[i], db);
            this.cheeks[i].xRot = db - 0.5F * (dt + db);
            this.cheeks[i].yScale = Math.max(1.0F + 0.9F * (dt + db), 0.3F);
        }

        // tongue: lies on the lower jaw, darts out and back, chain of three segments (pitch down +, yaw)
        float lickU = (age + seed * 0.7F) / LICK_PERIOD;
        float lickT = Mth.frac(lickU) * LICK_PERIOD;
        float lick = (lickT < LICK_LENGTH ? Mth.sin((float)Math.PI * lickT / LICK_LENGTH) : 0.0F) * (1.0F - agg) * (1.0F - busy);
        float flick = lick * Math.abs(Mth.sin(lickT * (float)Math.PI / (LICK_LENGTH / 2.0F)));
        float dartT = Mth.frac((age + seed * 0.3F) / DART_PERIOD) * DART_PERIOD;
        float dart = (dartT < DART_LENGTH ? Mth.sin((float)Math.PI * dartT / DART_LENGTH) : 0.0F) * agg * (1.0F - busy);
        float out = Mth.clamp(flick + dart + lash + 0.7F * air + 0.5F * hurt + 0.8F * dead, 0.0F, 1.0F);
        float stretch = 0.95F + 0.3F * out - 0.15F * crouch;
        float slide = -0.8F + 3.0F * out - 1.5F * crouch;
        float wave = 0.14F * agg + 0.15F * hurt + 0.1F * air + 0.04F * crouch;
        jawTurn(this.tongue, TONGUE_OFFSET, db);
        this.tongue.z -= slide;
        float pitch = 0.0F;
        float yaw = 0.0F;
        float prevStretch = 1.0F;
        for (int i = 0; i < 3; i++) {
            ModelPart segment = this.tongueSegments[i];
            float k = i == 0 ? 1.0F + 0.5F * (stretch - 1.0F) : stretch;
            float[] off = TONGUE_SEGMENT_OFFSETS[i];
            if (i == 0) {
                segment.x = off[0];
                segment.y = off[1];
                segment.z = off[2];
            } else {
                // starts at the end of the previous segment
                ModelPart prev = this.tongueSegments[i - 1];
                float[] prevOff = TONGUE_SEGMENT_OFFSETS[i - 1];
                float dx = off[0] - prevOff[0];
                float dy = off[1] - prevOff[1];
                float dz = off[2] - prevOff[2];
                float y = prevStretch * (dy * Mth.cos(pitch) - dz * Mth.sin(pitch));
                float z = prevStretch * (dy * Mth.sin(pitch) + dz * Mth.cos(pitch));
                segment.x = prev.x + prevStretch * dx * Mth.cos(yaw) + z * Mth.sin(yaw);
                segment.y = prev.y + y;
                segment.z = prev.z - prevStretch * dx * Mth.sin(yaw) + z * Mth.cos(yaw);
            }
            pitch += 0.08F * Mth.sin(age * 0.12F - i) + wave * Mth.sin(age * 0.6F - i)
                    + 0.05F * gait * Mth.sin(p * 2.0F - 1.2F - 0.6F * i) - (0.15F + 0.1F * i) * flick - 0.12F * lash
                    - 0.1F * air + 0.2F * dead + 0.1F * spasm;
            if (i == 0) {
                pitch -= 0.5F * Math.max(db, 0.0F) + 0.15F * agg;
            }
            yaw += 1.2F * (0.08F * Mth.sin(age * 0.1F + 1.3F - 1.1F * i) + wave * Mth.sin(age * 0.48F + 1.3F - 1.1F * i))
                    - 0.12F * gait * Mth.sin(p - 1.0F - 0.8F * i) - 0.5F * twist;
            float[] rot = TONGUE_SEGMENT_ROTATIONS[i];
            segment.xRot = rot[0] + pitch;
            segment.yRot = rot[1] + yaw;
            segment.zScale = k;
            prevStretch = k;
        }

        // arms (right, left): the forearm bends at the elbow (sticks out to the side). Shoulder and elbow angle come from
        // a two-joint solution for a hand path: the hand slides back on the ground (the elbow folds, the hand comes in
        // under the body), then lifts and reaches forward (the elbow opens, the arm swings out); claw in the attack
        // (alternating): the elbow cocks with the raise and snaps open with the strike
        ModelPart[] arms = {this.right_arm, this.left_arm};
        int clawSide = entity.getClawSide();
        for (int i = 0; i < 2; i++) {
            float side = i == 0 ? -1.0F : 1.0F;
            float q = p + (i == 0 ? 0.0F : (float)Math.PI);
            float lift = Mth.square(Math.max(-Mth.sin(q), 0.0F)) * gait;
            float claw = Mth.clamp(clawSide * side, 0.0F, 1.0F);
            ModelPart arm = arms[i];
            follow(arm, ARM_PIVOTS[i], lean, twist, roll, 0.3F * drop + 0.6F * land - 0.5F * gait, surge);
            arm.xRot = 0.3F * lean + gait * (0.038F - 0.231F * Mth.cos(q) + 0.108F * Mth.sin(q) + 0.07F * Mth.cos(2.0F * q))
                    + air * (-1.0F + 0.5F * arc) + 0.25F * hurt - 0.2F * lunge + claw * (-1.1F * raise - 0.25F * strike) + 0.3F * spasm * side;
            arm.yRot = twist - side * 0.12F * air;
            arm.zRot = roll - side * (0.35F * lift + 0.4F * crouch + 0.35F * land + 0.3F * air
                    + claw * (0.45F * raise - 0.1F * strike) + 0.15F * hurt + 0.02F * breath);
            float elbow = gait * (0.227F - 0.323F * Mth.cos(q) - 0.245F * Mth.sin(q) - 0.172F * Mth.cos(2.0F * q)
                    - 0.013F * Mth.sin(2.0F * q))
                    + 0.5F * crouch + 0.4F * land + claw * (0.7F * raise - 0.4F * strike) - 0.3F * air + 0.3F * hurt
                    + 0.03F * breath + 0.4F * spasm * side;
            bendElbow(this.forearms[i], i, elbow);
        }
        // legs (right, left): the foot (back end of the shin) stays on the ground, the knee does the moving. Hip and
        // knee angle come from a two-joint solution for a foot path: rest = foot tucked a bit forward, walking = foot
        // slides back on the ground and comes forward lifted, the knee rises high while it does. Other states move the
        // foot by (fz px back, fl px up) with the linear map at rest. The hips sink with the body, the feet are lifted
        // by as much. Standing: now and then a leg shifts.
        ModelPart[] legs = {this.right_leg, this.left_leg};
        float still = (1.0F - agg) * (1.0F - busy) * (1.0F - spd);
        for (int i = 0; i < 2; i++) {
            float side = i == 0 ? -1.0F : 1.0F;
            float q = p + (i == 0 ? (float)Math.PI : 0.0F);
            float legLift = Mth.square(Math.max(-Mth.sin(q), 0.0F)) * gait;
            float shuffleT = Mth.frac((age + seed * 0.5F) / SHUFFLE_PERIODS[i]) * SHUFFLE_PERIODS[i];
            float shuffle = (shuffleT < SHUFFLE_LENGTH ? Mth.sin((float)Math.PI * shuffleT / SHUFFLE_LENGTH) : 0.0F) * still;
            float fz = -0.6F * shuffle - 1.2F * crouch - land + lunge - 0.4F * hurt;
            float fl = 1.5F * shuffle + (0.4F * Mth.square(Math.max(Mth.sin(age * 1.8F + q - p), 0.0F)) - 0.6F) * crouch + 1.2F * hurt
                    + 0.5F * drop * (1.0F - air);
            ModelPart leg = legs[i];
            follow(leg, LEG_PIVOTS[i], lean, twist, roll, 0.5F * drop, surge);
            leg.xRot = LEG_REST[0] + gait * (-0.1F - 0.754F * Mth.cos(q) + 0.106F * Mth.sin(q))
                    + LEG_PER_PX[0][0] * fz + LEG_PER_PX[1][0] * fl + air * (1.2F - 0.9F * arc) - 0.3F * spasm * side;
            leg.yRot = twist - side * (0.25F * legLift + 0.15F * shuffle + 0.3F * crouch - 0.2F * air - 0.25F * land);
            leg.zRot = roll;
            float knee = LEG_REST[1] + gait * (0.057F + 0.397F * Mth.cos(q) - 0.134F * Mth.sin(q) - 0.086F * Mth.cos(2.0F * q)
                    - 0.031F * Mth.sin(2.0F * q)) + LEG_PER_PX[0][1] * fz + LEG_PER_PX[1][1] * fl + air * (-1.1F + 0.8F * arc)
                    + 0.4F * spasm * side;
            bendKnee(this.shins[i], i, knee);
        }
    }

    /** Places a top-level part as if it hung on the torso: turned by lean (x), twist (y), roll (z) around BODY. */
    private static void follow(ModelPart part, float[] pivot, float lean, float twist, float roll, float dropY, float shiftZ) {
        float dx = pivot[0] - BODY[0];
        float dy = pivot[1] - BODY[1];
        float dz = pivot[2] - BODY[2];
        float y1 = dy * Mth.cos(lean) - dz * Mth.sin(lean);
        float z1 = dy * Mth.sin(lean) + dz * Mth.cos(lean);
        float x2 = dx * Mth.cos(twist) + z1 * Mth.sin(twist);
        float z2 = -dx * Mth.sin(twist) + z1 * Mth.cos(twist);
        part.x = BODY[0] + x2 * Mth.cos(roll) - y1 * Mth.sin(roll);
        part.y = BODY[1] + x2 * Mth.sin(roll) + y1 * Mth.cos(roll) + dropY;
        part.z = BODY[2] + z2 + shiftZ;
    }

    /** Turns forearm i by angle (+ = fold) around its own y axis through the elbow: offset moves by R (H - Ry H). */
    private static void bendElbow(ModelPart forearm, int i, float angle) {
        float mirror = i == 0 ? -1.0F : 1.0F;
        float hx = mirror * ELBOW_X * (1.0F - Mth.cos(angle)) - mirror * ELBOW_Z * Mth.sin(angle);
        float hz = ELBOW_X * Mth.sin(angle) + ELBOW_Z * (1.0F - Mth.cos(angle));
        float[][] axes = FOREARM_AXES[i];
        forearm.x = FOREARM_OFFSET[0] + axes[0][0] * hx + axes[1][0] * hz;
        forearm.y = FOREARM_OFFSET[1] + axes[0][1] * hx + axes[1][1] * hz;
        forearm.z = FOREARM_OFFSET[2] + axes[0][2] * hx + axes[1][2] * hz;
        float[] rot = FOREARM_ROTATIONS[i];
        forearm.xRot = rot[0] + angle * (ELBOW_EULER[0][0] + angle * (ELBOW_EULER[0][1] + angle * ELBOW_EULER[0][2]));
        forearm.yRot = rot[1] + mirror * angle * (ELBOW_EULER[1][0] + angle * (ELBOW_EULER[1][1] + angle * ELBOW_EULER[1][2]));
        forearm.zRot = rot[2] + mirror * angle * (ELBOW_EULER[2][0] + angle * (ELBOW_EULER[2][1] + angle * ELBOW_EULER[2][2]));
    }

    /** Turns shin i by angle around its own x axis through the knee: offset moves by R (K - Rx(angle) K). */
    private static void bendKnee(ModelPart shin, int i, float angle) {
        float hy = KNEE_Y - KNEE_Y * Mth.cos(angle) + KNEE_Z * Mth.sin(angle);
        float hz = KNEE_Z - KNEE_Y * Mth.sin(angle) - KNEE_Z * Mth.cos(angle);
        float[] off = SHIN_OFFSETS[i];
        float[][] axes = SHIN_AXES[i];
        shin.x = off[0] + axes[0][0] * hy + axes[1][0] * hz;
        shin.y = off[1] + axes[0][1] * hy + axes[1][1] * hz;
        shin.z = off[2] + axes[0][2] * hy + axes[1][2] * hz;
        shin.xRot = SHIN_ROTATIONS[i][0] + angle;
    }

    /** A part of the head (offset off) turns by angle around the jaw hinge. */
    private static void jawTurn(ModelPart part, float[] off, float angle) {
        float dy = off[1] - HINGE_Y;
        float dz = off[2] - HINGE_Z;
        part.xRot = angle;
        part.y = HINGE_Y + dy * Mth.cos(angle) - dz * Mth.sin(angle);
        part.z = HINGE_Z + dy * Mth.sin(angle) + dz * Mth.cos(angle);
    }

    /** New pseudo-random target amp * sin(k * 7.31 + salt) every period ticks (k = floor(u)), reached in 1.5 ticks. */
    private static float glance(float u, float period, float amp, float salt) {
        float k = Mth.floor(u);
        float prev = Mth.sin((k - 1.0F) * 7.31F + salt);
        float cur = Mth.sin(k * 7.31F + salt);
        return amp * (prev + (cur - prev) * smooth((u - k) * period / 1.5F));
    }

    private static float smooth(float x) {
        float c = Mth.clamp(x, 0.0F, 1.0F);
        return c * c * (3.0F - 2.0F * c);
    }
}
