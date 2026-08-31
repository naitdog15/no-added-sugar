package com.temog.notminelegacy.noaddedsugar.mixin.client;

import net.minecraft.client.renderer.entity.CatRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Cat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashMap;
import java.util.Map;

/**
 * Gives baby cats the new vanilla (26.1.2) per-variant baby texture, matching the baby feline model
 * swap. 1.20.1 {@code Cat.getResourceLocation()} returns the variant's adult texture
 * ({@code minecraft:textures/entity/cat/<stem>.png}); this maps each of the 11 vanilla variants to
 * {@code noaddedsugar:textures/entity/cat/cat_<stem>_baby.png}. Unknown (modded) variants fall through
 * to the adult texture. The collar overlay is handled separately by {@code CatCollarBabyMixin}.
 */
@Mixin(value = CatRenderer.class, priority = 400)
public abstract class CatBabyTextureMixin {

    @org.spongepowered.asm.mixin.Unique
    private static final Map<ResourceLocation, ResourceLocation> NAS_CAT_BABY = noAddedSugar$build();

    @org.spongepowered.asm.mixin.Unique
    private static Map<ResourceLocation, ResourceLocation> noAddedSugar$build() {
        Map<ResourceLocation, ResourceLocation> m = new HashMap<>();
        for (String stem : new String[]{"tabby", "black", "red", "siamese", "british_shorthair",
                "calico", "persian", "ragdoll", "white", "jellie", "all_black"}) {
            m.put(new ResourceLocation("textures/entity/cat/" + stem + ".png"),
                    new ResourceLocation("noaddedsugar", "textures/entity/cat/cat_" + stem + "_baby.png"));
        }
        return Map.copyOf(m);
    }

    @Inject(
            method = "getTextureLocation(Lnet/minecraft/world/entity/animal/Cat;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyCatTexture(Cat cat, CallbackInfoReturnable<ResourceLocation> cir) {
        if (!cat.isBaby()) {
            return;
        }
        ResourceLocation baby = NAS_CAT_BABY.get(cat.getResourceLocation());
        if (baby != null) {
            cir.setReturnValue(baby);
        }
    }
}
