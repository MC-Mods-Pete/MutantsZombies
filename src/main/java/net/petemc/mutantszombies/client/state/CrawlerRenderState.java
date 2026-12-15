package net.petemc.mutantszombies.client.state;

import com.nyfaria.awcapi.client.IAdvancedClimberRenderState;
import net.minecraft.world.phys.Vec3;

/** Animation phases of the Crawler and the wall-climbing orientation from awcapi. */
public class CrawlerRenderState extends MonsterRenderState implements IAdvancedClimberRenderState {
    public float crouchAge;
    public float crouchEndAge;
    public float leapAge;
    public float landAge;
    public float attackAge;
    /** 1 or -1: the arm that claws. */
    public int clawSide = -1;

    private boolean climbing;
    private Vec3 normal = new Vec3(0, 1, 0);
    private Vec3 localX = new Vec3(1, 0, 0);
    private Vec3 localY = new Vec3(0, 1, 0);
    private Vec3 localZ = new Vec3(0, 0, 1);
    private float componentX, componentY, componentZ;
    private float yaw, pitch;
    private float attachmentOffsetX, attachmentOffsetY, attachmentOffsetZ;
    private float verticalOffset;

    @Override public boolean awca$isClimbing() { return this.climbing; }
    @Override public void awca$setClimbing(boolean climbing) { this.climbing = climbing; }
    @Override public Vec3 awca$getNormal() { return this.normal; }
    @Override public void awca$setNormal(Vec3 normal) { this.normal = normal; }
    @Override public Vec3 awca$getLocalX() { return this.localX; }
    @Override public void awca$setLocalX(Vec3 localX) { this.localX = localX; }
    @Override public Vec3 awca$getLocalY() { return this.localY; }
    @Override public void awca$setLocalY(Vec3 localY) { this.localY = localY; }
    @Override public Vec3 awca$getLocalZ() { return this.localZ; }
    @Override public void awca$setLocalZ(Vec3 localZ) { this.localZ = localZ; }
    @Override public float awca$getComponentX() { return this.componentX; }
    @Override public void awca$setComponentX(float componentX) { this.componentX = componentX; }
    @Override public float awca$getComponentY() { return this.componentY; }
    @Override public void awca$setComponentY(float componentY) { this.componentY = componentY; }
    @Override public float awca$getComponentZ() { return this.componentZ; }
    @Override public void awca$setComponentZ(float componentZ) { this.componentZ = componentZ; }
    @Override public float awca$getYaw() { return this.yaw; }
    @Override public void awca$setYaw(float yaw) { this.yaw = yaw; }
    @Override public float awca$getPitch() { return this.pitch; }
    @Override public void awca$setPitch(float pitch) { this.pitch = pitch; }
    @Override public float awca$getAttachmentOffsetX() { return this.attachmentOffsetX; }
    @Override public void awca$setAttachmentOffsetX(float offset) { this.attachmentOffsetX = offset; }
    @Override public float awca$getAttachmentOffsetY() { return this.attachmentOffsetY; }
    @Override public void awca$setAttachmentOffsetY(float offset) { this.attachmentOffsetY = offset; }
    @Override public float awca$getAttachmentOffsetZ() { return this.attachmentOffsetZ; }
    @Override public void awca$setAttachmentOffsetZ(float offset) { this.attachmentOffsetZ = offset; }
    @Override public float awca$getVerticalOffset() { return this.verticalOffset; }
    @Override public void awca$setVerticalOffset(float offset) { this.verticalOffset = offset; }
}
