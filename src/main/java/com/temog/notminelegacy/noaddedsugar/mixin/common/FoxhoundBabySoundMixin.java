package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.temog.notminelegacy.noaddedsugar.NoAddedSugarSounds;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Mob;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import org.violetmoon.quark.content.mobs.entity.Foxhound;

/**
 * Gives baby Foxhounds (fox cubs) the wolf baby voice — ambient, pant, whine, growl-when-angry.
 * Mirrors Foxhound's own ambient logic (angry→growl; 1-in-3 pant/whine; else ambient) but routes
 * to the baby wolf sound pool instead.
 *
 * <p>Handles {@code getAmbientSound} here (declared on vanilla {@code Mob}); {@code getHurtSound}/
 * {@code getDeathSound} (declared on {@code LivingEntity}) live in the sibling
 * {@link FoxhoundBabyHurtDeathSoundMixin} — Mixin can only target one vanilla class per mixin, and
 * these methods are declared at two different levels of the hierarchy. Step is handled by {@code
 * WolfBabySoundMixin} (which Foxhound inherits via {@code Wolf.playStepSound} — Foxhound does not
 * override it itself). Dispatches onto {@code Mob} with an {@code instanceof Foxhound} guard
 * rather than targeting the modded {@code Foxhound} class directly — Mixin's refmap annotation
 * processor does not generate coverage for a vanilla-inherited method reached through ANY
 * reference (string or class-literal) to a third-party class, even when the third-party class
 * overrides that method itself. Gated on {@code quark} by {@code NoAddedSugarMixinPlugin}.
 */
@Mixin(Mob.class)
public abstract class FoxhoundBabySoundMixin {

    @Inject(method = "getAmbientSound", at = @At("HEAD"), cancellable = true)
    private void nas$foxhoundBabyAmbient(CallbackInfoReturnable<SoundEvent> cir) {
        if (!(((Object) this) instanceof Foxhound self)) return;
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
}
