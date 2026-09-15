package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.temog.notminelegacy.noaddedsugar.NoAddedSugarSounds;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import org.violetmoon.quark.content.mobs.entity.Foxhound;

/**
 * Sibling of {@link FoxhoundBabySoundMixin} — see its javadoc for the full rationale. This half
 * handles {@code getHurtSound}/{@code getDeathSound}, which are declared on {@code LivingEntity}
 * (not {@code Mob}), so they need their own mixin targeting {@code LivingEntity} directly.
 */
@Mixin(LivingEntity.class)
public abstract class FoxhoundBabyHurtDeathSoundMixin {

    @Inject(method = "getHurtSound", at = @At("HEAD"), cancellable = true)
    private void nas$foxhoundBabyHurt(DamageSource source, CallbackInfoReturnable<SoundEvent> cir) {
        if (!(((Object) this) instanceof Foxhound self)) return;
        if (self.isBaby()) {
            cir.setReturnValue(NoAddedSugarSounds.WOLF_BABY_HURT.get());
        }
    }

    @Inject(method = "getDeathSound", at = @At("HEAD"), cancellable = true)
    private void nas$foxhoundBabyDeath(CallbackInfoReturnable<SoundEvent> cir) {
        if (!(((Object) this) instanceof Foxhound self)) return;
        if (self.isBaby()) {
            cir.setReturnValue(NoAddedSugarSounds.WOLF_BABY_DEATH.get());
        }
    }
}
