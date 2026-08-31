package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.starfish_studios.naturalist.common.entity.Duck;
import com.temog.notminelegacy.noaddedsugar.NoAddedSugarSounds;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives Naturalist's <em>baby</em> ducks (ducklings) their own custom voice — the duckling
 * {@code entity.duck.baby_*} events, whose oggs are the Naturalist duck calls tape-sped (faster +
 * higher) layered with the baby-chick peeps (see {@code NoAddedSugarSounds} /
 * {@code reference/no_added_sugar_analysis/gen_duckling_sounds.py}). Adults keep Naturalist's normal
 * duck sounds.
 *
 * <p>Targets the modded {@code Duck} entity, so it is gated on {@code naturalist} by
 * {@code NoAddedSugarMixinPlugin} ({@code NATURALIST_MIXINS}) — the {@code Duck} reference only loads
 * when the mod is present. {@code Duck} overrides {@code getAmbientSound}/{@code getHurtSound}/
 * {@code getDeathSound} (all vanilla {@code Mob}/{@code LivingEntity} names → default remap applies);
 * it does <em>not</em> override {@code playStepSound}, so we inject there to replay the block's step
 * sound at 1.4× pitch — lighter, higher, pattery tiny-feet cadence. The three
 * voice methods are played with {@code getVoicePitch()} (~1.5× for babies), which stacks with the baked
 * speed-up and the {@code sounds.json} authored pitch (0.75) for a clearly-higher baby quack.
 */
@Mixin(Duck.class)
public abstract class DuckBabySoundMixin {

    @Inject(method = "getAmbientSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$ducklingAmbient(CallbackInfoReturnable<SoundEvent> cir) {
        if (((Duck) (Object) this).isBaby()) {
            cir.setReturnValue(NoAddedSugarSounds.DUCK_BABY_AMBIENT.get());
        }
    }

    @Inject(method = "getHurtSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$ducklingHurt(DamageSource source, CallbackInfoReturnable<SoundEvent> cir) {
        if (((Duck) (Object) this).isBaby()) {
            cir.setReturnValue(NoAddedSugarSounds.DUCK_BABY_HURT.get());
        }
    }

    @Inject(method = "getDeathSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$ducklingDeath(CallbackInfoReturnable<SoundEvent> cir) {
        if (((Duck) (Object) this).isBaby()) {
            cir.setReturnValue(NoAddedSugarSounds.DUCK_BABY_DEATH.get());
        }
    }

    @Inject(method = "playStepSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$ducklingStep(BlockPos pos, BlockState blockState, CallbackInfo ci) {
        Duck self = (Duck)(Object)this;
        if (!self.isBaby() || blockState.liquid()) return;
        Level level = self.level();
        BlockState above = level.getBlockState(pos.above());
        SoundType soundType = above.is(Blocks.SNOW) ? above.getSoundType() : blockState.getSoundType();
        level.playSound(null, self.getX(), self.getY(), self.getZ(),
                soundType.getStepSound(), self.getSoundSource(),
                soundType.getVolume() * 0.15F, soundType.getPitch() * 1.4F);
        ci.cancel();
    }
}
