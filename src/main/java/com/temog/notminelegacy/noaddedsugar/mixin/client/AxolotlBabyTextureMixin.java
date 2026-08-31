package com.temog.notminelegacy.noaddedsugar.mixin.client;

import net.minecraft.client.renderer.entity.AxolotlRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.axolotl.Axolotl;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby axolotls the new vanilla per-variant baby texture, matching the baby axolotl model swap.
 * Selection mirrors {@code AxolotlRenderer.getTextureLocation} (by {@code getVariant}); the five color
 * morphs are plain vanilla. Cached as static finals (no per-frame allocation).
 */
@Mixin(value = AxolotlRenderer.class, priority = 400)
public abstract class AxolotlBabyTextureMixin {

    private static final ResourceLocation NAS_LUCY = nas("lucy");
    private static final ResourceLocation NAS_WILD = nas("wild");
    private static final ResourceLocation NAS_GOLD = nas("gold");
    private static final ResourceLocation NAS_CYAN = nas("cyan");
    private static final ResourceLocation NAS_BLUE = nas("blue");

    private static ResourceLocation nas(String variant) {
        return new ResourceLocation("noaddedsugar", "textures/entity/axolotl/axolotl_" + variant + "_baby.png");
    }

    @Inject(
            method = "getTextureLocation(Lnet/minecraft/world/entity/animal/axolotl/Axolotl;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyAxolotlTexture(Axolotl axolotl, CallbackInfoReturnable<ResourceLocation> cir) {
        if (!axolotl.isBaby()) {
            return;
        }
        ResourceLocation texture;
        switch (axolotl.getVariant()) {
            case WILD:
                texture = NAS_WILD;
                break;
            case GOLD:
                texture = NAS_GOLD;
                break;
            case CYAN:
                texture = NAS_CYAN;
                break;
            case BLUE:
                texture = NAS_BLUE;
                break;
            case LUCY:
            default:
                texture = NAS_LUCY;
                break;
        }
        cir.setReturnValue(texture);
    }
}
