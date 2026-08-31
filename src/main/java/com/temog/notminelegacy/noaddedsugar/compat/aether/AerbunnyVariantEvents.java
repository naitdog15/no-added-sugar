package com.temog.notminelegacy.noaddedsugar.compat.aether;

import com.aetherteam.aether.entity.passive.Aerbunny;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.BabyEntitySpawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

// Breeding food: aether:white_flower (see data/aether/tags/items/aerbunny_temptation_items.json).
// TODO[AE-06]: Add the planned Aether-adjacent vegetable to aerbunny_temptation_items once implemented.
public final class AerbunnyVariantEvents {

    private static final String VARIANT_TAG = "NoAddedSugarAerbunnyVariant";
    private static final int VARIANT_COUNT = 7;

    private AerbunnyVariantEvents() {}

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (!AetherCompat.canUseAerbunnyVariants() || event.getLevel().isClientSide()) return;
        if (!(event.getEntity() instanceof Aerbunny aerbunny)) return;
        initializeVariant(aerbunny);
    }

    @SubscribeEvent
    public static void onBabySpawn(BabyEntitySpawnEvent event) {
        if (!AetherCompat.canUseAerbunnyVariants()) return;
        if (!(event.getChild() instanceof Aerbunny child)) return;
        int variant = -1;
        if (event.getParentA() instanceof Aerbunny pA && event.getParentB() instanceof Aerbunny pB) {
            int a = getVariant(pA);
            int b = getVariant(pB);
            variant = (a == b) ? a : (child.getRandom().nextBoolean() ? a : b);
        } else if (event.getParentA() instanceof Aerbunny pA) {
            variant = getVariant(pA);
        }
        if (variant >= 0) setVariant(child, variant);
    }

    private static void initializeVariant(Aerbunny aerbunny) {
        CompoundTag data = aerbunny.getPersistentData();
        if (data.contains(VARIANT_TAG)) {
            ((NasAerbunnyVariantAccess) aerbunny).noAddedSugar$setAerbunnyVariant(
                    data.getInt(VARIANT_TAG));
            return;
        }
        long seed = aerbunny.getUUID().getLeastSignificantBits() & Long.MAX_VALUE;
        setVariant(aerbunny, (int)(seed % VARIANT_COUNT));
    }

    static int getVariant(Aerbunny aerbunny) {
        initializeVariant(aerbunny);
        return ((NasAerbunnyVariantAccess) aerbunny).noAddedSugar$getAerbunnyVariant();
    }

    private static void setVariant(Aerbunny aerbunny, int variant) {
        ((NasAerbunnyVariantAccess) aerbunny).noAddedSugar$setAerbunnyVariant(variant);
        aerbunny.getPersistentData().putInt(VARIANT_TAG, Math.floorMod(variant, VARIANT_COUNT));
    }
}
