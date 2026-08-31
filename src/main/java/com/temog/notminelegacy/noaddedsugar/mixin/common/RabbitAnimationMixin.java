package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.temog.notminelegacy.noaddedsugar.entity.IRabbitAnimations;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds 26.x-style AnimationState fields to Rabbit, driving the HOP, IDLE_HEAD_TILT, and CRAWL
 * keyframe animations. CRAWL activates whenever the rabbit occupies a Quark hollow log block.
 */
@Mixin(Rabbit.class)
public abstract class RabbitAnimationMixin implements IRabbitAnimations {

    @Unique
    private final AnimationState noAddedSugar$hopAnimationState = new AnimationState();

    @Unique
    private final AnimationState noAddedSugar$idleHeadTiltAnimationState = new AnimationState();

    @Unique
    private final AnimationState noAddedSugar$crawlAnimationState = new AnimationState();

    @Shadow
    private int jumpTicks;

    @Override
    public AnimationState noAddedSugar$getHopAnimationState() {
        return noAddedSugar$hopAnimationState;
    }

    @Override
    public AnimationState noAddedSugar$getIdleHeadTiltAnimationState() {
        return noAddedSugar$idleHeadTiltAnimationState;
    }

    @Override
    public AnimationState noAddedSugar$getCrawlAnimationState() {
        return noAddedSugar$crawlAnimationState;
    }

    @Inject(method = "aiStep", at = @At("TAIL"))
    private void noAddedSugar$updateAnimationStates(CallbackInfo ci) {
        int tc = ((Entity)(Object)this).tickCount;
        Rabbit self = (Rabbit)(Object)this;

        BlockState blockState = self.level().getBlockState(self.blockPosition());
        ResourceLocation blockKey = ForgeRegistries.BLOCKS.getKey(blockState.getBlock());
        boolean inHollowLog = blockKey != null
                && "quark".equals(blockKey.getNamespace())
                && blockKey.getPath().contains("hollow");

        if (inHollowLog) {
            noAddedSugar$crawlAnimationState.startIfStopped(tc);
            noAddedSugar$hopAnimationState.stop();
            noAddedSugar$idleHeadTiltAnimationState.stop();
        } else {
            noAddedSugar$crawlAnimationState.stop();
            if (jumpTicks > 0) {
                noAddedSugar$hopAnimationState.startIfStopped(tc);
                noAddedSugar$idleHeadTiltAnimationState.stop();
            } else {
                noAddedSugar$hopAnimationState.stop();
                noAddedSugar$idleHeadTiltAnimationState.startIfStopped(tc);
            }
        }
    }
}
