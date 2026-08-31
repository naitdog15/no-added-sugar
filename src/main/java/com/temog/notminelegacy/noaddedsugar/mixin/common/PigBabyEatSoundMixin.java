package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.temog.notminelegacy.noaddedsugar.NoAddedSugarSounds;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Plays the baby-pig eat sound when a baby pig is fed. 1.20.1 pigs play no eat sound at all
 * (only actively-eating mobs like foxes/horses use {@code getEatingSound}); the new vanilla adds
 * {@code entity.baby_pig.eat} for fed babies, so this restores that.
 *
 * <p>{@code Animal.usePlayerItem} is the consume-food hook (called from {@code Animal.mobInteract}
 * when a baby is fed to grow). Played server-side only so the broadcast reaches every client once.
 */
@Mixin(Animal.class)
public abstract class PigBabyEatSoundMixin {

    @Inject(method = "usePlayerItem", at = @At("TAIL"))
    private void noAddedSugar$babyEat(Player player, InteractionHand hand, ItemStack stack, CallbackInfo ci) {
        if (((Object) this) instanceof Pig pig && pig.isBaby() && !pig.level().isClientSide()) {
            pig.playSound(NoAddedSugarSounds.PIG_BABY_EAT.get(), 1.0F, 1.0F);
        }
    }
}
