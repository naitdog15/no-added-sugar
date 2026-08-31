package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.temog.notminelegacy.noaddedsugar.client.NoAddedSugarClient;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyDwarfHareModel;
import com.temog.notminelegacy.noaddedsugar.client.model.DwarfHareModel;
import com.temog.notminelegacy.noaddedsugar.config.NoAddedSugarConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.ForgeRegistries;

import org.slf4j.Logger;
import com.mojang.logging.LogUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Swaps the DwarfHare geometry in for every Twilight Forest DwarfRabbit render call.
 * Babies get {@link BabyDwarfHareModel}; adults get {@link DwarfHareModel}. Both
 * redirect their texture to the noaddedsugar namespace so Twilight Forest's native
 * 32×32 bunnybrown.png cannot win resource-pack priority over our 64×32 atlases.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class DwarfRabbitModelSwapMixin {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceLocation DWARF_RABBIT_KEY = new ResourceLocation("twilightforest", "dwarf_rabbit");

    // ── adult textures ────────────────────────────────────────────────────────
    @Unique private static final ResourceLocation DWARF_HARE_BROWN = new ResourceLocation("noaddedsugar", "textures/entity/dwarf_hare/brown.png");
    @Unique private static final ResourceLocation DWARF_HARE_WHITE = new ResourceLocation("noaddedsugar", "textures/entity/dwarf_hare/white.png");
    @Unique private static final ResourceLocation DWARF_HARE_DUTCH = new ResourceLocation("noaddedsugar", "textures/entity/dwarf_hare/dutch.png");

    // ── baby textures ─────────────────────────────────────────────────────────
    @Unique private static final ResourceLocation BABY_DWARF_HARE_BROWN = new ResourceLocation("noaddedsugar", "textures/entity/dwarf_hare/baby_brown.png");
    @Unique private static final ResourceLocation BABY_DWARF_HARE_WHITE = new ResourceLocation("noaddedsugar", "textures/entity/dwarf_hare/baby_white.png");
    @Unique private static final ResourceLocation BABY_DWARF_HARE_DUTCH = new ResourceLocation("noaddedsugar", "textures/entity/dwarf_hare/baby_dutch.png");

    @Unique private static volatile DwarfHareModel     noaddedsugar$dwarfHareModel;
    @Unique private static volatile BabyDwarfHareModel noaddedsugar$babyDwarfHareModel;

    @Unique
    private static final ThreadLocal<Deque<EntityModel<?>>> noaddedsugar$dwarfRabbitModelStack =
            ThreadLocal.withInitial(ArrayDeque::new);

    // ── model swap ────────────────────────────────────────────────────────────

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD")
    )
    private void noaddedsugar$swapDwarfRabbitModel(
            LivingEntity entity, float entityYaw, float partialTick,
            PoseStack poseStack, MultiBufferSource buffer, int packedLight,
            CallbackInfo ci) {
        if (!NoAddedSugarConfig.DWARF_RABBIT_ENHANCEMENTS_ENABLED.get()) return;
        if (!noaddedsugar$isDwarfRabbit(entity)) return;

        @SuppressWarnings({"unchecked", "rawtypes"})
        LivingEntityRenderer self = (LivingEntityRenderer) (Object) this;

        if (entity.isBaby()) {
            BabyDwarfHareModel baby = noaddedsugar$resolveBabyModel();
            if (baby == null) return;
            noaddedsugar$dwarfRabbitModelStack.get().push(self.model);
            self.model = baby;
        } else {
            DwarfHareModel adult = noaddedsugar$resolveModel();
            if (adult == null) return;
            noaddedsugar$dwarfRabbitModelStack.get().push(self.model);
            self.model = adult;
        }
    }

    @Inject(
            method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("RETURN")
    )
    private void noaddedsugar$restoreDwarfRabbitModel(
            LivingEntity entity, float entityYaw, float partialTick,
            PoseStack poseStack, MultiBufferSource buffer, int packedLight,
            CallbackInfo ci) {
        if (!noaddedsugar$isDwarfRabbit(entity)) return;
        Deque<EntityModel<?>> stack = noaddedsugar$dwarfRabbitModelStack.get();
        if (stack.isEmpty()) return;

        @SuppressWarnings({"unchecked", "rawtypes"})
        LivingEntityRenderer self = (LivingEntityRenderer) (Object) this;
        self.model = stack.pop();
    }

    // ── texture redirect ──────────────────────────────────────────────────────
    // Forge loads mod resource packs alphabetically; "noaddedsugar" < "twilightforest"
    // means TF's 32×32 bunnybrown.png would win at the twilightforest path. We serve our
    // 64×32 atlases from the noaddedsugar namespace, which we own exclusively.
    // Babies get their own separate atlas (chibi proportions, different UV layout).

    @Inject(
            method = "getRenderType(Lnet/minecraft/world/entity/LivingEntity;ZZZ)Lnet/minecraft/client/renderer/RenderType;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void noaddedsugar$swapDwarfRabbitTexture(
            LivingEntity entity, boolean isBodyVisible, boolean isVisibleToPlayer, boolean isGlowing,
            CallbackInfoReturnable<RenderType> cir) {
        if (!NoAddedSugarConfig.DWARF_RABBIT_ENHANCEMENTS_ENABLED.get()) return;
        if (!noaddedsugar$isDwarfRabbit(entity)) return;
        if (!isBodyVisible) return;

        @SuppressWarnings({"unchecked", "rawtypes"})
        EntityRenderer renderer = (EntityRenderer) (Object) this;
        ResourceLocation tfTexture = renderer.getTextureLocation(entity);

        ResourceLocation ourTexture = entity.isBaby()
                ? noaddedsugar$mapBabyDwarfHareTexture(tfTexture)
                : noaddedsugar$mapDwarfHareTexture(tfTexture);
        cir.setReturnValue(RenderType.entityCutoutNoCull(ourTexture));
    }

    @Unique
    private static ResourceLocation noaddedsugar$mapDwarfHareTexture(ResourceLocation tfTex) {
        if (tfTex == null) return DWARF_HARE_BROWN;
        String path = tfTex.getPath();
        if (path.contains("white")) return DWARF_HARE_WHITE;
        if (path.contains("dutch")) return DWARF_HARE_DUTCH;
        return DWARF_HARE_BROWN;
    }

    @Unique
    private static ResourceLocation noaddedsugar$mapBabyDwarfHareTexture(ResourceLocation tfTex) {
        if (tfTex == null) return BABY_DWARF_HARE_BROWN;
        String path = tfTex.getPath();
        if (path.contains("white")) return BABY_DWARF_HARE_WHITE;
        if (path.contains("dutch")) return BABY_DWARF_HARE_DUTCH;
        return BABY_DWARF_HARE_BROWN;
    }

    @Unique
    private static boolean noaddedsugar$isDwarfRabbit(LivingEntity entity) {
        return DWARF_RABBIT_KEY.equals(ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()));
    }

    // ── lazy model resolvers ──────────────────────────────────────────────────

    @Unique private static volatile boolean noaddedsugar$resolveFailed     = false;
    @Unique private static volatile boolean noaddedsugar$babyResolveFailed = false;

    @Unique
    private static DwarfHareModel noaddedsugar$resolveModel() {
        if (noaddedsugar$resolveFailed) return null;
        if (noaddedsugar$dwarfHareModel == null) {
            try {
                ModelPart root = Minecraft.getInstance().getEntityModels()
                        .bakeLayer(NoAddedSugarClient.DWARF_HARE);
                noaddedsugar$dwarfHareModel = new DwarfHareModel(root);
                LOGGER.info("[NoAddedSugar] DwarfHareModel baked successfully");
            } catch (Exception e) {
                LOGGER.error("[NoAddedSugar] Failed to bake DwarfHareModel layer", e);
                noaddedsugar$resolveFailed = true;
                return null;
            }
        }
        return noaddedsugar$dwarfHareModel;
    }

    @Unique
    private static BabyDwarfHareModel noaddedsugar$resolveBabyModel() {
        if (noaddedsugar$babyResolveFailed) return null;
        if (noaddedsugar$babyDwarfHareModel == null) {
            try {
                ModelPart root = Minecraft.getInstance().getEntityModels()
                        .bakeLayer(NoAddedSugarClient.BABY_DWARF_HARE);
                noaddedsugar$babyDwarfHareModel = new BabyDwarfHareModel(root);
                LOGGER.info("[NoAddedSugar] BabyDwarfHareModel baked successfully");
            } catch (Exception e) {
                LOGGER.error("[NoAddedSugar] Failed to bake BabyDwarfHareModel layer", e);
                noaddedsugar$babyResolveFailed = true;
                return null;
            }
        }
        return noaddedsugar$babyDwarfHareModel;
    }
}
