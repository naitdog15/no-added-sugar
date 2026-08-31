package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.temog.notminelegacy.noaddedsugar.config.NoAddedSugarConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import twilightforest.entity.passive.DwarfRabbit;
import twilightforest.init.custom.DwarfRabbitVariant;

/**
 * Two additions to Twilight Forest DwarfRabbit breeding:
 *
 * <p><b>1. Food item</b> — {@code isFood} injected at HEAD to accept Torchberries, unlocking
 * the vanilla Animal breeding cycle.
 *
 * <p><b>2. Variant inheritance</b> — {@code getBreedOffspring} injected at RETURN.
 * Same variant × same → offspring inherits; different variants → 50/50 between each parent's.
 *
 * <p>Baby movement-speed scaling lives in {@link DwarfRabbitBabySpeedMixin} — {@code setAge} is
 * inherited from {@code AgeableMob} (not overridden by DwarfRabbit), so it must be injected on the
 * declaring class rather than here. Gated on {@code twilightforest} by the mixin plugin.
 */
@Mixin(DwarfRabbit.class)
public class DwarfRabbitBreedingMixin {

    private static final ResourceLocation TORCHBERRIES =
            new ResourceLocation("twilightforest", "torchberries");

    @Inject(method = "isFood", at = @At("HEAD"), cancellable = true)
    private void nas$torchberriesBreedDwarfRabbit(ItemStack stack,
                                                   CallbackInfoReturnable<Boolean> cir) {
        if (!NoAddedSugarConfig.DWARF_RABBIT_ENHANCEMENTS_ENABLED.get()) return;
        if (TORCHBERRIES.equals(ForgeRegistries.ITEMS.getKey(stack.getItem()))) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getBreedOffspring", at = @At("RETURN"))
    private void nas$inheritVariant(ServerLevel level, AgeableMob partner,
                                     CallbackInfoReturnable<AgeableMob> cir) {
        if (!NoAddedSugarConfig.DWARF_RABBIT_ENHANCEMENTS_ENABLED.get()) return;
        AgeableMob offspring = cir.getReturnValue();
        if (!(offspring instanceof DwarfRabbit kit)) return;
        if (!(partner instanceof DwarfRabbit otherParent)) return;

        DwarfRabbit self = (DwarfRabbit) (Object) this;
        DwarfRabbitVariant variantA = self.getBunnyType();
        DwarfRabbitVariant variantB = otherParent.getBunnyType();

        DwarfRabbitVariant chosen = variantA.equals(variantB)
                ? variantA
                : (level.random.nextBoolean() ? variantA : variantB);

        kit.setBunnyType(DwarfRabbitVariant.getVariantId(chosen));
    }
}
