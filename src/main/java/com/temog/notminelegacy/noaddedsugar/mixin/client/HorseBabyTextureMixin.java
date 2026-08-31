package com.temog.notminelegacy.noaddedsugar.mixin.client;

import net.minecraft.client.renderer.entity.HorseRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.horse.Horse;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby horses the new vanilla per-coat baby texture, matching the baby horse model swap. The
 * seven coats are plain vanilla; each ships a dedicated baby texture in 26.x. Selection mirrors
 * {@code HorseRenderer.getTextureLocation} (by {@code getVariant}). Markings are handled separately
 * by {@code HorseBabyMarkingMixin}.
 */
@Mixin(value = HorseRenderer.class, priority = 400)
public abstract class HorseBabyTextureMixin {

    private static final String DIR = "textures/entity/horse/";

    private static final ResourceLocation NAS_WHITE = nas("horse_white_baby");
    private static final ResourceLocation NAS_CREAMY = nas("horse_creamy_baby");
    private static final ResourceLocation NAS_CHESTNUT = nas("horse_chestnut_baby");
    private static final ResourceLocation NAS_BROWN = nas("horse_brown_baby");
    private static final ResourceLocation NAS_BLACK = nas("horse_black_baby");
    private static final ResourceLocation NAS_GRAY = nas("horse_gray_baby");
    private static final ResourceLocation NAS_DARK_BROWN = nas("horse_darkbrown_baby");

    private static ResourceLocation nas(String name) {
        return new ResourceLocation("noaddedsugar", DIR + name + ".png");
    }

    @Inject(
            method = "getTextureLocation(Lnet/minecraft/world/entity/animal/horse/Horse;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyHorseTexture(Horse horse, CallbackInfoReturnable<ResourceLocation> cir) {
        if (!horse.isBaby()) {
            return;
        }
        ResourceLocation texture;
        switch (horse.getVariant()) {
            case CREAMY:
                texture = NAS_CREAMY;
                break;
            case CHESTNUT:
                texture = NAS_CHESTNUT;
                break;
            case BROWN:
                texture = NAS_BROWN;
                break;
            case BLACK:
                texture = NAS_BLACK;
                break;
            case GRAY:
                texture = NAS_GRAY;
                break;
            case DARK_BROWN:
                texture = NAS_DARK_BROWN;
                break;
            case WHITE:
            default:
                texture = NAS_WHITE;
                break;
        }
        cir.setReturnValue(texture);
    }
}
