package com.temog.notminelegacy.noaddedsugar.client.model;

import com.starfish_studios.naturalist.common.entity.Bear;
import com.temog.notminelegacy.buildingbridges.compat.naturalist.IBearTameCompanion;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

/**
 * GeckoLib model for the Naturalist Bear cub. Points at our own geo/animation
 * resource files so the cub has chibi proportions and its own animation timings,
 * while the Bear entity's existing animation controllers (eat, walk, sit, etc.)
 * still drive which animation plays — they look up animations by name from our
 * {@code bear_baby.animation.json}, so every state the adult responds to works
 * on the cub without any additional controller registration.
 */
@OnlyIn(Dist.CLIENT)
public class BabyBearModel extends GeoModel<Bear> {

    private static final ResourceLocation MODEL =
            new ResourceLocation("noaddedsugar", "geo/entity/bear/bear_baby.geo.json");
    private static final ResourceLocation TEXTURE =
            new ResourceLocation("noaddedsugar", "textures/entity/bear/bear_baby.png");
    private static final ResourceLocation TEXTURE_ANGRY =
            new ResourceLocation("noaddedsugar", "textures/entity/bear/bear_baby_angry.png");
    private static final ResourceLocation TEXTURE_BERRIES =
            new ResourceLocation("noaddedsugar", "textures/entity/bear/bear_baby_berries.png");
    private static final ResourceLocation TEXTURE_SLEEP =
            new ResourceLocation("noaddedsugar", "textures/entity/bear/bear_baby_sleep.png");
    private static final ResourceLocation ANIMATIONS =
            new ResourceLocation("noaddedsugar", "animations/bear_baby.animation.json");

    @Override
    public ResourceLocation getModelResource(Bear bear) { return MODEL; }

    @Override
    public ResourceLocation getTextureResource(Bear bear) {
        // Enraged (temper LOCKED) cubs always show the angry texture, like adults.
        boolean enraged = (bear instanceof com.temog.notminelegacy.buildingbridges.compat.naturalist.IBearTameCompanion t)
                && t.buildingbridges$isTemperLocked();
        if (bear.isAngry() || enraged) return TEXTURE_ANGRY;
        if (bear.isSleeping()) return TEXTURE_SLEEP;
        boolean isEatingBerries = bear.isEating() && bear.getMainHandItem().is(Items.SWEET_BERRIES);
        boolean isBerried = bear instanceof IBearTameCompanion t && t.buildingbridges$isBerried();
        if (isEatingBerries || isBerried) return TEXTURE_BERRIES;
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(Bear bear) { return ANIMATIONS; }

    /**
     * Guarantees the cub's eat animation. The GeckoLib eat <em>controller</em>
     * ({@code eatPredicate}) does not reliably engage through the cub's bespoke renderer,
     * so the eating pose was frequently never shown even though the bear was eating.
     * Here we apply the pose directly whenever {@link Bear#isEating()} — sit back on the
     * haunches, fold the hind legs, raise both front paws to the mouth with a chewing bob,
     * and tip the head down toward the paws. Mirrors {@code bear_baby.animation.json}'s
     * {@code eat} keyframes exactly. setCustomAnimations runs after the controllers, so this
     * wins over (or stands in for) the controller pose. Only touches bones while eating.
     */
    @Override
    public void setCustomAnimations(Bear bear, long instanceId, AnimationState<Bear> animationState) {
        super.setCustomAnimations(bear, instanceId, animationState); // head look-at when not eating

        // Beehive raid: raise the RIGHT PAW up to the hive and press/scratch forward onto the
        // block in a repeating motion — driven by the synced IS_RAIDING flag (set by the raid goal).
        // Eating takes precedence (checked first), so a cub that finishes a raid and starts eating
        // the dropped honeycomb switches cleanly to the eat pose. CubRenderer.renderRecursively
        // skips its walk-swing on the arms while raiding so this pose survives to the buffer.
        // The head is left to the look-controller — an added downward tilt read as snouting the
        // block rather than pawing it; the raised paw is the sole gesture.
        if (!bear.isEating()) {
            if (bear instanceof IBearTameCompanion tame && tame.buildingbridges$isRaiding()) {
                float DEG = Mth.DEG_TO_RAD;
                float press = Mth.cos(bear.tickCount * 0.35f); // -1 .. 1, ~1.1 Hz
                CoreGeoBone pawArm = getAnimationProcessor().getBone("right_arm");
                if (pawArm != null) {
                    // rotX ≈ -90 points the arm straight forward; ±25° taps the paw onto the block.
                    pawArm.setRotX((-90f + press * 25f) * DEG);
                    pawArm.setRotY(-7f * DEG);  // slight inward so the paw centers in front
                    pawArm.setPosY(1.5f);       // lift to hive height (no longer hangs at the belly)
                    pawArm.setPosZ(-4f);        // reach forward onto the block
                }
            }
            return;
        }

        // ~4 Hz chewing bob, matching the animation's cos(anim_time * 1440°) term.
        float armBob  = Mth.cos(bear.tickCount * 1.26f) * 8f;   // degrees
        float headBob = Mth.cos(bear.tickCount * 1.26f) * -5f;  // degrees
        float DEG = Mth.DEG_TO_RAD;

        CoreGeoBone body     = getAnimationProcessor().getBone("body");
        CoreGeoBone head     = getAnimationProcessor().getBone("head");
        CoreGeoBone rightArm = getAnimationProcessor().getBone("right_arm");
        CoreGeoBone leftArm  = getAnimationProcessor().getBone("left_arm");
        CoreGeoBone rightLeg = getAnimationProcessor().getBone("right_leg");
        CoreGeoBone leftLeg  = getAnimationProcessor().getBone("left_leg");

        // Body: slight tilt + small drop. Cub geometry is compact so the adult's -1.5 drop
        // pulled the body clear away from the legs; -0.5 keeps them visually attached.
        if (body != null)     { body.setRotX(-20f * DEG); body.setPosY(-0.5f); }
        // Back legs: fold partway under body. Raised slightly (+0.5Y) so the top of the
        // folded leg tracks the body's lowered rear edge.
        if (rightLeg != null) { rightLeg.setRotX(-75f * DEG); rightLeg.setPosY(0.5f); rightLeg.setPosZ(0.3f); }
        if (leftLeg != null)  { leftLeg.setRotX(-75f * DEG);  leftLeg.setPosY(0.5f);  leftLeg.setPosZ(0.3f); }
        // Front arms: PosZ=-8 shifts the arm pivot to z≈-12.5; after -95° rotation the
        // paw tip reaches z≈-10 (the head face) so it appears in front of rather than
        // behind the head. PosY raised to 1.0 so the paw sits at snout height.
        if (rightArm != null) { rightArm.setRotX((-95f + armBob) * DEG); rightArm.setRotY(-10f * DEG); rightArm.setPosY(1.0f); rightArm.setPosZ(-8f); }
        if (leftArm != null)  { leftArm.setRotX((-95f + armBob) * DEG);  leftArm.setRotY(10f * DEG);   leftArm.setPosY(1.0f);  leftArm.setPosZ(-8f); }
        if (head != null)     { head.setRotX((35f + headBob) * DEG); }
    }
}
