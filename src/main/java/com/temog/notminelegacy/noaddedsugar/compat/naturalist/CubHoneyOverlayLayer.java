package com.temog.notminelegacy.noaddedsugar.compat.naturalist;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.starfish_studios.naturalist.common.entity.Bear;
import com.temog.notminelegacy.buildingbridges.compat.naturalist.IBearTameCompanion;
import com.temog.notminelegacy.buildingbridges.compat.naturalist.NaturalistBearDevourHoneyGoal;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Translucent honey-smear overlay for Naturalist Bear cubs.
 *
 * Re-renders the cub's full GeckoLib mesh with {@code bear_baby_honey_overlay.png} —
 * a texture that is transparent everywhere except the UV regions covering:
 *   - the snout area          (cubs get honey all over their face)
 *   - the inner half of both front paws
 *   - roughly a quarter of the side/underbelly   (cubs are messier than adults)
 *
 * Texture path: noaddedsugar:textures/entity/bear/bear_baby_honey_overlay.png
 * UV reference: bear_baby.geo.json — match face UVs in the geo to this texture atlas.
 *
 * Reveal timing is tracked entirely client-side so honey NEVER shows before the eat is
 * underway (the server IS_HONEYED flag is set at eat start and would otherwise leak honey
 * in before the animation, and linger from a previous meal). Per entity:
 *   - record tickCount when an eat-with-honey begins;
 *   - once {@link #EAT_HALFWAY_TICKS} have elapsed (≈ halfway through a ~30-tick chew),
 *     reveal honey and (re)arm a {@link #LINGER_TICKS} window;
 *   - keep showing until that window expires, so the smear persists ~30 s after the meal.
 * Honey therefore appears strictly from the halfway mark and never before.
 *
 * Mirrors BearHoneySnoutLayer (adult) in style/render-type but uses the cub-proportioned
 * geo, a more generous smear area, and this halfway reveal (the adult shows from eat start).
 */
public class CubHoneyOverlayLayer<T extends Bear> extends GeoRenderLayer<T> {

    @SuppressWarnings("removal")
    private static final ResourceLocation OVERLAY =
        new ResourceLocation("noaddedsugar", "textures/entity/bear/bear_baby_honey_overlay.png");

    /** Ticks into an eat before honey appears (~halfway through a ~30-tick chew). */
    private static final int EAT_HALFWAY_TICKS = 15;
    /** How long the smear lingers after the last past-halfway eating tick (~90 s). */
    private static final int LINGER_TICKS = 1800;

    /** entityId → tickCount when the current eat started. Cleared when not eating. */
    private static final Map<Integer, Integer> EAT_START_TICK = new ConcurrentHashMap<>();
    /** entityId → tickCount until which honey stays visible (reveal + lingering window). */
    private static final Map<Integer, Integer> REVEAL_UNTIL_TICK = new ConcurrentHashMap<>();
    /** entityId → last-seen IS_HONEYED value, for rising-edge raid/reload reveal detection. */
    private static final Map<Integer, Boolean> HONEYED_PREV = new ConcurrentHashMap<>();

    public CubHoneyOverlayLayer(GeoRenderer<T> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, T animatable, BakedGeoModel bakedModel,
            RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer,
            float partialTick, int packedLight, int packedOverlay) {

        int id  = animatable.getId();
        int now = animatable.tickCount;

        boolean eatingHoney = animatable.isEating()
                && animatable.getMainHandItem().is(NaturalistBearDevourHoneyGoal.BEAR_HONEY_ITEMS);

        if (eatingHoney) {
            Integer prev = EAT_START_TICK.putIfAbsent(id, now);
            int start = (prev == null) ? now : prev;
            if (now - start >= EAT_HALFWAY_TICKS) {
                // Past halfway — reveal now and keep showing through the lingering window.
                REVEAL_UNTIL_TICK.put(id, now + LINGER_TICKS);
            }
        } else {
            EAT_START_TICK.remove(id);
        }

        // Raid / NBT-reload reveal: honey can be granted WITHOUT an eat animation — a hive raid
        // calls triggerHoneyed() directly, and a chunk reload restores IS_HONEYED. The eat path
        // above only fires while holding a honey item, so detect the rising edge of IS_HONEYED
        // while the cub is NOT eating and arm the same linger window. During hand-eating the flag
        // also rises, but WHILE eating, so the !eatingHoney guard preserves the deliberate
        // halfway-delay reveal for that path.
        boolean honeyedNow  = (animatable instanceof IBearTameCompanion ht) && ht.buildingbridges$isHoneyed();
        boolean honeyedPrev = HONEYED_PREV.getOrDefault(id, Boolean.FALSE);
        HONEYED_PREV.put(id, honeyedNow);
        if (honeyedNow && !honeyedPrev && !eatingHoney) {
            REVEAL_UNTIL_TICK.put(id, now + LINGER_TICKS);
        }

        // Soap wash: server cleared IS_HONEYED externally — immediately dismiss the linger window.
        if (!eatingHoney && REVEAL_UNTIL_TICK.containsKey(id)
                && animatable instanceof IBearTameCompanion tame
                && !tame.buildingbridges$isHoneyed()) {
            REVEAL_UNTIL_TICK.remove(id);
            return;
        }

        Integer until = REVEAL_UNTIL_TICK.get(id);
        boolean show = until != null && now < until;
        if (until != null && now >= until) REVEAL_UNTIL_TICK.remove(id);
        if (!show) return;

        RenderType overlayType   = RenderType.entityTranslucentCull(OVERLAY);
        VertexConsumer overlayBuf = bufferSource.getBuffer(overlayType);

        renderer.reRender(bakedModel, poseStack, bufferSource, animatable,
            overlayType, overlayBuf, partialTick, packedLight, packedOverlay,
            1f, 1f, 1f, 1f);
    }
}
