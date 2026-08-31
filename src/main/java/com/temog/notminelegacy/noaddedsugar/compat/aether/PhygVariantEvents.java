package com.temog.notminelegacy.noaddedsugar.compat.aether;

import com.aetherteam.aether.entity.passive.Phyg;
import com.mojang.logging.LogUtils;
import java.util.Comparator;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.BabyEntitySpawnEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.slf4j.Logger;

public final class PhygVariantEvents {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String VARIANT_TAG = "NoAddedSugarPhygVariant";
    private static final String PRESSURE_TAG = "NoAddedSugarPhygVariantPressure";
    private static final String ELIGIBLE_TAG = "NoAddedSugarPhygVariantEligible";
    private static final int CHECK_INTERVAL_TICKS = 26400;
    private static final int CONVERSION_THRESHOLD = 26400;
    private static final int MIN_MAJORITY_NEARBY = 5;
    private static final double NEARBY_RADIUS = 16.0D;

    private PhygVariantEvents() {}

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (!AetherCompat.canUsePhygVariants() || event.getLevel().isClientSide()) {
            return;
        }
        if (!(event.getEntity() instanceof Phyg phyg)) {
            return;
        }
        initializeVariant(phyg, true);
    }

    @SubscribeEvent
    public static void onBabySpawn(BabyEntitySpawnEvent event) {
        if (!AetherCompat.canUsePhygVariants()) {
            return;
        }
        if (!(event.getChild() instanceof Phyg child)) {
            return;
        }
        PhygVariant variant = null;
        if (event.getParentA() instanceof Phyg parentA && event.getParentB() instanceof Phyg parentB) {
            PhygVariant a = getOrCreateVariant(parentA);
            PhygVariant b = getOrCreateVariant(parentB);
            variant = a == b ? a : (child.getRandom().nextBoolean() ? a : b);
        } else if (event.getParentA() instanceof Phyg parentA) {
            variant = getOrCreateVariant(parentA);
        }
        if (variant != null) {
            setVariant(child, variant);
        }
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (!AetherCompat.canUsePhygVariants()) {
            return;
        }
        if (!(event.getEntity() instanceof Phyg phyg) || phyg.level().isClientSide() || phyg.isBaby()) {
            return;
        }
        if ((phyg.tickCount + phyg.getId()) % CHECK_INTERVAL_TICKS != 0) {
            return;
        }
        initializeVariant(phyg, false);
        tryMajorityConversion(phyg);
    }

    public static PhygVariant getOrCreateVariant(Phyg phyg) {
        initializeVariant(phyg, false);
        return getVariant(phyg);
    }

    private static void initializeVariant(Phyg phyg, boolean allowParentCopy) {
        CompoundTag data = phyg.getPersistentData();
        if (data.contains(VARIANT_TAG)) {
            PhygVariant saved = PhygVariant.byName(data.getString(VARIANT_TAG));
            ((NasPhygVariantAccess) phyg).noAddedSugar$setPhygVariant(saved.id());
            return;
        }

        PhygVariant variant = null;
        if (allowParentCopy && phyg.isBaby()) {
            variant = nearestAdultVariant(phyg);
        }
        if (variant == null) {
            variant = PhygVariant.byCluster(phyg.getBlockX(), phyg.getBlockZ());
        }
        setVariant(phyg, variant);

        if (!data.contains(ELIGIBLE_TAG)) {
            data.putBoolean(ELIGIBLE_TAG, phyg.getRandom().nextFloat() < 0.20F);
        }
    }

    private static PhygVariant nearestAdultVariant(Phyg baby) {
        Level level = baby.level();
        AABB box = baby.getBoundingBox().inflate(2.5D);
        List<Phyg> adults = level.getEntitiesOfClass(Phyg.class, box, phyg -> phyg != baby && !phyg.isBaby());
        return adults.stream()
                .min(Comparator.comparingDouble(baby::distanceToSqr))
                .map(PhygVariantEvents::getOrCreateVariant)
                .orElse(null);
    }

    private static PhygVariant getVariant(Phyg phyg) {
        return PhygVariant.byId(((NasPhygVariantAccess) phyg).noAddedSugar$getPhygVariant());
    }

    private static void setVariant(Phyg phyg, PhygVariant variant) {
        ((NasPhygVariantAccess) phyg).noAddedSugar$setPhygVariant(variant.id());
        CompoundTag data = phyg.getPersistentData();
        data.putString(VARIANT_TAG, variant.serializedName());
    }

    private static void tryMajorityConversion(Phyg phyg) {
        CompoundTag data = phyg.getPersistentData();
        if (!data.getBoolean(ELIGIBLE_TAG)) {
            return;
        }

        PhygVariant own = getVariant(phyg);
        int[] counts = new int[PhygVariant.values().length];
        counts[own.id()]++;
        for (Phyg other : phyg.level().getEntitiesOfClass(Phyg.class, phyg.getBoundingBox().inflate(NEARBY_RADIUS))) {
            if (other == phyg || other.isBaby()) {
                continue;
            }
            counts[getOrCreateVariant(other).id()]++;
        }

        PhygVariant majority = own;
        int majorityCount = counts[own.id()];
        for (PhygVariant variant : PhygVariant.values()) {
            if (counts[variant.id()] > majorityCount) {
                majority = variant;
                majorityCount = counts[variant.id()];
            }
        }
        if (majority == own) {
            data.remove(PRESSURE_TAG);
            return;
        }

        if (majorityCount >= MIN_MAJORITY_NEARBY) {
            int pressure = data.getInt(PRESSURE_TAG) + CHECK_INTERVAL_TICKS;
            if (pressure >= CONVERSION_THRESHOLD) {
                if (phyg.getRandom().nextFloat() < 0.05F) {
                    setVariant(phyg, majority);
                    LOGGER.debug("[NoAddedSugar] Phyg {} converted to {} herd variant", phyg.getId(),
                            majority.serializedName());
                }
                pressure = 0;
            }
            data.putInt(PRESSURE_TAG, pressure);
        } else {
            int pressure = Math.max(0, data.getInt(PRESSURE_TAG) - CHECK_INTERVAL_TICKS);
            if (pressure == 0) {
                data.remove(PRESSURE_TAG);
            } else {
                data.putInt(PRESSURE_TAG, pressure);
            }
        }
    }
}
