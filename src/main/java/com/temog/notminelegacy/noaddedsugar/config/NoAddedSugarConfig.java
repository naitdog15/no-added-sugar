package com.temog.notminelegacy.noaddedsugar.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class NoAddedSugarConfig {
    private NoAddedSugarConfig() {}

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;

    // ── Rabbits ───────────────────────────────────────────────────────────────
    //
    // "Across-mod" options (Dwarf Rabbit, Aerbunny) are driven by Building Bridges
    // mixins and only have an effect when the relevant optional mod is also present.
    // They are listed here because they belong to NAS's rabbit feature set.
    //
    public static final ForgeConfigSpec.BooleanValue RABBIT_REWORK_ENABLED;
    public static final ForgeConfigSpec.BooleanValue DWARF_RABBIT_ENHANCEMENTS_ENABLED;
    public static final ForgeConfigSpec.BooleanValue AERBUNNY_ENHANCEMENTS_ENABLED;

    // ── Bears ─────────────────────────────────────────────────────────────────
    //
    // Bear-cub enhancements are driven by Building Bridges mixins and only have
    // an effect when Naturalist is also present.
    //
    public static final ForgeConfigSpec.BooleanValue BEAR_CUB_ENHANCEMENTS_ENABLED;

    static {
        BUILDER.comment("Rabbit feature toggles.").push("rabbits");

        RABBIT_REWORK_ENABLED = BUILDER
                .comment("Enable vanilla rabbit model and texture rework to NAS v26.1 style.",
                         "Affects all vanilla rabbit variants (brown, white, black, salt, gold, caerbannog).")
                .define("rabbitReworkEnabled", true);

        BUILDER.comment("-- Cross-mod (requires Building Bridges) --").push("connected_mods");

        DWARF_RABBIT_ENHANCEMENTS_ENABLED = BUILDER
                .comment("Enable Twilight Forest Dwarf Rabbit enhancements (requires Twilight Forest + Building Bridges):",
                         "  - DwarfHareModel geometry (adult + baby)",
                         "  - NAS-namespace variant textures (brown / white / dutch)",
                         "  - Torchberry breeding + variant inheritance",
                         "  - Baby movement-speed scaling")
                .define("dwarfRabbitEnhancementsEnabled", true);

        AERBUNNY_ENHANCEMENTS_ENABLED = BUILDER
                .comment("Enable Aerbunny overhaul (requires The Aether or Aether II + Building Bridges):",
                         "  - BetterAerbunnyModel geometry replacement",
                         "  - 7-variant UUID-based texture selection",
                         "  - Boosted hop physics + jellyfish float",
                         "  - Ambient idle sounds + hop sound on every jump")
                .define("aerbunnyEnhancementsEnabled", true);

        BUILDER.pop();
        BUILDER.pop();

        BUILDER.comment("Bear feature toggles.").push("bears");
        BUILDER.comment("-- Cross-mod (requires Building Bridges) --").push("connected_mods");

        BEAR_CUB_ENHANCEMENTS_ENABLED = BUILDER
                .comment("Enable Naturalist Bear cub enhancements (requires Naturalist + Building Bridges):",
                         "  - BabyBearModel chibi geometry (polar-bear-cub proportions)",
                         "  - NAS-namespace cub texture (dark fur, tan muzzle, NAS-style eyes)",
                         "  - Custom cub sounds authored from vanilla polar-bear calls with softer playback")
                .define("bearCubEnhancementsEnabled", true);

        BUILDER.pop();
        BUILDER.pop();

        SPEC = BUILDER.build();
    }
}
