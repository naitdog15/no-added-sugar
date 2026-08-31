package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.aetherteam.aether.entity.passive.Aerbunny;
import com.temog.notminelegacy.noaddedsugar.ai.goal.AerbunnyFollowParentGoal;
import com.temog.notminelegacy.noaddedsugar.config.NoAddedSugarConfig;

import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

/**
 * Baby-state enhancements for Aerbunnies.
 *
 * <p>Targets {@link AgeableMob#setAge(int)} — the declaring class — and guards with
 * {@code instanceof Aerbunny} so only Aerbunnies are touched (same pattern as
 * {@link DwarfRabbitBabySpeedMixin}).
 *
 * <h3>Speed modifier</h3>
 * Baby Aerbunnies are +30% MULTIPLY_TOTAL faster than adults on the ground.
 *
 * <h3>Follow-parent goal</h3>
 * Adds {@link AerbunnyFollowParentGoal} at priority 3 (high) once per entity.
 * This custom goal searches up to 16 blocks, recalculates the path every 5 ticks,
 * and stops only when within 2 blocks of the parent — much tighter than vanilla.
 *
 * <p>Guarded by {@code AETHER_MODID} in {@link
 * com.temog.notminelegacy.noaddedsugar.mixin.NoAddedSugarMixinPlugin}.
 */
@Mixin(AgeableMob.class)
public class AerbunnyBabyMixin {

    private static final UUID NAS_BABY_AERBUNNY_SPEED_UUID =
            UUID.fromString("7a2b3c4d-5e6f-7081-92a3-b4c5d6e7f801");

    @Unique
    private boolean nas$aerbunnyGoalAdded = false;

    @Inject(method = "setAge", at = @At("TAIL"))
    private void nas$handleAerbunnyBabyState(int age, CallbackInfo ci) {
        if (!NoAddedSugarConfig.AERBUNNY_ENHANCEMENTS_ENABLED.get()) return;
        if (!((Object)this instanceof Aerbunny self)) return;

        boolean isBaby = (age < 0);

        // ── Speed modifier ──────────────────────────────────────────────────
        AttributeInstance attr = self.getAttribute(Attributes.MOVEMENT_SPEED);
        if (attr != null) {
            boolean hasModifier = (attr.getModifier(NAS_BABY_AERBUNNY_SPEED_UUID) != null);
            if (isBaby && !hasModifier) {
                attr.addPermanentModifier(new AttributeModifier(
                        NAS_BABY_AERBUNNY_SPEED_UUID, "nas_baby_aerbunny_speed",
                        0.30, AttributeModifier.Operation.MULTIPLY_TOTAL));
            } else if (!isBaby && hasModifier) {
                attr.removeModifier(NAS_BABY_AERBUNNY_SPEED_UUID);
            }
        }

        // ── Follow-parent goal ───────────────────────────────────────────────
        // Added once when first becoming a baby.  canUse() returns false for
        // adults so the goal stays inert after grow-up without needing removal.
        // Priority 3: overrides wandering (typically 5+) and random-stroll (6)
        // so the baby stays close unless actively fleeing/panicking (priority 1-2).
        if (isBaby && !nas$aerbunnyGoalAdded && !self.level().isClientSide()) {
            self.goalSelector.addGoal(3, new AerbunnyFollowParentGoal((Animal) self, 1.6));
            nas$aerbunnyGoalAdded = true;
        }
    }
}
