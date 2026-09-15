package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.temog.notminelegacy.noaddedsugar.NoAddedSugarSounds;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Mob;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import org.violetmoon.quark.content.mobs.entity.Shiba;

/**
 * Gives baby Shibas the wolf baby voice — ambient. Mirrors Shiba's own ambient logic (1-in-3
 * chance: health-based whine/pant; else ambient) but routes to the baby wolf sound pool.
 *
 * <p>Handles {@code getAmbientSound} here (declared on vanilla {@code Mob}); {@code getHurtSound}/
 * {@code getDeathSound} (declared on {@code LivingEntity}) live in the sibling
 * {@link ShibaBabyHurtDeathSoundMixin}, and {@code playStepSound} (declared on {@code Entity})
 * lives in {@link ShibaBabyStepSoundMixin} — Mixin can only target one vanilla class per mixin,
 * and these methods are declared at three different levels of the hierarchy. Dispatches onto
 * {@code Mob} with an {@code instanceof Shiba} guard rather than targeting the modded {@code
 * Shiba} class directly — Mixin's refmap annotation processor does not generate coverage for a
 * vanilla-inherited method reached through ANY reference (string or class-literal) to a
 * third-party class, even when the third-party class overrides that method itself. Gated on
 * {@code quark} by {@code NoAddedSugarMixinPlugin}.
 */
@Mixin(Mob.class)
public abstract class ShibaBabySoundMixin {

    @Inject(method = "getAmbientSound", at = @At("HEAD"), cancellable = true)
    private void nas$shibaBabyAmbient(CallbackInfoReturnable<SoundEvent> cir) {
        if (!(((Object) this) instanceof Shiba self)) return;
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
}
