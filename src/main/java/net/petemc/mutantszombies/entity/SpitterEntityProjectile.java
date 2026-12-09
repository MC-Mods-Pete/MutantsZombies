package net.petemc.mutantszombies.entity;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;

public class SpitterEntityProjectile extends AbstractArrow implements ItemSupplier {
    public SpitterEntityProjectile(EntityType<? extends SpitterEntityProjectile> type, Level world) {
        super(type, world);
        this.setBaseDamage(3);
    }

    public SpitterEntityProjectile(LivingEntity entity, Level world) {
        super(ModEntities.SPITTER_PROJECTILE.get(), entity, world, new ItemStack(Items.SLIME_BALL), null);
        this.setBaseDamage(3);
    }

    public SpitterEntityProjectile(double x, double y, double z, Level world) {
        super(ModEntities.SPITTER_PROJECTILE.get(), x, y, z, world, new ItemStack(Items.SLIME_BALL), null);
        this.setBaseDamage(3);
    }

    protected @NotNull SoundEvent getDefaultHitGroundSoundEvent() {
        return SoundEvents.SLIME_BLOCK.placeSound().orElseThrow().value();
    }

    /** Only called after the hit actually dealt damage (not when blocked by a shield or the target is invulnerable). */
    @Override
    protected void doPostHurtEffects(@NotNull LivingEntity target) {
        super.doPostHurtEffects(target);
        if (!target.hasEffect(MobEffects.POISON)) {
            target.addEffect(new MobEffectInstance(MobEffects.POISON, 10 * 20, 0), this.getEffectSource());
        }
    }

    protected void onHitBlock(@NotNull BlockHitResult pResult) {
        super.onHitBlock(pResult);
        this.setSoundEvent(SoundEvents.SLIME_BLOCK.placeSound().orElseThrow().value());
    }

    @Override
    protected @NotNull ItemStack getDefaultPickupItem() {
        return new ItemStack(Items.SLIME_BALL);
    }

    @Override
    public @NotNull ItemStack getItem() {
        return new ItemStack(Items.SLIME_BALL);
    }
}
