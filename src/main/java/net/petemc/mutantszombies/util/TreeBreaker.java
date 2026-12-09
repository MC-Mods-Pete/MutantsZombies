package net.petemc.mutantszombies.util;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.gamerules.GameRules;

/**
 * Shared "break logs and leaves around the mob" logic of Spitter, Zombie Brute and Mutant Brute.
 * Blocks are matched by name ("leaves" / "log"), reinforced SecurityCraft blocks are skipped.
 */
public final class TreeBreaker {

    private TreeBreaker() {
    }

    /**
     * Breaks all logs and leaves in a box around the mob, from its feet up to {@code height} blocks above.
     * Does nothing on the client or if mob griefing is disabled (gamerule).
     */
    public static void breakLogsAndLeavesAround(Mob mob, int horizontalRadius, int height) {
        if (!(mob.level() instanceof ServerLevel level) || !level.getGameRules().get(GameRules.MOB_GRIEFING)) {
            return;
        }
        BlockPos feet = mob.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(
                feet.offset(-horizontalRadius, 0, -horizontalRadius),
                feet.offset(horizontalRadius, height, horizontalRadius))) {
            breakIfLogOrLeaves(level, pos, mob);
        }
    }

    /**
     * For a mob that runs into blocks (Zombie Brute charge): if every solid block in the box is a log or leaves (and
     * mob griefing is on), breaks them and returns true, so the mob can run on; returns false if anything else is in
     * the way (or griefing is off), nothing is broken then.
     */
    public static boolean breakThrough(Mob mob, AABB box) {
        if (!(mob.level() instanceof ServerLevel level) || !level.getGameRules().get(GameRules.MOB_GRIEFING)) {
            return false;
        }
        List<BlockPos> blocking = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(box.minX, box.minY, box.minZ),
                BlockPos.containing(box.maxX, box.maxY, box.maxZ))) {
            BlockState state = level.getBlockState(pos);
            if (state.getCollisionShape(level, pos).isEmpty()) {
                continue;
            }
            if (!isLogOrLeaves(state)) {
                return false;
            }
            blocking.add(pos.immutable());
        }
        for (BlockPos pos : blocking) {
            breakIfLogOrLeaves(level, pos, mob);
        }
        return !blocking.isEmpty();
    }

    private static boolean isLogOrLeaves(BlockState state) {
        String blockName = state.getBlock().toString();
        if (blockName.contains("securitycraft") && blockName.contains("reinforced")) {
            return false;
        }
        return blockName.contains("leaves") || blockName.contains("log");
    }

    private static void breakIfLogOrLeaves(Level level, BlockPos pos, Mob mob) {
        BlockState state = level.getBlockState(pos);
        if (!isLogOrLeaves(state)) {
            return;
        }
        // leaves drop nothing, logs drop themselves
        level.destroyBlock(pos, !state.getBlock().toString().contains("leaves"), mob);
    }
}
