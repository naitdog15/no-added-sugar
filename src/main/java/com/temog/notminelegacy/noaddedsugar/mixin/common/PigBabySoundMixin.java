package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.temog.notminelegacy.noaddedsugar.NoAddedSugarSounds;
import com.temog.notminelegacy.noaddedsugar.client.PigVariantResolver;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby pigs their own softer "piglet" voice (backport of the new vanilla
 * {@code entity.baby_pig.*} sounds).
 *
 * <p>For warm/cold Vanilla Backport biome variants the baby sound carries the same warm/cold
 * pitch+volume edit that Building Bridges applies to adult pigs (applied to the baby base pitch),
 * so a warm baby sounds warmer and a cold baby colder — consistent with the adults. Step/eat are
 * not variant-filtered (neither are the adults').
 *
 * <p>Runs at priority 400 — ahead of Building Bridges' warm/cold pig sound mixin (priority 500) —
 * so for a baby pig the baby sound wins; adult pigs fall through unchanged. Not gated on a variant
 * source: plain baby sounds apply to every baby pig (variant tilt only kicks in when VB assigns a
 * warm/cold variant).
 */
@Mixin(Pig.class)
public abstract class PigBabySoundMixin {

    @Inject(method = "getAmbientSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyAmbient(CallbackInfoReturnable<SoundEvent> cir) {
        Pig pig = (Pig) (Object) this;
        if (!pig.isBaby()) {
            return;
        }
        cir.setReturnValue(switch (PigVariantResolver.resolveSoundVariant(pig)) {
            case WARM -> NoAddedSugarSounds.PIG_BABY_WARM_AMBIENT.get();
            case COLD -> NoAddedSugarSounds.PIG_BABY_COLD_AMBIENT.get();
            default -> NoAddedSugarSounds.PIG_BABY_AMBIENT.get();
        });
    }

    @Inject(method = "getHurtSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyHurt(DamageSource source, CallbackInfoReturnable<SoundEvent> cir) {
        Pig pig = (Pig) (Object) this;
        if (!pig.isBaby()) {
            return;
        }
        cir.setReturnValue(switch (PigVariantResolver.resolveSoundVariant(pig)) {
            case WARM -> NoAddedSugarSounds.PIG_BABY_WARM_HURT.get();
            case COLD -> NoAddedSugarSounds.PIG_BABY_COLD_HURT.get();
            default -> NoAddedSugarSounds.PIG_BABY_HURT.get();
        });
    }

    @Inject(method = "getDeathSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyDeath(CallbackInfoReturnable<SoundEvent> cir) {
        Pig pig = (Pig) (Object) this;
        if (!pig.isBaby()) {
            return;
        }
        cir.setReturnValue(switch (PigVariantResolver.resolveSoundVariant(pig)) {
            case WARM -> NoAddedSugarSounds.PIG_BABY_WARM_DEATH.get();
            case COLD -> NoAddedSugarSounds.PIG_BABY_COLD_DEATH.get();
            default -> NoAddedSugarSounds.PIG_BABY_DEATH.get();
        });
    }

    @Inject(method = "playStepSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyStep(BlockPos pos, BlockState state, CallbackInfo ci) {
        Pig pig = (Pig) (Object) this;
        if (pig.isBaby()) {
            // Same volume/pitch the vanilla pig step uses (an explicit pitch, so no voice-pitch boost);
            // the sounds.json entry carries the 0.75 baby pitch. Step isn't variant-filtered.
            pig.playSound(NoAddedSugarSounds.PIG_BABY_STEP.get(), 0.15F, 1.0F);
            ci.cancel();
        }
    }
}
