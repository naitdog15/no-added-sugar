package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.entity.DolphinRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Dolphin;

import org.spongepowered.asm.mixin.Mixin;

/**
 * Renders baby dolphins at 0.65× to match 26.x's {@code Dolphin.getAgeScale()}. {@code DolphinRenderer}
 * does not override {@code scale} in 1.20.1, so this <em>merges</em> an override of the inherited
 * {@code LivingEntityRenderer.scale(LivingEntity, PoseStack, float)} (which is empty by default, so
 * adults are unaffected). The descriptor uses {@code LivingEntity} — the erased bound of the
 * {@code scale} method — so the merged method genuinely overrides the inherited one.
 */
@Mixin(DolphinRenderer.class)
public abstract class DolphinBabyScaleMixin {

    protected void scale(LivingEntity entity, PoseStack poseStack, float partialTick) {
        if (entity instanceof Dolphin dolphin && dolphin.isBaby()) {
            poseStack.scale(0.65F, 0.65F, 0.65F);
        }
    }
}
