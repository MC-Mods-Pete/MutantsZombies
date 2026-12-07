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
import net.petemc.mutantszombies.entity.SpitterEntity;
import org.jetbrains.annotations.NotNull;

public class SpitterModel<T extends SpitterEntity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(MutantsZombies.MOD_ID, "spitter"), "main");
    public final ModelPart head2;
    public final ModelPart head3;
    public final ModelPart head4;
    public final ModelPart head5;
    public final ModelPart head6;
    public final ModelPart head7;
    public final ModelPart head8;
    public final ModelPart torso;
    public final ModelPart right_arm;
    public final ModelPart left_arm;
    public final ModelPart left_leg;
    public final ModelPart right_leg;
    private final ModelPart[] heads;
    private final ModelPart[] jaws;

    /** Code pivots of head2..head8 (createBodyLayer), they move outwards when the body swells. */
    private static final float[][] HEAD_PIVOTS = {{-13.0F, 7.0F, -8.0F}, {-1.0F, 3.0F, -10.0F}, {0.0F, -6.0F, 4.0F},
            {12.0F, 10.0F, -6.0F}, {12.0F, 5.0F, 10.0F}, {-10.0F, -4.0F, 11.0F}, {-8.0F, 11.0F, 8.0F}};
    private static final float[][] ARM_PIVOTS = {{-13.0F, -5.0F, 5.0F}, {11.0F, -4.4F, 7.6F}};
    private static final float TORSO_Y = 5.0F;
    /**
     * Lower jaws of head2..head8 (createBodyLayer): offset x/y/z, rotation x/y/z, then either hinge y/z in the jaw's
     * own frame and the opening sign (turn around the back edge), or NaN and a drop direction x/y/z (head6, head8:
     * their hinge would be the jaw's own z axis, so they drop away from the skull), last how wide it opens at the spit.
     * Same values as the EMF animation (notes repo, mkjem.py SP_JAWS).
     */
    private static final float[][] JAWS = {
            {13.0F, 18.0F, 10.0F, 2.9626F, -0.6423F, 2.937F, -22.6056F, 7.8459F, -1.0F, 0.7F},
            {1.0F, 22.0F, 12.0F, 3.009F, 0.1129F, -3.1296F, -24.2196F, 5.3173F, -1.0F, 0.8F},
            {0.0F, 31.0F, -2.0F, -2.7053F, 0.0F, 3.1416F, -31.2629F, 7.759F, -1.0F, 1.0F},
            {-12.0F, 15.0F, 8.0F, 2.7981F, 1.0556F, 2.8826F, -17.0446F, 9.0093F, -1.0F, 0.7F},
            {-12.0F, 20.8288F, -11.9819F, 2.6734F, 0.9556F, 2.8576F, Float.NaN, -0.104F, 0.96F, 0.26F, 0.6F},
            {10.0F, 29.0F, -9.0F, -2.0567F, 0.2751F, 2.4914F, -14.8139F, 21.5135F, 1.0F, 0.6F},
            {8.0F, 14.0F, -6.0F, -0.9395F, 1.1447F, -1.2238F, Float.NaN, 0.305F, 0.892F, -0.334F, 0.6F}};

    public SpitterModel(ModelPart root) {
        this.head2 = root.getChild("head2");
        this.head3 = root.getChild("head3");
        this.head4 = root.getChild("head4");
        this.head5 = root.getChild("head5");
        this.head6 = root.getChild("head6");
        this.head7 = root.getChild("head7");
        this.head8 = root.getChild("head8");
        this.torso = root.getChild("torso");
        this.right_arm = root.getChild("right_arm");
        this.left_arm = root.getChild("left_arm");
        this.left_leg = root.getChild("left_leg");
        this.right_leg = root.getChild("right_leg");
        this.heads = new ModelPart[]{this.head2, this.head3, this.head4, this.head5, this.head6, this.head7, this.head8};
        this.jaws = new ModelPart[]{this.head2.getChild("cube_r1"), this.head3.getChild("cube_r3"),
                this.head4.getChild("cube_r6"), this.head5.getChild("cube_r7"), this.head6.getChild("cube_r10"),
                this.head7.getChild("cube_r11"), this.head8.getChild("cube_r13")};
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition head2 = partdefinition.addOrReplaceChild("head2", CubeListBuilder.create(), PartPose.offset(-13.0F, 7.0F, -8.0F));
        head2.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(32, 109).addBox(-4.3511F, -22.6056F, 7.8459F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(13.0F, 18.0F, 10.0F, 2.9626F, -0.6423F, 2.937F));
        head2.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(96, 95).addBox(-1.8795F, -16.2629F, 19.5477F, 8.0F, 6.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(13.0F, 18.0F, 10.0F, -2.6477F, -0.4703F, 2.9023F));
        PartDefinition head3 = partdefinition.addOrReplaceChild("head3", CubeListBuilder.create(), PartPose.offset(-1.0F, 3.0F, -10.0F));
        head3.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(109, 6).addBox(-1.9556F, -24.2196F, 5.3173F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.0F, 22.0F, 12.0F, 3.009F, 0.1129F, -3.1296F));
        head3.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(32, 95).addBox(-0.943F, -20.2629F, 17.5242F, 8.0F, 6.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.0F, 22.0F, 12.0F, -2.702F, 0.1186F, -3.086F));
        PartDefinition head4 = partdefinition.addOrReplaceChild("head4", CubeListBuilder.create(), PartPose.offset(0.0F, -6.0F, 4.0F));
        head4.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(84, 81).addBox(-4.0F, -36.0006F, 11.6916F, 8.0F, 6.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 31.0F, -2.0F, -2.5744F, 0.0F, 3.1416F));
        head4.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(0, 109).addBox(-4.0F, -31.2629F, 7.759F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 31.0F, -2.0F, -2.7053F, 0.0F, 3.1416F));
        PartDefinition head5 = partdefinition.addOrReplaceChild("head5", CubeListBuilder.create(), PartPose.offset(12.0F, 10.0F, -6.0F));
        head5.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(104, 64).addBox(-4.4237F, -17.0446F, 9.0093F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-12.0F, 15.0F, 8.0F, 2.7981F, 1.0556F, 2.8826F));
        head5.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(64, 95).addBox(-4.4237F, -22.1988F, 11.24F, 8.0F, 6.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-12.0F, 15.0F, 8.0F, 2.8854F, 1.0556F, 2.8826F));
        PartDefinition head6 = partdefinition.addOrReplaceChild("head6", CubeListBuilder.create(), PartPose.offsetAndRotation(12.0F, 5.0F, 10.0F, -0.0436F, 0.0F, 0.0F));
        head6.addOrReplaceChild("cube_r9", CubeListBuilder.create().texOffs(0, 95).addBox(-24.9861F, -23.7525F, -6.1784F, 8.0F, 6.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-12.0F, 20.8288F, -11.9819F, 2.6202F, 0.9349F, 2.792F));
        head6.addOrReplaceChild("cube_r10", CubeListBuilder.create().texOffs(104, 23).addBox(-23.5859F, -17.906F, -6.1784F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-12.0F, 20.8288F, -11.9819F, 2.6734F, 0.9556F, 2.8576F));
        PartDefinition head7 = partdefinition.addOrReplaceChild("head7", CubeListBuilder.create(), PartPose.offset(-10.0F, -4.0F, 11.0F));
        head7.addOrReplaceChild("cube_r11", CubeListBuilder.create().texOffs(0, 15).addBox(-14.6813F, -21.8139F, 19.5135F, 8.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(10.0F, 29.0F, -9.0F, -2.0567F, 0.2751F, 2.4914F));
        head7.addOrReplaceChild("cube_r12", CubeListBuilder.create().texOffs(108, 75).addBox(-14.6813F, -28.7175F, 14.6915F, 8.0F, 8.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(10.0F, 29.0F, -9.0F, -2.3622F, 0.2751F, 2.4914F));
        PartDefinition head8 = partdefinition.addOrReplaceChild("head8", CubeListBuilder.create(), PartPose.offset(-8.0F, 11.0F, 8.0F));
        head8.addOrReplaceChild("cube_r13", CubeListBuilder.create().texOffs(101, 54).addBox(-8.9696F, -17.4786F, -6.9687F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(8.0F, 14.0F, -6.0F, -0.9395F, 1.1447F, -1.2238F));
        head8.addOrReplaceChild("cube_r14", CubeListBuilder.create().texOffs(80, 0).addBox(-16.9424F, -19.5751F, -6.9687F, 8.0F, 6.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(8.0F, 14.0F, -6.0F, 0.3258F, 1.3104F, 0.0959F));
        PartDefinition torso = partdefinition.addOrReplaceChild("torso", CubeListBuilder.create(), PartPose.offset(0.0F, 5.0F, 0.0F));
        torso.addOrReplaceChild("cube_r15", CubeListBuilder.create().texOffs(0, 40).addBox(-13.0F, -13.0637F, -10.3502F, 26.0F, 5.0F, 23.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 20.0F, 2.0F, 3.1067F, 0.0F, 3.1416F));
        torso.addOrReplaceChild("cube_r16", CubeListBuilder.create().texOffs(0, 0).addBox(-14.0F, -25.9429F, -8.6927F, 28.0F, 16.0F, 24.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 20.0F, 2.0F, -3.0543F, 0.0F, 3.1416F));
        torso.addOrReplaceChild("cube_r17", CubeListBuilder.create().texOffs(0, 68).addBox(-11.0F, -31.9982F, -3.8529F, 23.0F, 8.0F, 19.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 20.0F, 2.0F, -2.9234F, 0.0F, 3.1416F));
        PartDefinition right_arm = partdefinition.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offsetAndRotation(-13.0F, -5.0F, 5.0F, 0.1309F, -0.2182F, 0.0F));
        right_arm.addOrReplaceChild("cube_r18", CubeListBuilder.create().texOffs(75, 40).addBox(-7.376F, -33.7922F, -7.9359F, 15.8F, 6.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(10.916F, 28.4299F, -11.9257F, -2.9136F, 0.1298F, 2.6329F));
        right_arm.addOrReplaceChild("cube_r19", CubeListBuilder.create().texOffs(75, 53).addBox(-10.5294F, -32.7949F, -5.3264F, 11.8F, 4.0F, 4.9F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(10.916F, 28.4299F, -11.9257F, -2.9876F, 0.4358F, 2.1879F));
        PartDefinition left_arm = partdefinition.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offsetAndRotation(11.0F, -4.4F, 7.6F, -0.0089F, 0.1742F, -0.0498F));
        left_arm.addOrReplaceChild("cube_r20", CubeListBuilder.create().texOffs(65, 68).addBox(-7.6672F, -32.9383F, -7.8704F, 15.8F, 6.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.2277F, 29.5507F, -10.7158F, -2.948F, -0.0923F, -2.7777F));
        left_arm.addOrReplaceChild("cube_r21", CubeListBuilder.create().texOffs(80, 14).addBox(-1.0144F, -31.6881F, -5.2025F, 11.8F, 4.0F, 4.9F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.2277F, 29.5507F, -10.7158F, -3.0035F, -0.3873F, -2.3301F));
        PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(10.0F, 16.0F, 0.0F));
        left_leg.addOrReplaceChild("cube_r22", CubeListBuilder.create().texOffs(0, 0).addBox(-12.0F, -10.0F, -1.0F, 5.0F, 9.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-10.0F, 9.0F, 2.0F, -3.1416F, 0.0F, 3.1416F));
        PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-10.0F, 16.0F, 0.0F));
        right_leg.addOrReplaceChild("cube_r23", CubeListBuilder.create().texOffs(0, 40).addBox(7.0F, -10.0F, -1.0F, 5.0F, 9.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(10.0F, 9.0F, 2.0F, -3.1416F, 0.0F, 3.1416F));
        return LayerDefinition.create(meshdefinition, 256, 256);
    }

    public void renderToBuffer(@NotNull PoseStack poseStack, @NotNull VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.head2.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        this.head3.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        this.head4.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        this.head5.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        this.head6.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        this.head7.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        this.head8.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        this.torso.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        this.right_arm.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        this.left_arm.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        this.left_leg.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        this.right_leg.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }

    /**
     * Glance of a side head: a new pseudo-random target amp * sin(k * 7.31 + salt) every period ticks, reached with a
     * smoothstep within 4 ticks. Stateless, same as the EMF animation (mkjem.py sp_glance).
     */
    private static float glance(float u, float period, float amp, float salt) {
        float k = Mth.floor(u);
        float prev = Mth.sin((k - 1.0F) * 7.31F + salt);
        float cur = Mth.sin(k * 7.31F + salt);
        return amp * (prev + (cur - prev) * smooth((u - k) * period / 4.0F));
    }

    private static float smooth(float x) {
        float c = Mth.clamp(x, 0.0F, 1.0F);
        return c * c * (3.0F - 2.0F * c);
    }

    /**
     * Opens a jaw by m: around its back edge (hinge, offset moved by R(rest) (H - Rx(a) H) so the hinge stays,
     * ModelPart turns x, then y, then z) or by dropping it away from the skull.
     */
    private static void openJaw(ModelPart jaw, float[] j, float m) {
        if (Float.isNaN(j[6])) {
            jaw.x = j[0] + 2.5F * j[7] * m;
            jaw.y = j[1] + 2.5F * j[8] * m;
            jaw.z = j[2] + 2.5F * j[9] * m;
            return;
        }
        float angle = j[8] * m;
        float hy = j[6];
        float hz = j[7];
        float dy = hy - (hy * Mth.cos(angle) - hz * Mth.sin(angle));
        float dz = hz - (hy * Mth.sin(angle) + hz * Mth.cos(angle));
        float cx = Mth.cos(j[3]), sx = Mth.sin(j[3]), cy = Mth.cos(j[4]), sy = Mth.sin(j[4]);
        float cz = Mth.cos(j[5]), sz = Mth.sin(j[5]);
        jaw.x = j[0] + (cz * sy * sx - sz * cx) * dy + (cz * sy * cx + sz * sx) * dz;
        jaw.y = j[1] + (sz * sy * sx + cz * cx) * dy + (sz * sy * cx - cz * sx) * dz;
        jaw.z = j[2] + cy * sx * dy + cy * cx * dz;
        jaw.xRot = j[3] + angle;
    }

    /**
     * Without EMF (the built-in animation pack has a fuller version): the heads jiggle and look, every head opens and
     * closes its jaw (breathing, gurgling when chasing), loose arms and short steps. Spit (SpitterEntity wind-up): the
     * body and heads swell, arms out, all mouths open; then the mouths gape wide and the arms fling back. Melee
     * (SpitterEntity.ATTACK_ANIMATION_TICKS): both arms go up over the heads (ticks 0-7), come down in front in one
     * stroke (7-11, they pass the front at about 9.2, the damage comes at 10), then sink back (12-20).
     */
    public void setupAnim(@NotNull T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        float walk = Math.min(limbSwingAmount, 1.0F);
        float spit = entity.getSpitAge(ageInTicks) / 10.0F;
        // swells during the wind-up, shrinks back within 5 ticks after the spit
        float wind = entity.isCrouching() ? smooth(entity.getWindupAge(ageInTicks) / 8.0F) : 1.0F - smooth(spit * 2.0F);
        float puke = spit >= 0.0F && spit < 1.0F ? smooth(spit / 0.25F) * (1.0F - smooth((spit - 0.45F) / 0.55F)) : 0.0F;
        float up = 0.0F;
        float down = 0.0F;
        float attack = 0.0F;
        int ticksLeft = entity.getAttackAnimationTick();
        if (ticksLeft > 0) {
            float t = SpitterEntity.ATTACK_ANIMATION_TICKS - (ticksLeft - (ageInTicks - entity.tickCount));
            attack = smooth(t / 1.5F) * (1.0F - smooth((t - 12.0F) / 8.0F));
            up = smooth(t / 7.0F) * attack;
            down = smooth((t - 7.0F) / 4.0F) * attack;
        }
        float hurt = entity.hurtTime > 0 ? Mth.sin((float)Math.PI * (1.0F - entity.hurtTime / 10.0F)) : 0.0F;
        float agg = entity.isAggressive() ? 1.0F : 0.0F;
        float busy = Mth.clamp(wind + puke + attack, 0.0F, 1.0F);
        float breath = Mth.sin(ageInTicks * 0.08F);
        float swell = 1.0F + 0.025F * breath + 0.12F * wind - 0.05F * puke;
        float swellY = 1.0F + 0.015F * breath + 0.06F * wind - 0.08F * puke;
        this.torso.xScale = swell;
        this.torso.zScale = swell;
        this.torso.yScale = swellY;
        float yaw = netHeadYaw * Mth.DEG_TO_RAD;
        // the side heads glance around on their own, offset per mob
        float seed = Mth.frac(entity.getId() * 0.618034F) * 200.0F;
        float pitch = headPitch * Mth.DEG_TO_RAD * 0.4F;
        for (int i = 0; i < 7; i++) {
            ModelPart head = this.heads[i];
            float[] p = HEAD_PIVOTS[i];
            float phase = 1.7F * i;
            head.x = p[0] + p[0] * (swell - 1.0F);
            head.y = p[1] + (p[1] - TORSO_Y) * (swellY - 1.0F);
            head.z = p[2] + p[2] * (swell - 1.0F);
            float lookY;
            float lookX = 0.0F;
            if (i == 2) {
                // main head (head4 on top) looks where the mob looks, it spits: rears back, snaps forward
                lookY = 0.8F * yaw * (1.0F - 0.4F * busy);
                lookX = -0.3F * wind + 0.35F * puke;
            } else {
                float period = 17.0F + 6.0F * i;
                float u = (ageInTicks + seed + 11.0F * i) / period;
                float own = 1.0F - 0.7F * busy;
                lookY = 0.2F * yaw + (glance(u, period, 0.5F, 2.1F * i) + 0.08F * Mth.sin(ageInTicks * 0.05F + phase)) * own;
                lookX = glance(u, period, 0.25F, 5.3F + 1.3F * i) * own;
            }
            head.yRot = lookY;
            head.xRot = pitch + lookX + 0.07F * Mth.sin(limbSwing * 2.0F - 0.8F + phase) * walk
                    + 0.03F * Mth.sin(ageInTicks * 0.07F + phase) + 0.05F * Mth.sin(ageInTicks * 2.2F + phase) * wind;
            head.zRot = 0.05F * Mth.sin(limbSwing - 0.6F + phase) * walk + 0.04F * Mth.sin(ageInTicks * 1.9F + phase) * wind;
            float scale = 1.0F + 0.08F * wind + 0.04F * puke;
            head.xScale = scale;
            head.yScale = scale;
            head.zScale = scale;
            float mouth = 0.08F * (0.5F + 0.5F * Mth.sin(ageInTicks * 0.08F + phase))
                    + 0.3F * agg * Math.max(Mth.sin(ageInTicks * 0.5F + 1.3F * phase), 0.0F) * (1.0F - busy)
                    + wind * (0.3F + 0.08F * Mth.sin(ageInTicks * 1.6F + phase))
                    + JAWS[i][JAWS[i].length - 1] * 0.55F * puke + 0.25F * up + 0.2F * down + 0.45F * hurt;
            openJaw(this.jaws[i], JAWS[i], Math.max(mouth, 0.0F));
        }
        float swing = Mth.cos(limbSwing * 0.6662F) * 0.5F * walk * (1.0F - busy);
        float arms = 0.04F * breath - 0.3F * wind + 0.45F * puke - 2.4F * up + 1.5F * down - 0.25F * hurt;
        float out = 0.35F * wind + 0.2F * puke + 0.3F * up - 0.45F * down + 0.03F * breath + 0.05F * Mth.sin(limbSwing) * walk;
        this.right_arm.xRot = -swing + arms;
        this.left_arm.xRot = swing + arms;
        this.right_arm.zRot = out;
        this.left_arm.zRot = -0.0498F - out;
        ModelPart[] armParts = {this.right_arm, this.left_arm};
        for (int i = 0; i < 2; i++) {
            float[] p = ARM_PIVOTS[i];
            armParts[i].x = p[0] + p[0] * (swell - 1.0F);
            armParts[i].y = p[1] + (p[1] - TORSO_Y) * (swellY - 1.0F);
            armParts[i].z = p[2] + p[2] * (swell - 1.0F);
        }
        float step = Mth.cos(limbSwing) * 0.7F * walk * (1.0F - busy);
        this.right_leg.xRot = step;
        this.left_leg.xRot = -step;
        this.right_leg.zRot = 0.08F * wind;
        this.left_leg.zRot = -0.08F * wind;
    }
}
