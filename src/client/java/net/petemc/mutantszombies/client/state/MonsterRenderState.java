package net.petemc.mutantszombies.client.state;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** What the code models of our mobs read from the entity (filled in {@code MonsterRenderer#extractRenderState}). */
public class MonsterRenderState extends LivingEntityRenderState {
    /** Entity id, gives each mob its own phase in idle animations. */
    public int id;
    /** Hurt animation ticks left (10 .. 0). */
    public float hurtTime;
    public boolean aggressive;
    /** Crouching pose: wind-up of a charge, pounce or spit (EMF is_sneaking). */
    public boolean crouching;
    public boolean sprinting;
    /** Ticks left of the attack animation, see {@code SlammingMonster#getAttackAnimationTick}. */
    public int attackAnimationTick;
    /** Progress of the attack animation (0 .. 1), -1 when not attacking. */
    public float attackProgress = -1.0F;
    /** Partial tick of this frame (NeoForge has it in every render state, vanilla does not). */
    public float partialTick;
}
