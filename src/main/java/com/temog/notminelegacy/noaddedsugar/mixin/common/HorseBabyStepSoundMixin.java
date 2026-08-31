package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.temog.notminelegacy.noaddedsugar.NoAddedSugarSounds;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby horses (foals) their own step and land sounds, backported from vanilla 26.x.
 * Targets {@code AbstractHorse} because neither {@code playStepSound} nor {@code causeFallDamage}
 * is overridden in {@code Horse} — both live in the abstract base. Guards are
 * {@code instanceof Horse && isBaby()} so donkeys, mules, and adults are unaffected.
 */
@Mixin(AbstractHorse.class)
public abstract class HorseBabyStepSoundMixin {

    @Inject(method = "playStepSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyStep(BlockPos pos, BlockState state, CallbackInfo ci) {
        AbstractHorse self = (AbstractHorse) (Object) this;
        if (self instanceof Horse && self.isBaby()) {
            self.playSound(NoAddedSugarSounds.HORSE_BABY_STEP.get(), 0.15F, 1.0F);
            ci.cancel();
        }
    }

    @Redirect(
        method = "causeFallDamage",
        at = @At(value = "INVOKE",
                 target = "Lnet/minecraft/world/entity/animal/horse/AbstractHorse;playSound(Lnet/minecraft/sounds/SoundEvent;FF)V")
    )
    private void noAddedSugar$babyLand(AbstractHorse self, SoundEvent event, float volume, float pitch) {
        if (self instanceof Horse && self.isBaby()) {
            self.playSound(NoAddedSugarSounds.HORSE_BABY_LAND.get(), 0.4F, 1.0F);
        } else {
            self.playSound(event, volume, pitch);
        }
    }
}
