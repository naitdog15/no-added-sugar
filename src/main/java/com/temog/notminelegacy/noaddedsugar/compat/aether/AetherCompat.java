package com.temog.notminelegacy.noaddedsugar.compat.aether;

import net.minecraftforge.fml.ModList;

public final class AetherCompat {
    public static final String AETHER_MODID = "aether";
    public static final String AETHER_II_MODID = "aether_ii";
    public static final String AETHER_II_ALT_MODID = "aetherii";

    private static Boolean aetherLoaded;
    private static Boolean aetherIILoaded;

    private AetherCompat() {}

    public static boolean isAetherLoaded() {
        if (aetherLoaded == null) {
            aetherLoaded = ModList.get().isLoaded(AETHER_MODID);
        }
        return aetherLoaded;
    }

    public static boolean isAetherIILoaded() {
        if (aetherIILoaded == null) {
            ModList mods = ModList.get();
            aetherIILoaded = mods.isLoaded(AETHER_II_MODID) || mods.isLoaded(AETHER_II_ALT_MODID);
        }
        return aetherIILoaded;
    }

    public static boolean canUsePhygVariants() {
        return isAetherLoaded();
    }

    public static boolean canUseAerbunnyVariants() {
        return isAetherLoaded();
    }

    public static String describeLoadedAetherMods() {
        return "aether=" + isAetherLoaded() + ", aether_ii=" + isAetherIILoaded();
    }
}
