package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.temog.notminelegacy.noaddedsugar.NoAddedSugarSounds;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby wolves their own higher "pup" voice (backport of the new vanilla {@code entity.baby_wolf.*}
 * sounds — ambient, pant, whine, growl-when-angry, hurt, death, step). Mirrors 1.20.1
 * {@code Wolf.getAmbientSound} logic: angry→growl; 1-in-3 chance pant/whine; else ambient.
 * Guarded to the exact vanilla wolf type so Quark's Foxhound is not affected. Adults fall through.
 */
@Mixin(Wolf.class)
public abstract class WolfBabySoundMixin {

    @Unique
    private boolean noAddedSugar$isBabyWolf() {
        Wolf self = (Wolf) (Object) this;
        return self.isBaby() && self.getType() == EntityType.WOLF;
    }

    @Inject(method = "getAmbientSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyAmbient(CallbackInfoReturnable<SoundEvent> cir) {
        if (!noAddedSugar$isBabyWolf()) return;
        Wolf self = (Wolf) (Object) this;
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
        if (noAddedSugar$isBabyWolf()) {
            cir.setReturnValue(NoAddedSugarSounds.WOLF_BABY_HURT.get());
        }
    }

    @Inject(method = "getDeathSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyDeath(CallbackInfoReturnable<SoundEvent> cir) {
        if (noAddedSugar$isBabyWolf()) {
            cir.setReturnValue(NoAddedSugarSounds.WOLF_BABY_DEATH.get());
        }
    }

    @Inject(method = "playStepSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyStep(BlockPos pos, BlockState state, CallbackInfo ci) {
        // Guard is isBaby() only (not type-locked) so Foxhound, which inherits Wolf.playStepSound,
        // also picks up baby step sounds without needing a separate Quark-gated mixin.
        if (((Wolf) (Object) this).isBaby()) {
            ((Wolf) (Object) this).playSound(NoAddedSugarSounds.WOLF_BABY_STEP.get(), 0.15F, 1.0F);
            ci.cancel();
        }
    }
}
