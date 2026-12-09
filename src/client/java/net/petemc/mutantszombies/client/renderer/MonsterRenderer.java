package net.petemc.mutantszombies.client.renderer;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Pose;
import net.petemc.mutantszombies.MutantsZombies;
import net.petemc.mutantszombies.client.state.MonsterRenderState;
import net.petemc.mutantszombies.entity.SlammingMonster;
import org.jetbrains.annotations.Nullable;

/** Renderer of our mobs: one texture, optional glowing eyes, fills what the code models read into the render state. */
public abstract class MonsterRenderer<T extends SlammingMonster, S extends MonsterRenderState, M extends EntityModel<? super S>>
        extends MobRenderer<T, S, M> {
    private final Identifier texture;

    /**
     * @param texture file name below textures/entities/ without .png
     * @param eyes    file name of the glowing eyes texture, or null
     */
    protected MonsterRenderer(EntityRendererProvider.Context context, M model, float shadowRadius, String texture, @Nullable String eyes) {
        super(context, model, shadowRadius);
        this.texture = entityTexture(texture);
        if (eyes != null) {
            this.addLayer(new EmissiveLayer<>(this, entityTexture(eyes)));
        }
    }

    private static Identifier entityTexture(String name) {
        return Identifier.fromNamespaceAndPath(MutantsZombies.MOD_ID, "textures/entities/" + name + ".png");
    }

    @Override
    public Identifier getTextureLocation(S state) {
        return this.texture;
    }

    @Override
    public void extractRenderState(T entity, S state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.partialTick = partialTick;
        state.id = entity.getId();
        state.hurtTime = entity.hurtTime;
        state.aggressive = entity.isAggressive();
        state.crouching = entity.getPose() == Pose.CROUCHING;
        state.sprinting = entity.isSprinting();
        state.attackAnimationTick = entity.getAttackAnimationTick();
        state.attackProgress = entity.getAttackProgress(partialTick);
    }
}
