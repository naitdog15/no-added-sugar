package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.temog.notminelegacy.noaddedsugar.client.NoAddedSugarClient;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyAerbunnyModel;
import com.temog.notminelegacy.noaddedsugar.config.NoAddedSugarConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.ForgeRegistries;

import org.slf4j.Logger;
import com.mojang.logging.LogUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Swaps {@link BabyAerbunnyModel} in for every baby Aerbunny render call,
 * restoring the renderer's previous model afterwards.
 *
 * <p>Priority 400 (NAS) means this fires BEFORE the adult {@code AerbunnyModelSwapMixin}
 * (priority 500, BB).  The adult mixin guards with {@code !entity.isBaby()}, so once this
 * mixin handles the baby case the adult mixin is a no-op for the same entity.
 *
 * <p>Guarded by {@code AETHER_MODID} (or Aether II) in {@link
 * com.temog.notminelegacy.noaddedsugar.mixin.NoAddedSugarMixinPlugin}.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class AerbunnyBabyModelSwapMixin {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceLocation AERBUNNY_KEY = new ResourceLocation("aether", "aerbunny");

    @Unique
    private static volatile BabyAerbunnyModel noaddedsugar$babyAerbunnyModel;

    @Unique
    private static final ThreadLocal<Deque<EntityModel<?>>> noaddedsugar$babyAerbunnyModelStack =
            ThreadLocal.withInitial(ArrayDeque::new);

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD")
    )
    private void noaddedsugar$swapBabyAerbunnyModel(
            LivingEntity entity, float entityYaw, float partialTick,
            PoseStack poseStack, MultiBufferSource buffer, int packedLight,
            CallbackInfo ci) {
        if (!NoAddedSugarConfig.AERBUNNY_ENHANCEMENTS_ENABLED.get()) return;
        if (!noaddedsugar$isBabyAerbunny(entity)) return;
        BabyAerbunnyModel model = noaddedsugar$resolveModel();
        if (model == null) return;

        @SuppressWarnings({"unchecked", "rawtypes"})
        LivingEntityRenderer self = (LivingEntityRenderer)(Object)this;
        noaddedsugar$babyAerbunnyModelStack.get().push(self.model);
        self.model = model;
    }

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("RETURN")
    )
    private void noaddedsugar$restoreBabyAerbunnyModel(
            LivingEntity entity, float entityYaw, float partialTick,
            PoseStack poseStack, MultiBufferSource buffer, int packedLight,
            CallbackInfo ci) {
        if (!noaddedsugar$isBabyAerbunny(entity)) return;
        Deque<EntityModel<?>> stack = noaddedsugar$babyAerbunnyModelStack.get();
        if (stack.isEmpty()) return;

        @SuppressWarnings({"unchecked", "rawtypes"})
        LivingEntityRenderer self = (LivingEntityRenderer)(Object)this;
        self.model = stack.pop();
    }

    @Unique
    private static boolean noaddedsugar$isBabyAerbunny(LivingEntity entity) {
        return entity.isBaby()
                && AERBUNNY_KEY.equals(ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()));
    }

    @Unique
    private static volatile boolean noaddedsugar$babyResolveFailed = false;

    @Unique
    private static BabyAerbunnyModel noaddedsugar$resolveModel() {
        if (noaddedsugar$babyResolveFailed) return null;
        if (noaddedsugar$babyAerbunnyModel == null) {
            try {
                ModelPart root = Minecraft.getInstance().getEntityModels()
                        .bakeLayer(NoAddedSugarClient.BABY_AERBUNNY);
                noaddedsugar$babyAerbunnyModel = new BabyAerbunnyModel(root);
                LOGGER.info("[NoAddedSugar] BabyAerbunnyModel baked successfully");
            } catch (Exception e) {
                LOGGER.error("[NoAddedSugar] Failed to bake BabyAerbunnyModel layer", e);
                noaddedsugar$babyResolveFailed = true;
                return null;
            }
        }
        return noaddedsugar$babyAerbunnyModel;
    }
}
