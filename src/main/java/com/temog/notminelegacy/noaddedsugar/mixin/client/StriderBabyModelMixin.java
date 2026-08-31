package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.temog.notminelegacy.noaddedsugar.client.NoAddedSugarClient;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyStriderModel;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.StriderRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Strider;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Swaps the bespoke baby strider model in for baby striders. Self-restoring (push at HEAD, pop at
 * RETURN). Unconditional — baby striders are plain vanilla. The renderer's baby 0.5x model scale is
 * suppressed separately by {@code StriderBabyScaleMixin} (the bespoke mesh is already baby-sized).
 */
@Mixin(LivingEntityRenderer.class)
public abstract class StriderBabyModelMixin {

    @Unique
    private static final ThreadLocal<Deque<EntityModel<?>>> noAddedSugar$striderModelStack =
            ThreadLocal.withInitial(ArrayDeque::new);

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"))
    private void noAddedSugar$swapBabyStriderModel(LivingEntity entity, float entityYaw, float partialTick,
                                                   PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                                   CallbackInfo ci) {
        if (!noAddedSugar$shouldSwapBabyStrider(entity)) {
            return;
        }
        BabyStriderModel<Strider> babyModel = NoAddedSugarClient.striderBabyModel();
        if (babyModel == null) {
            return;
        }
        @SuppressWarnings({"unchecked", "rawtypes"})
        LivingEntityRenderer self = (LivingEntityRenderer) (Object) this;
        noAddedSugar$striderModelStack.get().push(self.model);
        self.model = babyModel;
    }

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("RETURN"))
    private void noAddedSugar$restoreBabyStriderModel(LivingEntity entity, float entityYaw, float partialTick,
                                                      PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                                      CallbackInfo ci) {
        if (!noAddedSugar$shouldSwapBabyStrider(entity) || NoAddedSugarClient.striderBabyModel() == null) {
            return;
        }
        Deque<EntityModel<?>> stack = noAddedSugar$striderModelStack.get();
        if (!stack.isEmpty()) {
            @SuppressWarnings({"unchecked", "rawtypes"})
            LivingEntityRenderer self = (LivingEntityRenderer) (Object) this;
            self.model = stack.pop();
        }
    }

    @Unique
    private boolean noAddedSugar$shouldSwapBabyStrider(LivingEntity entity) {
        return ((Object) this) instanceof StriderRenderer
                && entity instanceof Strider strider
                && strider.isBaby();
    }
}
