package com.temog.notminelegacy.noaddedsugar.mixin.common;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.ForgeRegistries;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Names baby animals after their young: wolf→"Puppy", cat→"Kitten", horse→"Foal", pig→"Piglet",
 * chicken→"Chick" (the same {@code getTypeName} mechanism as the baby sniffer "Snifflet"). Feeds the
 * display name (name tags, death messages, hover text) when there is no custom name, so babies read with
 * their young name while adults keep the species name and custom-named ones keep their name. Guarded to
 * the <em>exact</em> vanilla type so Quark Foxhounds/Shibas (Wolf/Tamable subclasses), ocelots, and
 * donkeys/mules are not renamed. (The pig/chicken rename is independent of the variant-gated baby
 * models — every baby pig/chicken is named, even without a variant source.)
 */
@Mixin(Entity.class)
public abstract class BabyNameMixin {

    @Inject(method = "getTypeName", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyName(CallbackInfoReturnable<Component> cir) {
        Entity self = (Entity) (Object) this;
        if (!(self instanceof LivingEntity living) || !living.isBaby()) {
            return;
        }
        EntityType<?> type = self.getType();
        if (type == EntityType.WOLF) {
            cir.setReturnValue(Component.translatable("entity.noaddedsugar.puppy"));
        } else if (type == EntityType.CAT) {
            cir.setReturnValue(Component.translatable("entity.noaddedsugar.kitten"));
        } else if (type == EntityType.HORSE) {
            cir.setReturnValue(Component.translatable("entity.noaddedsugar.foal"));
        } else if (type == EntityType.PIG) {
            cir.setReturnValue(Component.translatable("entity.noaddedsugar.piglet"));
        } else if (type == EntityType.CHICKEN) {
            cir.setReturnValue(Component.translatable("entity.noaddedsugar.chick"));
        } else {
            // Mod entities — checked by registry key so mod classes are never loaded when the mod is absent.
            ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(type);
            if (key == null) return;
            if ("naturalist".equals(key.getNamespace()) && "duck".equals(key.getPath())) {
                cir.setReturnValue(Component.translatable("entity.noaddedsugar.duckling"));
            } else if ("naturalist".equals(key.getNamespace()) && "bear".equals(key.getPath())) {
                cir.setReturnValue(Component.translatable("entity.noaddedsugar.bear_cub"));
            } else if ("quark".equals(key.getNamespace())) {
                if ("foxhound".equals(key.getPath())) {
                    cir.setReturnValue(Component.translatable("entity.noaddedsugar.foxcub"));
                } else if ("shiba".equals(key.getPath())) {
                    cir.setReturnValue(Component.translatable("entity.noaddedsugar.puppy"));
                }
            }
        }
    }
}
