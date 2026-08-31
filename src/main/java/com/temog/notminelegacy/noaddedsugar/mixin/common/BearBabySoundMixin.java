package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.starfish_studios.naturalist.common.entity.Bear;
import com.temog.notminelegacy.noaddedsugar.NoAddedSugarSounds;
import com.temog.notminelegacy.noaddedsugar.config.NoAddedSugarConfig;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

/**
 * Gives Naturalist baby bears their own "cub" voice by swapping the baby's sound hooks over
 * to NAS sound events backed by custom cub oggs derived from the normal vanilla polar-bear
 * calls. Overrides ambient, hurt, and death for {@code isBaby()} bears; adults fall through
 * to Naturalist's native sound logic.
 *
 * <p>Gated on {@code naturalist} by {@code NoAddedSugarMixinPlugin}. {@code remap = false}
 * on both the mixin and injects since Bear is a mod class (no SRG name applies). The three
 * target methods are all declared (overridden) in Bear itself, so the inject will resolve.
 */
@Mixin(value = Bear.class, remap = false)
public abstract class BearBabySoundMixin {

    @Unique
    private static final UUID NAS_CUB_SPEED_UUID =
            UUID.fromString("c3a9f71b-2e84-4d56-b8f0-7a1234567890");

    @Unique
    private boolean noAddedSugar$isCub() {
        return ((Bear) (Object) this).isBaby();
    }

    /**
     * Applies a -15% transient movement-speed modifier to baby bears so cubs feel
     * noticeably slower than adults without grinding them to a halt. The modifier is
     * re-checked every aiStep (server-side only) and removed the moment the bear grows up.
     * Bear declares aiStep itself, so this inject is safe under Mixin 0.8.5.
     */
    @Inject(method = "aiStep", at = @At("HEAD"), remap = false)
    private void noAddedSugar$cubSpeed(CallbackInfo ci) {
        if (!NoAddedSugarConfig.BEAR_CUB_ENHANCEMENTS_ENABLED.get()) return;
        Bear self = (Bear) (Object) this;
        if (self.level().isClientSide()) return;

        AttributeInstance speed = self.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) return;

        if (self.isBaby()) {
            if (speed.getModifier(NAS_CUB_SPEED_UUID) == null) {
                speed.addTransientModifier(new AttributeModifier(
                        NAS_CUB_SPEED_UUID, "NAS bear cub speed",
                        -0.42, AttributeModifier.Operation.MULTIPLY_TOTAL));
            }
        } else {
            speed.removeModifier(NAS_CUB_SPEED_UUID);
        }
    }

    @Inject(method = "getAmbientSound", at = @At("HEAD"), cancellable = true, remap = false)
    private void noAddedSugar$cubAmbient(CallbackInfoReturnable<SoundEvent> cir) {
        if (!NoAddedSugarConfig.BEAR_CUB_ENHANCEMENTS_ENABLED.get()) return;
        if (noAddedSugar$isCub()) {
            Bear bear = (Bear) (Object) this;
            cir.setReturnValue(bear.isSleeping()
                    ? NoAddedSugarSounds.BEAR_BABY_SNORE.get()
                    : NoAddedSugarSounds.BEAR_BABY_AMBIENT.get());
        }
    }

    @Inject(method = "getHurtSound", at = @At("HEAD"), cancellable = true, remap = false)
    private void noAddedSugar$cubHurt(DamageSource source, CallbackInfoReturnable<SoundEvent> cir) {
        if (!NoAddedSugarConfig.BEAR_CUB_ENHANCEMENTS_ENABLED.get()) return;
        if (noAddedSugar$isCub()) {
            cir.setReturnValue(NoAddedSugarSounds.BEAR_BABY_HURT.get());
        }
    }

    @Inject(method = "getDeathSound", at = @At("HEAD"), cancellable = true, remap = false)
    private void noAddedSugar$cubDeath(CallbackInfoReturnable<SoundEvent> cir) {
        if (!NoAddedSugarConfig.BEAR_CUB_ENHANCEMENTS_ENABLED.get()) return;
        if (noAddedSugar$isCub()) {
            cir.setReturnValue(NoAddedSugarSounds.BEAR_BABY_DEATH.get());
        }
    }
}
