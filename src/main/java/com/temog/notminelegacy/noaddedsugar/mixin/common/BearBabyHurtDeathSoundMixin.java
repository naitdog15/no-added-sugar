package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.starfish_studios.naturalist.common.entity.Bear;
import com.temog.notminelegacy.noaddedsugar.NoAddedSugarSounds;
import com.temog.notminelegacy.noaddedsugar.config.NoAddedSugarConfig;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Sibling of {@link BearBabySoundMixin} — see its javadoc for the full rationale. This half
 * handles {@code getHurtSound}/{@code getDeathSound}, which are declared on {@code LivingEntity}
 * (not {@code Mob}), so they need their own mixin targeting {@code LivingEntity} directly.
 */
@Mixin(LivingEntity.class)
public abstract class BearBabyHurtDeathSoundMixin {

    @Inject(method = "getHurtSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$cubHurt(DamageSource source, CallbackInfoReturnable<SoundEvent> cir) {
        if (!(((Object) this) instanceof Bear bear)) return;
        if (!NoAddedSugarConfig.BEAR_CUB_ENHANCEMENTS_ENABLED.get()) return;
        if (bear.isBaby()) {
            cir.setReturnValue(NoAddedSugarSounds.BEAR_BABY_HURT.get());
        }
    }

    @Inject(method = "getDeathSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$cubDeath(CallbackInfoReturnable<SoundEvent> cir) {
        if (!(((Object) this) instanceof Bear bear)) return;
        if (!NoAddedSugarConfig.BEAR_CUB_ENHANCEMENTS_ENABLED.get()) return;
        if (bear.isBaby()) {
            cir.setReturnValue(NoAddedSugarSounds.BEAR_BABY_DEATH.get());
        }
    }
}
