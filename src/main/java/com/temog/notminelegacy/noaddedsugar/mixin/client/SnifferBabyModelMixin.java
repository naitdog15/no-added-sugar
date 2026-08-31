package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.temog.notminelegacy.noaddedsugar.client.NoAddedSugarClient;
import com.temog.notminelegacy.noaddedsugar.client.model.BabySniffletModel;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.SnifferRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.sniffer.Sniffer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Swaps the bespoke baby sniffer (Snifflet) model in for baby sniffers. Self-restoring (push at
 * HEAD, pop at RETURN). Unconditional — baby sniffers are plain vanilla.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class SnifferBabyModelMixin {

    @Unique
    private static final ThreadLocal<Deque<EntityModel<?>>> noAddedSugar$snifferModelStack =
            ThreadLocal.withInitial(ArrayDeque::new);

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"))
    private void noAddedSugar$swapSniffletModel(LivingEntity entity, float entityYaw, float partialTick,
                                                PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                                CallbackInfo ci) {
        if (!noAddedSugar$shouldSwapSnifflet(entity)) {
            return;
        }
        BabySniffletModel<Sniffer> babyModel = NoAddedSugarClient.sniffletModel();
        if (babyModel == null) {
            return;
        }
        @SuppressWarnings({"unchecked", "rawtypes"})
        LivingEntityRenderer self = (LivingEntityRenderer) (Object) this;
        noAddedSugar$snifferModelStack.get().push(self.model);
        self.model = babyModel;
    }

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("RETURN"))
    private void noAddedSugar$restoreSniffletModel(LivingEntity entity, float entityYaw, float partialTick,
                                                   PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                                   CallbackInfo ci) {
        if (!noAddedSugar$shouldSwapSnifflet(entity) || NoAddedSugarClient.sniffletModel() == null) {
            return;
        }
        Deque<EntityModel<?>> stack = noAddedSugar$snifferModelStack.get();
        if (!stack.isEmpty()) {
            @SuppressWarnings({"unchecked", "rawtypes"})
            LivingEntityRenderer self = (LivingEntityRenderer) (Object) this;
            self.model = stack.pop();
        }
    }

    @Unique
    private boolean noAddedSugar$shouldSwapSnifflet(LivingEntity entity) {
        return ((Object) this) instanceof SnifferRenderer
                && entity instanceof Sniffer sniffer
                && sniffer.isBaby();
    }
}
