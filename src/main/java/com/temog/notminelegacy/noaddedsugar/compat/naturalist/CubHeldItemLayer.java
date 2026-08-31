package com.temog.notminelegacy.noaddedsugar.compat.naturalist;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.starfish_studios.naturalist.common.entity.Bear;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.BlockAndItemGeoLayer;

/**
 * Renders the bear cub's held food item at the {@code rightItem} bone while it eats.
 *
 * <p>This MUST be a render layer rather than an inline {@code renderStatic} call inside
 * {@link CubRenderer#renderRecursively}: GeckoLib invokes layer {@code renderForBone}
 * <em>after</em> the bone's matrix is prepped (so the item lands at the bone, not its
 * parent), and — crucially — the trailing {@code bufferSource.getBuffer(renderType)}
 * re-begins the model's vertex batch after {@code renderStatic} switched it. Without that
 * restore the cub's remaining geometry was lost and the whole model vanished mid-chew.
 * This mirrors the adult {@code BearHoneyItemLayer} pattern exactly.
 *
 * <p>Honey bottle is drawn in GROUND context (upright, cap at +Y) plus a pitch so the cap
 * faces the mouth; other foods use THIRD_PERSON_RIGHT_HAND. Tune {@link #HONEY_BOTTLE_PITCH_DEG}.
 */
public class CubHeldItemLayer extends BlockAndItemGeoLayer<Bear> {

    /** Pitch (deg about local X) so a held honey bottle's cap points toward the mouth. */
    private static final float HONEY_BOTTLE_PITCH_DEG = -90f;

    public CubHeldItemLayer(GeoRenderer<Bear> renderer) {
        super(renderer);
    }

    @Override
    protected ItemStack getStackForBone(GeoBone bone, Bear bear) {
        return "rightItem".equals(bone.getName()) && bear.isEating()
                ? bear.getMainHandItem()
                : ItemStack.EMPTY;
    }

    @Override
    protected ItemDisplayContext getTransformTypeForStack(GeoBone bone, ItemStack stack, Bear bear) {
        return stack.is(Items.HONEY_BOTTLE)
                ? ItemDisplayContext.GROUND
                : ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
    }

    @Override
    public void renderForBone(PoseStack poseStack, Bear bear, GeoBone bone, RenderType renderType,
            MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick,
            int packedLight, int packedOverlay) {
        ItemStack stack = getStackForBone(bone, bear);
        if (stack.isEmpty()) return;

        poseStack.pushPose();
        // Re-centre at the bone pivot (undo GeckoLib's translateAwayFromPivotPoint).
        poseStack.translate(bone.getPivotX() / 16f, bone.getPivotY() / 16f, bone.getPivotZ() / 16f);

        ItemDisplayContext ctx = getTransformTypeForStack(bone, stack, bear);
        if (stack.is(Items.HONEY_BOTTLE)) {
            // GROUND keeps the bottle upright (cap +Y); pitch it so the cap meets the mouth.
            poseStack.mulPose(Axis.XP.rotationDegrees(HONEY_BOTTLE_PITCH_DEG));
        }
        Minecraft.getInstance().getItemRenderer().renderStatic(
                bear, stack, ctx, false, poseStack, bufferSource,
                bear.level(), packedLight, packedOverlay, bear.getId());

        // Restore the model's batch so the rest of the cub still renders. Without this the
        // renderStatic above leaves the model's BufferBuilder switched out and the body vanishes.
        bufferSource.getBuffer(renderType);
        poseStack.popPose();
    }
}
