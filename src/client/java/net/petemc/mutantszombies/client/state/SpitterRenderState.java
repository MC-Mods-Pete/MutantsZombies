package net.petemc.mutantszombies.client.state;

public class SpitterRenderState extends MonsterRenderState {
    /** Ticks since the last spit (the jaw snaps shut). */
    public float spitAge;
    /** Ticks since the wind-up of the spit started. */
    public float windupAge;
}
