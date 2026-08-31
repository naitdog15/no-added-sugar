package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.temog.notminelegacy.noaddedsugar.client.NoAddedSugarClient;
import com.temog.notminelegacy.noaddedsugar.client.PigVariantResolver;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyPigModel;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.PigRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Pig;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Swaps the bespoke baby pig model in for baby pigs at the moment the renderer is about to
 * consume {@code model}, then restores the previous model when the render returns.
 *
 * <p>This targets {@link LivingEntityRenderer#render} (the consumer of the {@code model} field)
 * rather than {@code PigRenderer}, because Vanilla Backport itself re-assigns the model field inside
 * an added {@code render(Pig)} override before calling super — injecting at the head of the inherited
 * render runs strictly after that, so our baby model wins.
 *
 * <p>The original model is captured on a per-thread stack at HEAD and restored at RETURN, so the
 * swap never leaks onto the next adult pig regardless of whether anything else (e.g. Vanilla Backport)
 * re-assigns the field — which is what lets this work in a Quark-only setup with no VB present. The
 * swap only happens when a variant source is present (see {@link PigVariantResolver#hasVariantSource()});
 * otherwise babies render vanilla.
 *
 * <p>The new mesh is already baby-proportioned and renders at 1:1 (see {@link BabyPigModel}), so the
 * vanilla {@code young} scaling that {@code LivingEntityRenderer} still applies is a no-op for it.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class PigBabyModelMixin {

    @Unique
    private static final ThreadLocal<Deque<EntityModel<?>>> noAddedSugar$modelStack =
            ThreadLocal.withInitial(ArrayDeque::new);

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"))
    private void noAddedSugar$swapBabyPigModel(LivingEntity entity, float entityYaw, float partialTick,
                                               PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                               CallbackInfo ci) {
        if (!noAddedSugar$shouldSwapBabyPig(entity)) {
            return;
        }
        BabyPigModel<Pig> babyModel = NoAddedSugarClient.pigBabyModel();
        if (babyModel == null) {
            return; // layers not baked yet — fall back to whatever model is set
        }
        @SuppressWarnings({"unchecked", "rawtypes"})
        LivingEntityRenderer self = (LivingEntityRenderer) (Object) this;
        noAddedSugar$modelStack.get().push(self.model);
        self.model = babyModel;
    }

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("RETURN"))
    private void noAddedSugar$restoreBabyPigModel(LivingEntity entity, float entityYaw, float partialTick,
                                                  PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                                  CallbackInfo ci) {
        if (!noAddedSugar$shouldSwapBabyPig(entity) || NoAddedSugarClient.pigBabyModel() == null) {
            return;
        }
        Deque<EntityModel<?>> stack = noAddedSugar$modelStack.get();
        if (!stack.isEmpty()) {
            @SuppressWarnings({"unchecked", "rawtypes"})
            LivingEntityRenderer self = (LivingEntityRenderer) (Object) this;
            self.model = stack.pop();
        }
    }

    @Unique
    private boolean noAddedSugar$shouldSwapBabyPig(LivingEntity entity) {
        return ((Object) this) instanceof PigRenderer
                && entity instanceof Pig pig
                && pig.isBaby()
                && PigVariantResolver.hasVariantSource();
    }
}
