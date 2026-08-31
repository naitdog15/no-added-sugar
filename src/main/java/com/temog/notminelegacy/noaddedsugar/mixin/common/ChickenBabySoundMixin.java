package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.temog.notminelegacy.noaddedsugar.NoAddedSugarSounds;
import com.temog.notminelegacy.noaddedsugar.client.ChickenVariantResolver;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby chickens (chicks) their own peeping voice — the real new-vanilla {@code entity.baby_chicken.*}
 * sounds. Warm/cold Vanilla Backport variants get Building Bridges' warm/cold edit applied to the baby
 * base (like the pig). Step isn't variant-filtered (neither are adults'). Priority 400 wins over
 * Building Bridges' warm/cold chicken mixin (500); unconditional (plain vanilla-feature backport).
 */
@Mixin(Chicken.class)
public abstract class ChickenBabySoundMixin {

    @Inject(method = "getAmbientSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyAmbient(CallbackInfoReturnable<SoundEvent> cir) {
        Chicken chicken = (Chicken) (Object) this;
        if (!chicken.isBaby()) {
            return;
        }
        cir.setReturnValue(switch (ChickenVariantResolver.resolveSoundVariant(chicken)) {
            case WARM -> NoAddedSugarSounds.CHICKEN_BABY_WARM_AMBIENT.get();
            case COLD -> NoAddedSugarSounds.CHICKEN_BABY_COLD_AMBIENT.get();
            default -> NoAddedSugarSounds.CHICKEN_BABY_AMBIENT.get();
        });
    }

    @Inject(method = "getHurtSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyHurt(DamageSource source, CallbackInfoReturnable<SoundEvent> cir) {
        Chicken chicken = (Chicken) (Object) this;
        if (!chicken.isBaby()) {
            return;
        }
        cir.setReturnValue(switch (ChickenVariantResolver.resolveSoundVariant(chicken)) {
            case WARM -> NoAddedSugarSounds.CHICKEN_BABY_WARM_HURT.get();
            case COLD -> NoAddedSugarSounds.CHICKEN_BABY_COLD_HURT.get();
            default -> NoAddedSugarSounds.CHICKEN_BABY_HURT.get();
        });
    }

    @Inject(method = "getDeathSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyDeath(CallbackInfoReturnable<SoundEvent> cir) {
        Chicken chicken = (Chicken) (Object) this;
        if (!chicken.isBaby()) {
            return;
        }
        cir.setReturnValue(switch (ChickenVariantResolver.resolveSoundVariant(chicken)) {
            case WARM -> NoAddedSugarSounds.CHICKEN_BABY_WARM_DEATH.get();
            case COLD -> NoAddedSugarSounds.CHICKEN_BABY_COLD_DEATH.get();
            default -> NoAddedSugarSounds.CHICKEN_BABY_DEATH.get();
        });
    }

    @Inject(method = "playStepSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyStep(BlockPos pos, BlockState state, CallbackInfo ci) {
        Chicken chicken = (Chicken) (Object) this;
        if (chicken.isBaby()) {
            chicken.playSound(NoAddedSugarSounds.CHICKEN_BABY_STEP.get(), 0.15F, 1.0F);
            ci.cancel();
        }
    }
}
