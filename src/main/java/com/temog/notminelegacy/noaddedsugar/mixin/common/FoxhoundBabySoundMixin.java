package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.temog.notminelegacy.noaddedsugar.NoAddedSugarSounds;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import org.violetmoon.quark.content.mobs.entity.Foxhound;

/**
 * Gives baby Foxhounds (fox cubs) the wolf baby voice — ambient, pant, whine, growl-when-angry,
 * hurt, death. Mirrors Foxhound's own ambient logic (angry→growl; 1-in-3 pant/whine; else ambient)
 * but routes to the baby wolf sound pool instead. Step is handled by {@code WolfBabySoundMixin}
 * (which Foxhound inherits via {@code Wolf.playStepSound}). Gated on {@code quark} by
 * {@code NoAddedSugarMixinPlugin}.
 */
@Mixin(Foxhound.class)
public abstract class FoxhoundBabySoundMixin {

    @Inject(method = "getAmbientSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyAmbient(CallbackInfoReturnable<SoundEvent> cir) {
        Foxhound self = (Foxhound) (Object) this;
        if (!self.isBaby()) return;
        SoundEvent sound;
        if (self.isAngry()) {
            sound = NoAddedSugarSounds.WOLF_BABY_GROWL.get();
        } else if (self.getRandom().nextInt(3) == 0) {
            sound = (self.isTame() && self.getHealth() < 10.0F)
                    ? NoAddedSugarSounds.WOLF_BABY_WHINE.get()
                    : NoAddedSugarSounds.WOLF_BABY_PANT.get();
        } else {
            sound = NoAddedSugarSounds.WOLF_BABY_AMBIENT.get();
        }
        cir.setReturnValue(sound);
    }

    @Inject(method = "getHurtSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyHurt(DamageSource source, CallbackInfoReturnable<SoundEvent> cir) {
        if (((Foxhound) (Object) this).isBaby()) {
            cir.setReturnValue(NoAddedSugarSounds.WOLF_BABY_HURT.get());
        }
    }

    @Inject(method = "getDeathSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyDeath(CallbackInfoReturnable<SoundEvent> cir) {
        if (((Foxhound) (Object) this).isBaby()) {
            cir.setReturnValue(NoAddedSugarSounds.WOLF_BABY_DEATH.get());
        }
    }
}
