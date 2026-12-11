package net.petemc.mutantszombies.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.sensing.VillagerHostilesSensor;
import net.petemc.mutantszombies.entity.VillagerFear;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Villagers panic and run from our mobs. Vanilla only knows the entity types of its own fixed map
 * (ACCEPTABLE_DISTANCE_FROM_HOSTILES: zombie 8, ravager 12, ...), there is no tag or event for it.
 */
@Mixin(VillagerHostilesSensor.class)
public abstract class VillagerHostilesSensorMixin {
    @Inject(method = "isHostile", at = @At("HEAD"), cancellable = true)
    private void mutantszombies$isHostile(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        if (VillagerFear.fleeDistance(entity) > 0.0F) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "isClose", at = @At("HEAD"), cancellable = true)
    private void mutantszombies$isClose(LivingEntity villager, LivingEntity hostile, CallbackInfoReturnable<Boolean> cir) {
        float distance = VillagerFear.fleeDistance(hostile);
        if (distance > 0.0F) {
            cir.setReturnValue(hostile.distanceToSqr(villager) <= distance * distance);
        }
    }
}
