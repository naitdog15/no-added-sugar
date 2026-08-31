package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.temog.notminelegacy.noaddedsugar.client.NoAddedSugarClient;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyHoglinModel;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.HoglinRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.ZoglinRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Swaps the bespoke baby hoglin model in for baby hoglins AND baby zoglins (both use the vanilla
 * {@code HoglinModel} and the shared {@link BabyHoglinModel}). One mixin covers both renderers.
 * Self-restoring. Unconditional — plain vanilla.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class HoglinBabyModelMixin {

    @Unique
    private static final ThreadLocal<Deque<EntityModel<?>>> noAddedSugar$hoglinModelStack =
            ThreadLocal.withInitial(ArrayDeque::new);

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"))
    private void noAddedSugar$swapBabyHoglinModel(LivingEntity entity, float entityYaw, float partialTick,
                                                  PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                                  CallbackInfo ci) {
        if (!noAddedSugar$shouldSwapBabyHoglin(entity)) {
            return;
        }
        BabyHoglinModel babyModel = NoAddedSugarClient.hoglinBabyModel();
        if (babyModel == null) {
            return;
        }
        @SuppressWarnings({"unchecked", "rawtypes"})
        LivingEntityRenderer self = (LivingEntityRenderer) (Object) this;
        noAddedSugar$hoglinModelStack.get().push(self.model);
        self.model = babyModel;
    }

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("RETURN"))
    private void noAddedSugar$restoreBabyHoglinModel(LivingEntity entity, float entityYaw, float partialTick,
                                                     PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                                     CallbackInfo ci) {
        if (!noAddedSugar$shouldSwapBabyHoglin(entity) || NoAddedSugarClient.hoglinBabyModel() == null) {
            return;
        }
        Deque<EntityModel<?>> stack = noAddedSugar$hoglinModelStack.get();
        if (!stack.isEmpty()) {
            @SuppressWarnings({"unchecked", "rawtypes"})
            LivingEntityRenderer self = (LivingEntityRenderer) (Object) this;
            self.model = stack.pop();
        }
    }

    @Unique
    private boolean noAddedSugar$shouldSwapBabyHoglin(LivingEntity entity) {
        Object self = (Object) this;
        return (self instanceof HoglinRenderer || self instanceof ZoglinRenderer)
                && entity instanceof Mob mob && mob.isBaby();
    }
}
