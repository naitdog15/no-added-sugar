package com.temog.notminelegacy.noaddedsugar.mixin.client;

import net.minecraft.resources.ResourceLocation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.violetmoon.quark.content.mobs.client.render.entity.ShibaRenderer;
import org.violetmoon.quark.content.mobs.entity.Shiba;

/**
 * Gives baby Quark Shibas the detailed chibi-shiba texture (per-face remap of the real adult shiba art;
 * see {@code gen_shiba_baby.py}). Replicates {@code ShibaRenderer.getTextureLocation}'s selection: named
 * "doge" → doge; else {@code abs(UUID.lsb) % 200 == 0} → rare; else {@code % 3} → shiba0/1/2. Gated on
 * {@code quark}; {@code remap = false} (mod-class method + mod-typed parameter).
 */
@Mixin(value = ShibaRenderer.class, remap = false)
public abstract class ShibaBabyTextureMixin {

    @Unique
    private static final ResourceLocation[] NAS_SHIBA_BASES = {
            nas$tex("shiba0_baby"), nas$tex("shiba1_baby"), nas$tex("shiba2_baby")};
    @Unique
    private static final ResourceLocation NAS_SHIBA_RARE = nas$tex("shiba_rare_baby");
    @Unique
    private static final ResourceLocation NAS_SHIBA_DOGE = nas$tex("shiba_doge_baby");

    @Unique
    private static ResourceLocation nas$tex(String name) {
        return new ResourceLocation("noaddedsugar", "textures/entity/shiba/" + name + ".png");
    }

    @Inject(
            method = "getTextureLocation(Lorg/violetmoon/quark/content/mobs/entity/Shiba;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void noAddedSugar$babyShibaTexture(Shiba entity, CallbackInfoReturnable<ResourceLocation> cir) {
        if (!entity.isBaby()) {
            return;
        }
        if (entity.hasCustomName() && entity.getCustomName().getString().trim().equalsIgnoreCase("doge")) {
            cir.setReturnValue(NAS_SHIBA_DOGE);
            return;
        }
        long least = Math.abs(entity.getUUID().getLeastSignificantBits());
        if (least % 200L == 0L) {
            cir.setReturnValue(NAS_SHIBA_RARE);
        } else {
            cir.setReturnValue(NAS_SHIBA_BASES[(int) (least % NAS_SHIBA_BASES.length)]);
        }
    }
}
