package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.temog.notminelegacy.noaddedsugar.config.NoAddedSugarConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import twilightforest.entity.passive.DwarfRabbit;

/**
 * Torchberries as Twilight Forest DwarfRabbit breeding food — {@code isFood} injected at HEAD to
 * accept Torchberries, unlocking the vanilla Animal breeding cycle.
 *
 * <p>Variant inheritance ({@code getBreedOffspring}) lives in the sibling
 * {@link DwarfRabbitBreedOffspringMixin} — {@code isFood} is declared (abstractly) on vanilla
 * {@code Animal}, but {@code getBreedOffspring} is declared one level up on {@code AgeableMob}
 * (Animal itself doesn't override it — DwarfRabbit does, directly), so Mixin needs two separate
 * mixins targeting the two different vanilla ancestor classes it's reached through. Dispatches
 * onto {@code Animal} with an {@code instanceof DwarfRabbit} guard rather than targeting the
 * modded {@code DwarfRabbit} class directly — Mixin's refmap annotation processor does not
 * generate coverage for a vanilla-inherited method reached through ANY reference (string or
 * class-literal) to a third-party class, even when the third-party class overrides that method
 * itself.
 *
 * <p>Baby movement-speed scaling lives in {@link DwarfRabbitBabySpeedMixin} — {@code setAge} is
 * inherited from {@code AgeableMob} (not overridden by DwarfRabbit), so it must be injected on the
 * declaring class rather than here. Gated on {@code twilightforest} by the mixin plugin.
 */
@Mixin(Animal.class)
public class DwarfRabbitBreedingMixin {

    private static final ResourceLocation TORCHBERRIES =
            new ResourceLocation("twilightforest", "torchberries");

    @Inject(method = "isFood", at = @At("HEAD"), cancellable = true)
    private void nas$torchberriesBreedDwarfRabbit(ItemStack stack,
                                                   CallbackInfoReturnable<Boolean> cir) {
        if (!(((Object) this) instanceof DwarfRabbit)) return;
        if (!NoAddedSugarConfig.DWARF_RABBIT_ENHANCEMENTS_ENABLED.get()) return;
        if (TORCHBERRIES.equals(ForgeRegistries.ITEMS.getKey(stack.getItem()))) {
            cir.setReturnValue(true);
        }
    }
}
