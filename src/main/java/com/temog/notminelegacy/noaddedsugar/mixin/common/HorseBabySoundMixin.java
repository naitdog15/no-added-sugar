package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.temog.notminelegacy.noaddedsugar.NoAddedSugarSounds;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.animal.horse.Horse;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby horses their own higher "foal" voice (backport of the new vanilla
 * {@code entity.baby_horse.*} sounds — ambient, hurt, death, eat). Horses have no biome variants, so
 * there is no warm/cold tilt. Targets {@code Horse} only (donkeys/mules have no baby sounds in 26.x).
 * Runs at priority 400 so the baby sound wins; adult horses fall through unchanged.
 */
@Mixin(Horse.class)
public abstract class HorseBabySoundMixin {

    @Inject(method = "getAmbientSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyAmbient(CallbackInfoReturnable<SoundEvent> cir) {
        if (((Horse) (Object) this).isBaby()) {
            cir.setReturnValue(NoAddedSugarSounds.HORSE_BABY_AMBIENT.get());
        }
    }

    @Inject(method = "getHurtSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyHurt(DamageSource source, CallbackInfoReturnable<SoundEvent> cir) {
        if (((Horse) (Object) this).isBaby()) {
            cir.setReturnValue(NoAddedSugarSounds.HORSE_BABY_HURT.get());
        }
    }

    @Inject(method = "getDeathSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyDeath(CallbackInfoReturnable<SoundEvent> cir) {
        if (((Horse) (Object) this).isBaby()) {
            cir.setReturnValue(NoAddedSugarSounds.HORSE_BABY_DEATH.get());
        }
    }

    @Inject(method = "getEatingSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyEat(CallbackInfoReturnable<SoundEvent> cir) {
        if (((Horse) (Object) this).isBaby()) {
            cir.setReturnValue(NoAddedSugarSounds.HORSE_BABY_EAT.get());
        }
    }

    @Inject(method = "getAngrySound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyAngry(CallbackInfoReturnable<SoundEvent> cir) {
        if (((Horse) (Object) this).isBaby()) {
            cir.setReturnValue(NoAddedSugarSounds.HORSE_BABY_ANGRY.get());
        }
    }
}
