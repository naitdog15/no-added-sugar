package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.temog.notminelegacy.noaddedsugar.client.NoAddedSugarClient;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyHostileWolfModel;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import twilightforest.client.renderer.entity.HostileWolfRenderer;
import twilightforest.client.renderer.entity.MistWolfRenderer;
import twilightforest.entity.monster.HostileWolf;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Swaps the wolf-pup model in for baby Twilight Forest wolves. {@code instanceof HostileWolfRenderer}
 * covers Hostile + Winter (WinterWolfRenderer extends it); MistWolfRenderer is separate. Self-restoring.
 * Gated on {@code twilightforest}; the mod-class references in the guard only load when applied.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class TfWolfBabyModelMixin {

    @Unique
    private static final ThreadLocal<Deque<EntityModel<?>>> noAddedSugar$tfWolfModelStack =
            ThreadLocal.withInitial(ArrayDeque::new);

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"))
    private void noAddedSugar$swapBabyTfWolfModel(LivingEntity entity, float entityYaw, float partialTick,
                                                  PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                                  CallbackInfo ci) {
        if (!noAddedSugar$shouldSwapBabyTfWolf(entity)) {
            return;
        }
        BabyHostileWolfModel<Entity> babyModel = NoAddedSugarClient.hostileWolfBabyModel();
        if (babyModel == null) {
            return;
        }
        @SuppressWarnings({"unchecked", "rawtypes"})
        LivingEntityRenderer self = (LivingEntityRenderer) (Object) this;
        noAddedSugar$tfWolfModelStack.get().push(self.model);
        self.model = babyModel;
    }

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("RETURN"))
    private void noAddedSugar$restoreBabyTfWolfModel(LivingEntity entity, float entityYaw, float partialTick,
                                                     PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                                     CallbackInfo ci) {
        if (!noAddedSugar$shouldSwapBabyTfWolf(entity) || NoAddedSugarClient.hostileWolfBabyModel() == null) {
            return;
        }
        Deque<EntityModel<?>> stack = noAddedSugar$tfWolfModelStack.get();
        if (!stack.isEmpty()) {
            @SuppressWarnings({"unchecked", "rawtypes"})
            LivingEntityRenderer self = (LivingEntityRenderer) (Object) this;
            self.model = stack.pop();
        }
    }

    @Unique
    private boolean noAddedSugar$shouldSwapBabyTfWolf(LivingEntity entity) {
        Object self = this;
        return (self instanceof HostileWolfRenderer || self instanceof MistWolfRenderer)
                && entity instanceof HostileWolf wolf
                && wolf.isBaby();
    }
}
