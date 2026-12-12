package net.petemc.mutantszombies.mixin;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.level.Level;
import net.petemc.mutantszombies.entity.VillagerFear;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Wandering traders run from our mobs. Their own goals only name vanilla classes (Zombie, Evoker, ...); Forge and
 * NeoForge add ours on EntityJoinLevelEvent, Fabric has no such event, so the goals are added after registerGoals.
 * Extends the superclass of WanderingTrader to reach the protected goalSelector.
 */
@Mixin(WanderingTrader.class)
public abstract class WanderingTraderMixin extends AbstractVillager {
    protected WanderingTraderMixin(EntityType<? extends AbstractVillager> type, Level level) {
        super(type, level);
    }

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void mutantszombies$avoidOurMobs(CallbackInfo ci) {
        VillagerFear.addTraderGoals((WanderingTrader) (Object) this, this.goalSelector);
    }
}
