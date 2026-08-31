package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.temog.notminelegacy.noaddedsugar.client.NoAddedSugarClient;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyCamelModel;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.CamelRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.camel.Camel;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Swaps the bespoke baby camel model in for baby camels. Self-restoring (push at HEAD, pop at
 * RETURN). Unconditional — baby camels are plain vanilla. The bespoke baby mesh is already
 * foal-sized, replacing 1.20.1's crude 0.45x-scaled adult model.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class CamelBabyModelMixin {

    @Unique
    private static final ThreadLocal<Deque<EntityModel<?>>> noAddedSugar$camelModelStack =
            ThreadLocal.withInitial(ArrayDeque::new);

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"))
    private void noAddedSugar$swapBabyCamelModel(LivingEntity entity, float entityYaw, float partialTick,
                                                 PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                                 CallbackInfo ci) {
        if (!noAddedSugar$shouldSwapBabyCamel(entity)) {
            return;
        }
        BabyCamelModel<Camel> babyModel = NoAddedSugarClient.camelBabyModel();
        if (babyModel == null) {
            return;
        }
        @SuppressWarnings({"unchecked", "rawtypes"})
        LivingEntityRenderer self = (LivingEntityRenderer) (Object) this;
        noAddedSugar$camelModelStack.get().push(self.model);
        self.model = babyModel;
    }

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("RETURN"))
    private void noAddedSugar$restoreBabyCamelModel(LivingEntity entity, float entityYaw, float partialTick,
                                                    PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                                    CallbackInfo ci) {
        if (!noAddedSugar$shouldSwapBabyCamel(entity) || NoAddedSugarClient.camelBabyModel() == null) {
            return;
        }
        Deque<EntityModel<?>> stack = noAddedSugar$camelModelStack.get();
        if (!stack.isEmpty()) {
            @SuppressWarnings({"unchecked", "rawtypes"})
            LivingEntityRenderer self = (LivingEntityRenderer) (Object) this;
            self.model = stack.pop();
        }
    }

    @Unique
    private boolean noAddedSugar$shouldSwapBabyCamel(LivingEntity entity) {
        return ((Object) this) instanceof CamelRenderer
                && entity instanceof Camel camel
                && camel.isBaby();
    }
}
