package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.temog.notminelegacy.noaddedsugar.client.NoAddedSugarClient;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyFelineModel;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.CatRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.OcelotRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Ocelot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Swaps the bespoke baby feline model in for baby cats and baby ocelots. One combined swap (the 26.x
 * baby cat + baby ocelot share a single {@code BabyFelineModel}), self-restoring HEAD/RETURN. Cat
 * baby textures (per variant + collar) and the ocelot baby texture are applied by the texture mixins.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class FelineBabyModelMixin {

    @Unique
    private static final ThreadLocal<Deque<EntityModel<?>>> noAddedSugar$felineModelStack =
            ThreadLocal.withInitial(ArrayDeque::new);

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"))
    private void noAddedSugar$swapBabyFelineModel(LivingEntity entity, float entityYaw, float partialTick,
                                                  PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                                  CallbackInfo ci) {
        if (!noAddedSugar$shouldSwapBabyFeline(entity)) {
            return;
        }
        BabyFelineModel<LivingEntity> babyModel = NoAddedSugarClient.felineBabyModel();
        if (babyModel == null) {
            return;
        }
        @SuppressWarnings({"unchecked", "rawtypes"})
        LivingEntityRenderer self = (LivingEntityRenderer) (Object) this;
        noAddedSugar$felineModelStack.get().push(self.model);
        self.model = babyModel;
    }

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("RETURN"))
    private void noAddedSugar$restoreBabyFelineModel(LivingEntity entity, float entityYaw, float partialTick,
                                                     PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                                     CallbackInfo ci) {
        if (!noAddedSugar$shouldSwapBabyFeline(entity) || NoAddedSugarClient.felineBabyModel() == null) {
            return;
        }
        Deque<EntityModel<?>> stack = noAddedSugar$felineModelStack.get();
        if (!stack.isEmpty()) {
            @SuppressWarnings({"unchecked", "rawtypes"})
            LivingEntityRenderer self = (LivingEntityRenderer) (Object) this;
            self.model = stack.pop();
        }
    }

    @Unique
    private boolean noAddedSugar$shouldSwapBabyFeline(LivingEntity entity) {
        Object self = this;
        if (self instanceof CatRenderer) {
            return entity instanceof Cat cat && cat.isBaby();
        }
        if (self instanceof OcelotRenderer) {
            return entity instanceof Ocelot ocelot && ocelot.isBaby();
        }
        return false;
    }
}
