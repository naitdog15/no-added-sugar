package com.temog.notminelegacy.noaddedsugar.mixin.client;

import net.minecraft.client.renderer.entity.PandaRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Panda;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby pandas the new vanilla per-gene baby texture, matching the baby panda model swap. The
 * seven genes are plain vanilla; each ships a dedicated baby texture in 26.x. Selection mirrors
 * {@code PandaRenderer.getTextureLocation} (by {@code getVariant}).
 */
@Mixin(value = PandaRenderer.class, priority = 400)
public abstract class PandaBabyTextureMixin {

    private static final String DIR = "textures/entity/panda/";

    private static final ResourceLocation NAS_NORMAL = nas("panda_baby");
    private static final ResourceLocation NAS_LAZY = nas("lazy_panda_baby");
    private static final ResourceLocation NAS_WORRIED = nas("worried_panda_baby");
    private static final ResourceLocation NAS_PLAYFUL = nas("playful_panda_baby");
    private static final ResourceLocation NAS_BROWN = nas("brown_panda_baby");
    private static final ResourceLocation NAS_WEAK = nas("weak_panda_baby");
    private static final ResourceLocation NAS_AGGRESSIVE = nas("aggressive_panda_baby");

    private static ResourceLocation nas(String name) {
        return new ResourceLocation("noaddedsugar", DIR + name + ".png");
    }

    @Inject(
            method = "getTextureLocation(Lnet/minecraft/world/entity/animal/Panda;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyPandaTexture(Panda panda, CallbackInfoReturnable<ResourceLocation> cir) {
        if (!panda.isBaby()) {
            return;
        }
        ResourceLocation texture;
        switch (panda.getVariant()) {
            case LAZY:
                texture = NAS_LAZY;
                break;
            case WORRIED:
                texture = NAS_WORRIED;
                break;
            case PLAYFUL:
                texture = NAS_PLAYFUL;
                break;
            case BROWN:
                texture = NAS_BROWN;
                break;
            case WEAK:
                texture = NAS_WEAK;
                break;
            case AGGRESSIVE:
                texture = NAS_AGGRESSIVE;
                break;
            case NORMAL:
            default:
                texture = NAS_NORMAL;
                break;
        }
        cir.setReturnValue(texture);
    }
}
