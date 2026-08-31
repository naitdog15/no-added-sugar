package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.temog.notminelegacy.noaddedsugar.client.NoAddedSugarClient;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyFoxhoundModel;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Wolf;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import org.violetmoon.quark.content.mobs.client.render.entity.FoxhoundRenderer;
import org.violetmoon.quark.content.mobs.entity.Foxhound;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Swaps the bespoke baby foxhound model (wolf pup + fox tail) in for baby Quark Foxhounds. Self-restoring
 * HEAD/RETURN. Gated on {@code quark} by {@code NoAddedSugarMixinPlugin}; the mod-class references in the
 * guard only load when applied. The injection target is the vanilla {@code LivingEntityRenderer.render}.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class FoxhoundBabyModelMixin {

    @Unique
    private static final ThreadLocal<Deque<EntityModel<?>>> noAddedSugar$foxhoundModelStack =
            ThreadLocal.withInitial(ArrayDeque::new);

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"))
    private void noAddedSugar$swapBabyFoxhoundModel(LivingEntity entity, float entityYaw, float partialTick,
                                                    PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                                    CallbackInfo ci) {
        if (!noAddedSugar$shouldSwapBabyFoxhound(entity)) {
            return;
        }
        BabyFoxhoundModel<Wolf> babyModel = NoAddedSugarClient.foxhoundBabyModel();
        if (babyModel == null) {
            return;
        }
        @SuppressWarnings({"unchecked", "rawtypes"})
        LivingEntityRenderer self = (LivingEntityRenderer) (Object) this;
        noAddedSugar$foxhoundModelStack.get().push(self.model);
        self.model = babyModel;
    }

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("RETURN"))
    private void noAddedSugar$restoreBabyFoxhoundModel(LivingEntity entity, float entityYaw, float partialTick,
                                                       PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                                       CallbackInfo ci) {
        if (!noAddedSugar$shouldSwapBabyFoxhound(entity) || NoAddedSugarClient.foxhoundBabyModel() == null) {
            return;
        }
        Deque<EntityModel<?>> stack = noAddedSugar$foxhoundModelStack.get();
        if (!stack.isEmpty()) {
            @SuppressWarnings({"unchecked", "rawtypes"})
            LivingEntityRenderer self = (LivingEntityRenderer) (Object) this;
            self.model = stack.pop();
        }
    }

    @Unique
    private boolean noAddedSugar$shouldSwapBabyFoxhound(LivingEntity entity) {
        return ((Object) this) instanceof FoxhoundRenderer
                && entity instanceof Foxhound foxhound
                && foxhound.isBaby();
    }
}
