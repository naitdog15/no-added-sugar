package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.temog.notminelegacy.noaddedsugar.NoAddedSugarSounds;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.animal.Cat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby cats their own higher "kitten" voice (backport of the new vanilla {@code entity.baby_cat.*}
 * sounds — ambient, hurt, death). Replaces the cat's purr/meow/stray ambient with the dedicated kitten
 * ambient pool for babies; adults fall through unchanged.
 */
@Mixin(Cat.class)
public abstract class CatBabySoundMixin {

    @Inject(method = "getAmbientSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyAmbient(CallbackInfoReturnable<SoundEvent> cir) {
        if (((Cat) (Object) this).isBaby()) {
            cir.setReturnValue(NoAddedSugarSounds.CAT_BABY_AMBIENT.get());
        }
    }

    @Inject(method = "getHurtSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyHurt(DamageSource source, CallbackInfoReturnable<SoundEvent> cir) {
        if (((Cat) (Object) this).isBaby()) {
            cir.setReturnValue(NoAddedSugarSounds.CAT_BABY_HURT.get());
        }
    }

    @Inject(method = "getDeathSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyDeath(CallbackInfoReturnable<SoundEvent> cir) {
        if (((Cat) (Object) this).isBaby()) {
            cir.setReturnValue(NoAddedSugarSounds.CAT_BABY_DEATH.get());
        }
    }
}
