package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.temog.notminelegacy.noaddedsugar.NoAddedSugarSounds;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import org.violetmoon.quark.content.mobs.entity.Shiba;

/**
 * Sibling of {@link ShibaBabySoundMixin} — see its javadoc for the full rationale. {@code
 * playStepSound} is declared on vanilla {@code Entity}, and Shiba overrides it itself, so this
 * mixin targets {@code Entity} directly with an {@code instanceof Shiba} guard.
 */
@Mixin(Entity.class)
public abstract class ShibaBabyStepSoundMixin {

    @Inject(method = "playStepSound", at = @At("HEAD"), cancellable = true)
    private void nas$shibaBabyStep(BlockPos pos, BlockState state, CallbackInfo ci) {
        if (!(((Object) this) instanceof Shiba self)) return;
        if (self.isBaby()) {
            self.playSound(NoAddedSugarSounds.WOLF_BABY_STEP.get(), 0.15F, 1.0F);
            ci.cancel();
        }
    }
}
