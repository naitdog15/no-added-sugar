package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.starfish_studios.naturalist.common.entity.Duck;
import com.temog.notminelegacy.noaddedsugar.NoAddedSugarSounds;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Mob;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives Naturalist's <em>baby</em> ducks (ducklings) their own custom voice — the duckling
 * {@code entity.duck.baby_*} events, whose oggs are the Naturalist duck calls tape-sped (faster +
 * higher) layered with the baby-chick peeps (see {@code NoAddedSugarSounds} /
 * {@code reference/no_added_sugar_analysis/gen_duckling_sounds.py}). Adults keep Naturalist's normal
 * duck sounds. The three voice methods are played with {@code getVoicePitch()} (~1.5× for babies),
 * which stacks with the baked speed-up and the {@code sounds.json} authored pitch (0.75) for a
 * clearly-higher baby quack.
 *
 * <p>Handles {@code getAmbientSound} here (declared on vanilla {@code Mob}); {@code getHurtSound}/
 * {@code getDeathSound} (declared on {@code LivingEntity}) live in the sibling
 * {@link DuckBabyHurtDeathSoundMixin}, and {@code playStepSound} (declared on {@code Entity}, not
 * overridden by Duck) lives in {@link DuckBabyStepSoundMixin} — Mixin can only target one vanilla
 * class per mixin, and these methods are declared at three different levels of the hierarchy.
 * Dispatches onto {@code Mob} with an {@code instanceof Duck} guard rather than targeting the
 * modded {@code Duck} class directly (Mixin's refmap annotation processor does not generate
 * coverage for a vanilla-inherited method reached through any reference to a third-party class).
 * Gated on {@code naturalist} by {@code NoAddedSugarMixinPlugin} ({@code NATURALIST_MIXINS}).
 */
@Mixin(Mob.class)
public abstract class DuckBabySoundMixin {

    @Inject(method = "getAmbientSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$ducklingAmbient(CallbackInfoReturnable<SoundEvent> cir) {
        if (!(((Object) this) instanceof Duck duck)) return;
        if (duck.isBaby()) {
            cir.setReturnValue(NoAddedSugarSounds.DUCK_BABY_AMBIENT.get());
        }
    }
}
