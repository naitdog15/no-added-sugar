package com.temog.notminelegacy.noaddedsugar.mixin.client;

import net.minecraft.client.renderer.entity.LlamaRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.horse.Llama;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby llamas the new vanilla per-coat baby texture, matching the baby llama model swap. The
 * four coat variants (creamy/white/brown/gray) are plain vanilla — each ships a dedicated baby
 * texture in 26.x. Selection mirrors {@code LlamaRenderer.getTextureLocation} (by {@code getVariant}).
 */
@Mixin(value = LlamaRenderer.class, priority = 400)
public abstract class LlamaBabyTextureMixin {

    private static final ResourceLocation NAS_CREAMY =
            new ResourceLocation("noaddedsugar", "textures/entity/llama/llama_creamy_baby.png");
    private static final ResourceLocation NAS_WHITE =
            new ResourceLocation("noaddedsugar", "textures/entity/llama/llama_white_baby.png");
    private static final ResourceLocation NAS_BROWN =
            new ResourceLocation("noaddedsugar", "textures/entity/llama/llama_brown_baby.png");
    private static final ResourceLocation NAS_GRAY =
            new ResourceLocation("noaddedsugar", "textures/entity/llama/llama_gray_baby.png");

    @Inject(
            method = "getTextureLocation(Lnet/minecraft/world/entity/animal/horse/Llama;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyLlamaTexture(Llama llama, CallbackInfoReturnable<ResourceLocation> cir) {
        if (!llama.isBaby()) {
            return;
        }
        ResourceLocation texture;
        switch (llama.getVariant()) {
            case WHITE:
                texture = NAS_WHITE;
                break;
            case BROWN:
                texture = NAS_BROWN;
                break;
            case GRAY:
                texture = NAS_GRAY;
                break;
            case CREAMY:
            default:
                texture = NAS_CREAMY;
                break;
        }
        cir.setReturnValue(texture);
    }
}
