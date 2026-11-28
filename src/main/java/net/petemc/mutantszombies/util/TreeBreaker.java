package net.petemc.mutantszombies.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.ForgeEventFactory;

/**
 * Shared "break logs and leaves around the mob" logic of Spitter, Zombie Brute and Mutant Brute.
 * Blocks are matched by name ("leaves" / "log"), reinforced SecurityCraft blocks are skipped.
 */
public final class TreeBreaker {

    private TreeBreaker() {
    }

    /**
     * Breaks all logs and leaves in a box around the mob, from its feet up to {@code height} blocks above.
     * Does nothing on the client or if mob griefing is disabled (gamerule / Forge event).
     */
    public static void breakLogsAndLeavesAround(Mob mob, int horizontalRadius, int height) {
        Level level = mob.level();
        if (level.isClientSide() || !ForgeEventFactory.getMobGriefingEvent(level, mob)) {
            return;
        }
        BlockPos feet = mob.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(
                feet.offset(-horizontalRadius, 0, -horizontalRadius),
                feet.offset(horizontalRadius, height, horizontalRadius))) {
            String blockName = level.getBlockState(pos).getBlock().toString();
            if (blockName.contains("securitycraft") && blockName.contains("reinforced")) {
                continue;
            }
            if (blockName.contains("leaves")) {
                level.destroyBlock(pos, false, mob);
            } else if (blockName.contains("log")) {
                level.destroyBlock(pos, true, mob);
            }
        }
    }
}
