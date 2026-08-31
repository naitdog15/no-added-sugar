package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.temog.notminelegacy.noaddedsugar.client.NoAddedSugarClient;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyDonkeyModel;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ChestedHorseRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractChestedHorse;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Swaps the bespoke baby donkey model in for baby donkeys and mules (both use
 * {@code ChestedHorseRenderer}; they differ only by texture). Self-restoring. Unconditional — baby
 * donkeys/mules are plain vanilla. (Llamas use {@code LlamaRenderer}, so the renderer guard excludes
 * them.)
 */
@Mixin(LivingEntityRenderer.class)
public abstract class ChestedHorseBabyModelMixin {

    @Unique
    private static final ThreadLocal<Deque<EntityModel<?>>> noAddedSugar$chestedHorseModelStack =
            ThreadLocal.withInitial(ArrayDeque::new);

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"))
    private void noAddedSugar$swapBabyChestedHorseModel(LivingEntity entity, float entityYaw, float partialTick,
                                                        PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                                        CallbackInfo ci) {
        if (!noAddedSugar$shouldSwapBabyChestedHorse(entity)) {
            return;
        }
        BabyDonkeyModel<AbstractChestedHorse> babyModel = NoAddedSugarClient.donkeyBabyModel();
        if (babyModel == null) {
            return;
        }
        @SuppressWarnings({"unchecked", "rawtypes"})
        LivingEntityRenderer self = (LivingEntityRenderer) (Object) this;
        noAddedSugar$chestedHorseModelStack.get().push(self.model);
        self.model = babyModel;
    }

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("RETURN"))
    private void noAddedSugar$restoreBabyChestedHorseModel(LivingEntity entity, float entityYaw, float partialTick,
                                                           PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                                           CallbackInfo ci) {
        if (!noAddedSugar$shouldSwapBabyChestedHorse(entity) || NoAddedSugarClient.donkeyBabyModel() == null) {
            return;
        }
        Deque<EntityModel<?>> stack = noAddedSugar$chestedHorseModelStack.get();
        if (!stack.isEmpty()) {
            @SuppressWarnings({"unchecked", "rawtypes"})
            LivingEntityRenderer self = (LivingEntityRenderer) (Object) this;
            self.model = stack.pop();
        }
    }

    @Unique
    private boolean noAddedSugar$shouldSwapBabyChestedHorse(LivingEntity entity) {
        return ((Object) this) instanceof ChestedHorseRenderer
                && entity instanceof AbstractChestedHorse chested
                && chested.isBaby();
    }
}
