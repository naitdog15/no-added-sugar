package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.temog.notminelegacy.noaddedsugar.config.NoAddedSugarConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import twilightforest.entity.passive.DwarfRabbit;
import twilightforest.init.custom.DwarfRabbitVariant;

/**
 * Sibling of {@link DwarfRabbitBreedingMixin} — see its javadoc for the full rationale. This half
 * handles {@code getBreedOffspring}.
 *
 * <p>Unlike {@code isFood} (concrete on {@code Animal}), {@code getBreedOffspring} is {@code
 * abstract} all the way down to {@code AgeableMob} — {@code Animal} itself doesn't override it
 * either, only each concrete species class does (Cow, Pig, Sheep, ...), and none of those is
 * DwarfRabbit's ancestor. There is therefore no concrete vanilla class to retarget the injection
 * to at all: {@code @Mixin(AgeableMob.class)} compiles and passes refmap generation fine, but
 * fails at apply time ("failed injection check, (0/1) succeeded") because an abstract method has
 * no method body to inject a callback into.
 *
 * <p>The only class with an actual implementation is {@link DwarfRabbit} itself, so this targets
 * it directly with {@code remap = false} (bypassing refmap resolution entirely) using the literal
 * on-disk method name — confirmed via {@code javap} against the staged
 * {@code twilightforest-*-universal.jar}, whose exact-vanilla-signature method overrides are
 * shipped under their searge (intermediate, {@code m_xxxxx_}) names rather than official ones
 * (unlike this mod's own compiled output). Searge names are stable for the lifetime of the 1.20.1
 * mapping set, so this isn't as fragile as it looks. Same technique as the {@code
 * getTextureLocation}/{@code render} injections in the client-side texture/collar/layer mixins
 * (e.g. {@code FoxhoundBabyTextureMixin}), which also use {@code remap = false} with a literal
 * descriptor against a third-party target class.
 *
 * <p>Same variant × same → offspring inherits; different variants → 50/50 between each parent's.
 */
@Mixin(value = DwarfRabbit.class, remap = false)
public class DwarfRabbitBreedOffspringMixin {

    @Inject(
            method = "m_142606_(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/AgeableMob;)Lnet/minecraft/world/entity/AgeableMob;",
            at = @At("RETURN"))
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
