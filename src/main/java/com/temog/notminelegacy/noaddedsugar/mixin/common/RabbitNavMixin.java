package com.temog.notminelegacy.noaddedsugar.mixin.common;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Rabbit;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Allows rabbits to navigate up 1-block height differences when wandering.
 * Vanilla default is 0.6; raising to 1.0 matches the step height of most other animals.
 */
@Mixin(Rabbit.class)
public class RabbitNavMixin {

    @Inject(method = "<init>", at = @At("RETURN"))
    private void noAddedSugar$setStepHeight(CallbackInfo ci) {
        ((Entity)(Object)this).setMaxUpStep(1.0f);
    }
}
