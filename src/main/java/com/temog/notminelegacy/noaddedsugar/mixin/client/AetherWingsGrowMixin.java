package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.aetherteam.aether.client.renderer.entity.model.QuadrupedWingsModel;
import com.aetherteam.aether.entity.passive.WingedAnimal;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.AgeableMob;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Makes Aether flying-mob baby wings <em>grow</em> with age. The renderer's wings layer
 * ({@code QuadrupedWingsLayer}) renders {@code QuadrupedWingsModel} on top of the body for any winged
 * animal (FlyingCow, Phyg, etc.); for babies, this scales the four wing parts down at their root pivots
 * — so the wings appear small + still attached to the body — then interpolates back to full size as the
 * baby ages.
 *
 * <p>{@code AgeableMob.getAge()} returns negative ticks until adulthood (typically {@code -24000} at
 * birth, {@code 0} when grown). Wings interpolate from 30% (just born) to 100% (adult). The part-level
 * {@code xScale}/{@code yScale}/{@code zScale} scale around each part's own pivot, so the wings shrink
 * inward toward where they attach to the body — no floating wing stubs. Gated {@code aether};
 * {@code remap = false}.
 */
@Mixin(value = QuadrupedWingsModel.class, remap = false)
public abstract class AetherWingsGrowMixin {

    @Inject(
            method = "setupAnim(Lcom/aetherteam/aether/entity/passive/WingedAnimal;FFFFF)V",
            at = @At("TAIL"), remap = false)
    private void noAddedSugar$babyWingsGrow(WingedAnimal entity, float limbSwing, float limbSwingAmount,
                                            float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (!entity.isBaby()) {
            return;
        }
        int age = ((AgeableMob) entity).getAge();
        // age = -24000 at birth, 0 at adult; progress 0 → 1
        float progress = Math.max(0.0F, Math.min(1.0F, 1.0F + age / 24000.0F));
        float scale = 0.3F + 0.7F * progress;
        QuadrupedWingsModel self = (QuadrupedWingsModel) (Object) this;
        noAddedSugar$applyScale(self.leftWingInner, scale);
        noAddedSugar$applyScale(self.leftWingOuter, scale);
        noAddedSugar$applyScale(self.rightWingInner, scale);
        noAddedSugar$applyScale(self.rightWingOuter, scale);
    }

    @org.spongepowered.asm.mixin.Unique
    private static void noAddedSugar$applyScale(ModelPart part, float scale) {
        part.xScale = scale;
        part.yScale = scale;
        part.zScale = scale;
    }
}
