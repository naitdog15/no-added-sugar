package com.temog.notminelegacy.noaddedsugar.compat.aether;

import net.minecraft.resources.ResourceLocation;

public enum PhygVariant {
    DEFAULT(0,
            "default",
            new ResourceLocation("aether", "textures/entity/mobs/phyg/phyg.png"),
            new ResourceLocation("noaddedsugar", "textures/entity/pig/phyg_baby.png")),
    CREAM(1,
            "cream",
            new ResourceLocation("noaddedsugar", "textures/entity/pig/phyg_cream.png"),
            new ResourceLocation("noaddedsugar", "textures/entity/pig/phyg_cream_baby.png")),
    BLUE(2,
            "blue",
            new ResourceLocation("noaddedsugar", "textures/entity/pig/phyg_blue.png"),
            new ResourceLocation("noaddedsugar", "textures/entity/pig/phyg_blue_baby.png"));

    private static final PhygVariant[] BY_ID = values();

    private final int id;
    private final String serializedName;
    private final ResourceLocation adultTexture;
    private final ResourceLocation babyTexture;

    PhygVariant(int id, String serializedName, ResourceLocation adultTexture, ResourceLocation babyTexture) {
        this.id = id;
        this.serializedName = serializedName;
        this.adultTexture = adultTexture;
        this.babyTexture = babyTexture;
    }

    public int id() {
        return id;
    }

    public String serializedName() {
        return serializedName;
    }

    public ResourceLocation texture(boolean baby) {
        return baby ? babyTexture : adultTexture;
    }

    public static PhygVariant byId(int id) {
        if (id < 0 || id >= BY_ID.length) {
            return DEFAULT;
        }
        return BY_ID[id];
    }

    public static PhygVariant byName(String name) {
        for (PhygVariant variant : BY_ID) {
            if (variant.serializedName.equals(name)) {
                return variant;
            }
        }
        return DEFAULT;
    }

    public static PhygVariant byCluster(int blockX, int blockZ) {
        int cellX = Math.floorDiv(blockX, 48);
        int cellZ = Math.floorDiv(blockZ, 48);
        long hash = ((long) cellX * 73856093L) ^ ((long) cellZ * 19349663L);
        return byId((int) Math.floorMod(hash, BY_ID.length));
    }
}
