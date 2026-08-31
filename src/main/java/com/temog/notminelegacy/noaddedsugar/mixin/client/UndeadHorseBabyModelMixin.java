package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.temog.notminelegacy.noaddedsugar.client.NoAddedSugarClient;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyHorseModel;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.UndeadHorseRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Swaps the bespoke baby horse model in for baby skeleton/zombie horses (both rendered by
 * {@code UndeadHorseRenderer} with the shared {@code HorseModel}). Self-restoring. Unconditional.
 *
 * <p>Uses the {@code AbstractHorse}-typed baby horse instance (not the {@code Horse} one) so the
 * model's {@code setupAnim} bridge doesn't {@code (Horse)}-cast a {@code SkeletonHorse}/{@code ZombieHorse}.
 * The model only reads {@code AbstractHorse}-level state, so it animates undead horses identically.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class UndeadHorseBabyModelMixin {

    @Unique
    private static final ThreadLocal<Deque<EntityModel<?>>> noAddedSugar$undeadHorseModelStack =
            ThreadLocal.withInitial(ArrayDeque::new);

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"))
    private void noAddedSugar$swapBabyUndeadHorseModel(LivingEntity entity, float entityYaw, float partialTick,
                                                       PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                                       CallbackInfo ci) {
        if (!noAddedSugar$shouldSwapBabyUndeadHorse(entity)) {
            return;
        }
        BabyHorseModel<AbstractHorse> babyModel = NoAddedSugarClient.undeadHorseBabyModel();
        if (babyModel == null) {
            return;
        }
        @SuppressWarnings({"unchecked", "rawtypes"})
        LivingEntityRenderer self = (LivingEntityRenderer) (Object) this;
        noAddedSugar$undeadHorseModelStack.get().push(self.model);
        self.model = babyModel;
    }

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("RETURN"))
    private void noAddedSugar$restoreBabyUndeadHorseModel(LivingEntity entity, float entityYaw, float partialTick,
                                                          PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                                          CallbackInfo ci) {
        if (!noAddedSugar$shouldSwapBabyUndeadHorse(entity) || NoAddedSugarClient.undeadHorseBabyModel() == null) {
            return;
        }
        Deque<EntityModel<?>> stack = noAddedSugar$undeadHorseModelStack.get();
        if (!stack.isEmpty()) {
            @SuppressWarnings({"unchecked", "rawtypes"})
            LivingEntityRenderer self = (LivingEntityRenderer) (Object) this;
            self.model = stack.pop();
        }
    }

    @Unique
    private boolean noAddedSugar$shouldSwapBabyUndeadHorse(LivingEntity entity) {
        return ((Object) this) instanceof UndeadHorseRenderer
                && entity instanceof AbstractHorse undead
                && undead.isBaby();
    }
}
