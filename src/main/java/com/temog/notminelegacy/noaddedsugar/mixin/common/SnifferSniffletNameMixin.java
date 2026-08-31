package com.temog.notminelegacy.noaddedsugar.mixin.common;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.sniffer.Sniffer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Names baby sniffers "Snifflet". {@code getTypeName} feeds the entity's display name (name tags,
 * death messages, hover text) when there's no custom name, so baby sniffers read as "Snifflet" while
 * adults stay "Sniffer" and custom-named sniffers keep their name.
 *
 * <p>Targets {@code Entity.getTypeName} (the only class that declares it) with a cheap
 * {@code instanceof} guard, so only baby sniffers are affected. The lang key
 * {@code entity.noaddedsugar.snifflet} provides the text.
 */
@Mixin(Entity.class)
public abstract class SnifferSniffletNameMixin {

    @Inject(method = "getTypeName", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$sniffletName(CallbackInfoReturnable<Component> cir) {
        if (((Object) this) instanceof Sniffer sniffer && sniffer.isBaby()) {
            cir.setReturnValue(Component.translatable("entity.noaddedsugar.snifflet"));
        }
    }
}
