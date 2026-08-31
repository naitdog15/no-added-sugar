package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.temog.notminelegacy.noaddedsugar.client.NoAddedSugarClient;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyWolfModel;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.WolfRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Wolf;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Swaps the bespoke baby wolf (puppy) model in for baby wolves. Self-restoring HEAD/RETURN. Guarded on
 * {@code WolfRenderer} specifically, so Quark's Foxhound (a {@code Wolf} subclass, but rendered by its
 * own {@code FoxhoundRenderer}) is untouched. Unconditional — wolves are vanilla; the per-variant baby
 * texture is resolved by {@code WolfBabyTextureMixin} (which composes with Vanilla Backport).
 */
@Mixin(LivingEntityRenderer.class)
public abstract class WolfBabyModelMixin {

    @Unique
    private static final ThreadLocal<Deque<EntityModel<?>>> noAddedSugar$wolfModelStack =
            ThreadLocal.withInitial(ArrayDeque::new);

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"))
    private void noAddedSugar$swapBabyWolfModel(LivingEntity entity, float entityYaw, float partialTick,
                                                PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                                CallbackInfo ci) {
        if (!noAddedSugar$shouldSwapBabyWolf(entity)) {
            return;
        }
        BabyWolfModel<Wolf> babyModel = NoAddedSugarClient.wolfBabyModel();
        if (babyModel == null) {
            return;
        }
        @SuppressWarnings({"unchecked", "rawtypes"})
        LivingEntityRenderer self = (LivingEntityRenderer) (Object) this;
        noAddedSugar$wolfModelStack.get().push(self.model);
        self.model = babyModel;
    }

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("RETURN"))
    private void noAddedSugar$restoreBabyWolfModel(LivingEntity entity, float entityYaw, float partialTick,
                                                   PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                                   CallbackInfo ci) {
        if (!noAddedSugar$shouldSwapBabyWolf(entity) || NoAddedSugarClient.wolfBabyModel() == null) {
            return;
        }
        Deque<EntityModel<?>> stack = noAddedSugar$wolfModelStack.get();
        if (!stack.isEmpty()) {
            @SuppressWarnings({"unchecked", "rawtypes"})
            LivingEntityRenderer self = (LivingEntityRenderer) (Object) this;
            self.model = stack.pop();
        }
    }

    @Unique
    private boolean noAddedSugar$shouldSwapBabyWolf(LivingEntity entity) {
        return ((Object) this) instanceof WolfRenderer
                && entity instanceof Wolf wolf
                && wolf.isBaby();
    }
}
