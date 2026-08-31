package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.aetherteam.aether.client.renderer.entity.FlyingCowRenderer;
import com.aetherteam.aether.entity.passive.FlyingCow;
import com.mojang.blaze3d.vertex.PoseStack;
import com.temog.notminelegacy.noaddedsugar.client.NoAddedSugarClient;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyCowModel;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Cow;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Swaps our 26.x baby cow model in for baby Aether Flying Cows. {@code BabyCowModel<T extends Entity>}'s
 * erased setupAnim is {@code (Entity,…)} (no {@code Cow}-cast bridge), so the already-baked
 * {@code cowBabyModel()} instance can be reused on a {@code FlyingCow} (not a {@code Cow}) without CCE.
 * Self-restoring HEAD/RETURN. Gated on {@code aether}; the mod-class references in the guard only load
 * when applied. The wings layer is left to render (with the {@link AetherWingsGrowMixin} shrinking them).
 */
@Mixin(LivingEntityRenderer.class)
public abstract class FlyingCowBabyModelMixin {

    @Unique
    private static final ThreadLocal<Deque<EntityModel<?>>> noAddedSugar$flyingCowModelStack =
            ThreadLocal.withInitial(ArrayDeque::new);

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"))
    private void noAddedSugar$swapBabyFlyingCowModel(LivingEntity entity, float entityYaw, float partialTick,
                                                     PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                                     CallbackInfo ci) {
        if (!noAddedSugar$shouldSwapBabyFlyingCow(entity)) {
            return;
        }
        BabyCowModel<Cow> babyModel = NoAddedSugarClient.cowBabyModel();
        if (babyModel == null) {
            return;
        }
        @SuppressWarnings({"unchecked", "rawtypes"})
        LivingEntityRenderer self = (LivingEntityRenderer) (Object) this;
        noAddedSugar$flyingCowModelStack.get().push(self.model);
        self.model = babyModel;
    }

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("RETURN"))
    private void noAddedSugar$restoreBabyFlyingCowModel(LivingEntity entity, float entityYaw, float partialTick,
                                                        PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                                        CallbackInfo ci) {
        if (!noAddedSugar$shouldSwapBabyFlyingCow(entity) || NoAddedSugarClient.cowBabyModel() == null) {
            return;
        }
        Deque<EntityModel<?>> stack = noAddedSugar$flyingCowModelStack.get();
        if (!stack.isEmpty()) {
            @SuppressWarnings({"unchecked", "rawtypes"})
            LivingEntityRenderer self = (LivingEntityRenderer) (Object) this;
            self.model = stack.pop();
        }
    }

    @Unique
    private boolean noAddedSugar$shouldSwapBabyFlyingCow(LivingEntity entity) {
        return ((Object) this) instanceof FlyingCowRenderer
                && entity instanceof FlyingCow cow
                && cow.isBaby();
    }
}
