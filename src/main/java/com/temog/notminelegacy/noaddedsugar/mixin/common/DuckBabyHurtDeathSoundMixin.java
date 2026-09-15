package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.starfish_studios.naturalist.common.entity.Duck;
import com.temog.notminelegacy.noaddedsugar.NoAddedSugarSounds;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Sibling of {@link DuckBabySoundMixin} — see its javadoc for the full rationale. This half
 * handles {@code getHurtSound}/{@code getDeathSound}, which are declared on {@code LivingEntity}
 * (not {@code Mob}), so they need their own mixin targeting {@code LivingEntity} directly.
 */
@Mixin(LivingEntity.class)
public abstract class DuckBabyHurtDeathSoundMixin {

    @Inject(method = "getHurtSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$ducklingHurt(DamageSource source, CallbackInfoReturnable<SoundEvent> cir) {
        if (!(((Object) this) instanceof Duck duck)) return;
        if (duck.isBaby()) {
            cir.setReturnValue(NoAddedSugarSounds.DUCK_BABY_HURT.get());
        }
    }

    @Inject(method = "getDeathSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$ducklingDeath(CallbackInfoReturnable<SoundEvent> cir) {
        if (!(((Object) this) instanceof Duck duck)) return;
        if (duck.isBaby()) {
            cir.setReturnValue(NoAddedSugarSounds.DUCK_BABY_DEATH.get());
        }
    }
}
