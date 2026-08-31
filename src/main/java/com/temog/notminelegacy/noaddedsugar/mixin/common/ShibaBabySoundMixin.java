package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.temog.notminelegacy.noaddedsugar.NoAddedSugarSounds;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import org.violetmoon.quark.content.mobs.entity.Shiba;

/**
 * Gives baby Shibas the wolf baby voice — ambient, pant, whine, hurt, death, step. Mirrors
 * Shiba's own ambient logic (1-in-3 chance: health-based whine/pant; else ambient) but routes
 * to the baby wolf sound pool. Gated on {@code quark} by {@code NoAddedSugarMixinPlugin}.
 */
@Mixin(Shiba.class)
public abstract class ShibaBabySoundMixin {

    @Inject(method = "getAmbientSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyAmbient(CallbackInfoReturnable<SoundEvent> cir) {
        Shiba self = (Shiba) (Object) this;
        if (!self.isBaby()) return;
        SoundEvent sound;
        if (self.getRandom().nextInt(3) == 0) {
            sound = (self.getHealth() / self.getMaxHealth()) < 0.5F
                    ? NoAddedSugarSounds.WOLF_BABY_WHINE.get()
                    : NoAddedSugarSounds.WOLF_BABY_PANT.get();
        } else {
            sound = NoAddedSugarSounds.WOLF_BABY_AMBIENT.get();
        }
        cir.setReturnValue(sound);
    }

    @Inject(method = "getHurtSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyHurt(DamageSource source, CallbackInfoReturnable<SoundEvent> cir) {
        if (((Shiba) (Object) this).isBaby()) {
            cir.setReturnValue(NoAddedSugarSounds.WOLF_BABY_HURT.get());
        }
    }

    @Inject(method = "getDeathSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyDeath(CallbackInfoReturnable<SoundEvent> cir) {
        if (((Shiba) (Object) this).isBaby()) {
            cir.setReturnValue(NoAddedSugarSounds.WOLF_BABY_DEATH.get());
        }
    }

    @Inject(method = "playStepSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyStep(BlockPos pos, BlockState state, CallbackInfo ci) {
        Shiba self = (Shiba) (Object) this;
        if (self.isBaby()) {
            self.playSound(NoAddedSugarSounds.WOLF_BABY_STEP.get(), 0.15F, 1.0F);
            ci.cancel();
        }
    }
}
