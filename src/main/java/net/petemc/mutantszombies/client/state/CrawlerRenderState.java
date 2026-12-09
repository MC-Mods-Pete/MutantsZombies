package net.petemc.mutantszombies.client.state;

/** Animation phases of the Crawler. */
public class CrawlerRenderState extends MonsterRenderState {
    public float crouchAge;
    public float crouchEndAge;
    public float leapAge;
    public float landAge;
    public float attackAge;
    /** 1 or -1: the arm that claws. */
    public int clawSide = -1;

}
