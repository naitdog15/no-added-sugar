package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.starfish_studios.naturalist.common.entity.Bear;
import com.temog.notminelegacy.noaddedsugar.NoAddedSugarSounds;
import com.temog.notminelegacy.noaddedsugar.config.NoAddedSugarConfig;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Mob;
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
 * calls. Handles cub speed and ambient sound here (both declared on vanilla {@code Mob});
 * {@code getHurtSound}/{@code getDeathSound} (declared on {@code LivingEntity}, not {@code Mob})
 * live in the sibling {@link BearBabyHurtDeathSoundMixin} — Mixin can only target one vanilla
 * class per mixin, and {@code aiStep}/{@code getAmbientSound} vs {@code getHurtSound}/
 * {@code getDeathSound} are declared at two different levels of the entity hierarchy.
 *
 * <p>Dispatches onto vanilla {@code Mob} with an {@code instanceof Bear} guard, rather than
 * targeting the modded {@code Bear} class directly (the original approach, and the original
 * javadoc's claim that "Bear is a mod class, no SRG name applies" was wrong for these two
 * methods specifically — both are real overrides of vanilla {@code Mob} methods, and Mixin's
 * refmap annotation processor does not generate coverage for a vanilla-inherited method reached
 * through ANY reference — string or class-literal — to a third-party class). Gated on
 * {@code naturalist} by {@code NoAddedSugarMixinPlugin}.
 */
@Mixin(Mob.class)
public abstract class BearBabySoundMixin {

    @Unique
    private static final UUID NAS_CUB_SPEED_UUID =
            UUID.fromString("c3a9f71b-2e84-4d56-b8f0-7a1234567890");

    /**
     * Applies a -15% transient movement-speed modifier to baby bears so cubs feel
     * noticeably slower than adults without grinding them to a halt. The modifier is
     * re-checked every aiStep (server-side only) and removed the moment the bear grows up.
     */
    @Inject(method = "aiStep", at = @At("HEAD"))
    private void noAddedSugar$cubSpeed(CallbackInfo ci) {
        if (!(((Object) this) instanceof Bear self)) return;
        if (!NoAddedSugarConfig.BEAR_CUB_ENHANCEMENTS_ENABLED.get()) return;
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

    @Inject(method = "getAmbientSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$cubAmbient(CallbackInfoReturnable<SoundEvent> cir) {
        if (!(((Object) this) instanceof Bear bear)) return;
        if (!NoAddedSugarConfig.BEAR_CUB_ENHANCEMENTS_ENABLED.get()) return;
        if (bear.isBaby()) {
            cir.setReturnValue(bear.isSleeping()
                    ? NoAddedSugarSounds.BEAR_BABY_SNORE.get()
                    : NoAddedSugarSounds.BEAR_BABY_AMBIENT.get());
        }
    }
}
