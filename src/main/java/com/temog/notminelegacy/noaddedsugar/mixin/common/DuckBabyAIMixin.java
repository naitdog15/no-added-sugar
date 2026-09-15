package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.starfish_studios.naturalist.common.entity.Duck;
import com.temog.notminelegacy.noaddedsugar.compat.naturalist.DucklingTrainGoal;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Injects the {@link DucklingTrainGoal} into Naturalist's Duck entity so that baby ducks
 * automatically form a single-file train behind the nearest adult. Added at priority 4 so it
 * supersedes vanilla's FollowParentGoal (typically priority 5) while still yielding to
 * panic/flee goals at lower numbers.
 *
 * <p>Dispatches onto vanilla {@code Mob} (registerGoals is declared directly there) with an
 * {@code instanceof Duck} guard, rather than string-targeting the modded {@code Duck} class
 * directly — Mixin's refmap annotation processor does not generate coverage for a
 * vanilla-inherited method reached through a third-party class reference (confirmed both for
 * string targets and class-literal targets), so a direct Duck target fails at runtime outside
 * the dev environment with "could not find any targets matching 'registerGoals'". {@code
 * goalSelector} is genuinely declared on {@code Mob} itself, so a plain {@code @Shadow} resolves
 * fine here (no cast-based workaround needed, unlike members declared further up on
 * {@code Entity}/{@code LivingEntity}). Gated on {@code naturalist} by
 * {@code NoAddedSugarMixinPlugin} ({@code NATURALIST_MIXINS}).
 */
@Mixin(Mob.class)
public abstract class DuckBabyAIMixin {

    @Shadow public GoalSelector goalSelector;

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void noAddedSugar$addDucklingTrainGoal(CallbackInfo ci) {
        if (!(((Object) this) instanceof Duck duck)) return;
        this.goalSelector.addGoal(4, new DucklingTrainGoal(duck));
    }
}
