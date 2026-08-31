package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.starfish_studios.naturalist.common.entity.Duck;
import com.temog.notminelegacy.noaddedsugar.compat.naturalist.DucklingTrainGoal;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Injects the {@link DucklingTrainGoal} into Naturalist's Duck entity so that baby ducks
 * automatically form a single-file train behind the nearest adult. Added at priority 4 so it
 * supersedes vanilla's FollowParentGoal (typically priority 5) while still yielding to
 * panic/flee goals at lower numbers.
 *
 * <p>Uses {@code targets} string + {@code extends Animal} (Duck's parent) to gain direct
 * access to {@code goalSelector} without an AT or {@code @Shadow} — the same pattern used by
 * {@code NaturalistLizardCockroachPredationMixin}. Gated on {@code naturalist} by
 * {@code NoAddedSugarMixinPlugin} ({@code NATURALIST_MIXINS}).
 */
@Mixin(targets = "com.starfish_studios.naturalist.common.entity.Duck")
public abstract class DuckBabyAIMixin extends Animal {

    protected DuckBabyAIMixin(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "registerGoals", at = @At("TAIL"), remap = false)
    private void noAddedSugar$addDucklingTrainGoal(CallbackInfo ci) {
        this.goalSelector.addGoal(4, new DucklingTrainGoal((Duck)(Object) this));
    }
}
