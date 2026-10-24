package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.blackgear.vanillabackport.client.level.renderer.entity.mob.ArmadilloRenderer;
import com.blackgear.vanillabackport.common.level.entities.mob.animal.armadillo.Armadillo;
import com.mojang.blaze3d.vertex.PoseStack;
import com.temog.notminelegacy.noaddedsugar.compat.vanillabackport.BabyArmadilloModel;
import com.temog.notminelegacy.noaddedsugar.compat.vanillabackport.VbArmadilloCompat;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Swaps the bespoke 26.x baby armadillo model in for baby Vanilla Backport armadillos (VB renders them
 * as a scaled-down adult). Self-restoring HEAD/RETURN. Gated on {@code vanillabackport}; the VB-class
 * references in the guard only load when applied.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class ArmadilloBabyModelMixin {

    @Unique
    private static final ThreadLocal<Deque<EntityModel<?>>> noAddedSugar$armadilloModelStack =
            ThreadLocal.withInitial(ArrayDeque::new);

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"))
    private void noAddedSugar$swapBabyArmadilloModel(LivingEntity entity, float entityYaw, float partialTick,
                                                     PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                                     CallbackInfo ci) {
        if (!noAddedSugar$shouldSwapBabyArmadillo(entity)) {
            return;
        }
        BabyArmadilloModel babyModel = VbArmadilloCompat.model();
        if (babyModel == null) {
            return;
        }
        @SuppressWarnings({"unchecked", "rawtypes"})
        LivingEntityRenderer self = (LivingEntityRenderer) (Object) this;
        noAddedSugar$armadilloModelStack.get().push(self.model);
        self.model = babyModel;
    }

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("RETURN"))
    private void noAddedSugar$restoreBabyArmadilloModel(LivingEntity entity, float entityYaw, float partialTick,
                                                        PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                                        CallbackInfo ci) {
        if (!noAddedSugar$shouldSwapBabyArmadillo(entity) || VbArmadilloCompat.model() == null) {
            return;
        }
        Deque<EntityModel<?>> stack = noAddedSugar$armadilloModelStack.get();
        if (!stack.isEmpty()) {
            @SuppressWarnings({"unchecked", "rawtypes"})
            LivingEntityRenderer self = (LivingEntityRenderer) (Object) this;
            self.model = stack.pop();
        }
    }

    @Unique
    private boolean noAddedSugar$shouldSwapBabyArmadillo(LivingEntity entity) {
        return ((Object) this) instanceof ArmadilloRenderer
                && entity instanceof Armadillo armadillo
                && armadillo.isBaby();
    }
}
