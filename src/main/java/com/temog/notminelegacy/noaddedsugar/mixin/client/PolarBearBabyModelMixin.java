package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.temog.notminelegacy.noaddedsugar.client.NoAddedSugarClient;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyPolarBearModel;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.PolarBearRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.PolarBear;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Swaps the bespoke baby polar bear (cub) model in for baby polar bears. Self-restoring (push at
 * HEAD, pop at RETURN). Unconditional — baby polar bears are plain vanilla.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class PolarBearBabyModelMixin {

    @Unique
    private static final ThreadLocal<Deque<EntityModel<?>>> noAddedSugar$polarBearModelStack =
            ThreadLocal.withInitial(ArrayDeque::new);

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"))
    private void noAddedSugar$swapBabyPolarBearModel(LivingEntity entity, float entityYaw, float partialTick,
                                                     PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                                     CallbackInfo ci) {
        if (!noAddedSugar$shouldSwapBabyPolarBear(entity)) {
            return;
        }
        BabyPolarBearModel<PolarBear> babyModel = NoAddedSugarClient.polarBearBabyModel();
        if (babyModel == null) {
            return;
        }
        @SuppressWarnings({"unchecked", "rawtypes"})
        LivingEntityRenderer self = (LivingEntityRenderer) (Object) this;
        noAddedSugar$polarBearModelStack.get().push(self.model);
        self.model = babyModel;
    }

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("RETURN"))
    private void noAddedSugar$restoreBabyPolarBearModel(LivingEntity entity, float entityYaw, float partialTick,
                                                        PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                                        CallbackInfo ci) {
        if (!noAddedSugar$shouldSwapBabyPolarBear(entity) || NoAddedSugarClient.polarBearBabyModel() == null) {
            return;
        }
        Deque<EntityModel<?>> stack = noAddedSugar$polarBearModelStack.get();
        if (!stack.isEmpty()) {
            @SuppressWarnings({"unchecked", "rawtypes"})
            LivingEntityRenderer self = (LivingEntityRenderer) (Object) this;
            self.model = stack.pop();
        }
    }

    @Unique
    private boolean noAddedSugar$shouldSwapBabyPolarBear(LivingEntity entity) {
        return ((Object) this) instanceof PolarBearRenderer
                && entity instanceof PolarBear bear
                && bear.isBaby();
    }
}
