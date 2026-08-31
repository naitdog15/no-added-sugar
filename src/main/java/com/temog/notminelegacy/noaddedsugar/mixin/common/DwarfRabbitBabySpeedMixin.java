package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.temog.notminelegacy.noaddedsugar.config.NoAddedSugarConfig;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import twilightforest.entity.passive.DwarfRabbit;

import java.util.UUID;

/**
 * Baby-speed scaling for Twilight Forest's {@link DwarfRabbit}.
 *
 * <p>{@code DwarfRabbit extends Animal} but does <em>not</em> override {@code setAge}; it inherits
 * it from {@link AgeableMob}. Mixin's {@code @Inject} can only target a method physically declared
 * on the target class, so injecting into {@code DwarfRabbit#setAge} fails with "could not find any
 * targets" and aborts TF construction. We therefore inject into {@code AgeableMob#setAge} — the
 * declaring class — and guard with {@code instanceof DwarfRabbit} so only dwarf rabbits are touched.
 *
 * <p>Applies a −50% MULTIPLY_TOTAL modifier on MOVEMENT_SPEED when age &lt; 0 (baby) and removes it
 * on grow-up. The modifier is only added/removed when the baby/adult state actually flips, so the
 * per-tick {@code setAge} call stays cheap. Gated on {@code twilightforest} by the mixin plugin,
 * which also keeps the {@link DwarfRabbit} reference safe when TF is absent.
 */
@Mixin(AgeableMob.class)
public class DwarfRabbitBabySpeedMixin {

    // Fixed UUID — deterministic so the modifier survives server restarts and NBT round-trips.
    private static final UUID NAS_BABY_SPEED_UUID =
            UUID.fromString("4e3d2c1b-0a9f-8e7d-6c5b-4a3f2e1d0c9b");

    @Inject(method = "setAge", at = @At("TAIL"))
    private void nas$scaleDwarfRabbitBabySpeed(int age, CallbackInfo ci) {
        if (!NoAddedSugarConfig.DWARF_RABBIT_ENHANCEMENTS_ENABLED.get()) return;
        if (!((Object) this instanceof DwarfRabbit self)) return;

        AttributeInstance attr = self.getAttribute(Attributes.MOVEMENT_SPEED);
        if (attr == null) return;

        boolean isBaby      = (age < 0);
        boolean hasModifier = (attr.getModifier(NAS_BABY_SPEED_UUID) != null);

        if (isBaby && !hasModifier) {
            // Baby: half adult speed. Matches the 0.5× visual scale so movement
            // looks proportional rather than a tiny creature blurring across the ground.
            attr.addPermanentModifier(new AttributeModifier(
                    NAS_BABY_SPEED_UUID, "nas_baby_speed",
                    -0.5, AttributeModifier.Operation.MULTIPLY_TOTAL));
        } else if (!isBaby && hasModifier) {
            attr.removeModifier(NAS_BABY_SPEED_UUID);
        }
    }
}
