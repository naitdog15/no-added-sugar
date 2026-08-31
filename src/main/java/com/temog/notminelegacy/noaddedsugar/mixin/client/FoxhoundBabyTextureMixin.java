package com.temog.notminelegacy.noaddedsugar.mixin.client;

import net.minecraft.resources.ResourceLocation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.violetmoon.quark.content.mobs.client.render.entity.FoxhoundRenderer;
import org.violetmoon.quark.content.mobs.entity.Foxhound;

/**
 * Gives baby Quark Foxhounds a wolf-puppy-styled, variant-tinted texture (see {@code gen_foxhound_baby.py}).
 * Replicates {@code FoxhoundRenderer.getTextureLocation}'s selection: variant — {@code isBlue()} →
 * Soulhound (blue), else 1-in-256 by UUID → Basalt (black), else red; state — anger &gt; 0 → hostile,
 * else idle (sleeping reuses idle). Gated on {@code quark} by {@code NoAddedSugarMixinPlugin};
 * {@code remap = false} (mod-class method, mod-typed parameter).
 */
@Mixin(value = FoxhoundRenderer.class, remap = false)
public abstract class FoxhoundBabyTextureMixin {

    @org.spongepowered.asm.mixin.Unique
    private static final ResourceLocation NAS_RED_IDLE = nas$tex("red", "idle");
    @org.spongepowered.asm.mixin.Unique
    private static final ResourceLocation NAS_RED_HOSTILE = nas$tex("red", "hostile");
    @org.spongepowered.asm.mixin.Unique
    private static final ResourceLocation NAS_BLUE_IDLE = nas$tex("blue", "idle");
    @org.spongepowered.asm.mixin.Unique
    private static final ResourceLocation NAS_BLUE_HOSTILE = nas$tex("blue", "hostile");
    @org.spongepowered.asm.mixin.Unique
    private static final ResourceLocation NAS_BLACK_IDLE = nas$tex("black", "idle");
    @org.spongepowered.asm.mixin.Unique
    private static final ResourceLocation NAS_BLACK_HOSTILE = nas$tex("black", "hostile");

    @org.spongepowered.asm.mixin.Unique
    private static ResourceLocation nas$tex(String variant, String state) {
        return new ResourceLocation("noaddedsugar", "textures/entity/foxhound/" + variant + "_" + state + "_baby.png");
    }

    @Inject(
            method = "getTextureLocation(Lorg/violetmoon/quark/content/mobs/entity/Foxhound;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void noAddedSugar$babyFoxhoundTexture(Foxhound entity, CallbackInfoReturnable<ResourceLocation> cir) {
        if (!entity.isBaby()) {
            return;
        }
        boolean hostile = entity.getRemainingPersistentAngerTime() > 0;
        ResourceLocation tex;
        if (entity.isBlue()) {
            tex = hostile ? NAS_BLUE_HOSTILE : NAS_BLUE_IDLE;
        } else if (entity.getUUID().getMostSignificantBits() % 256L == 0L) {
            tex = hostile ? NAS_BLACK_HOSTILE : NAS_BLACK_IDLE;
        } else {
            tex = hostile ? NAS_RED_HOSTILE : NAS_RED_IDLE;
        }
        cir.setReturnValue(tex);
    }
}
