package com.temog.notminelegacy.noaddedsugar.client.babypack;

import java.util.List;

/**
 * The list of "baby styles for other mods' mobs" packs Added Sugar ships. Each entry is one built-in client
 * resource pack under {@code META-INF/resourcepacks/<folder>} that is mounted only when the target mod is loaded.
 *
 * <p>Adding another modded-mob pack is one {@link Entry} line here plus one resourcepacks folder (with its own
 * {@code pack.mcmeta}; never put {@code ${...}} placeholders in it).
 */
public final class BabyPackRegistry {
    /**
     * @param modId  mod id whose mobs the pack restyles; the pack is skipped unless that mod is loaded
     * @param folder folder under {@code META-INF/resourcepacks}; also the key for {@code BabyPackApi.isRegistered}
     * @param title  pack title shown in the pack screen
     */
    public record Entry(String modId, String folder, String title) {}

    public static final List<Entry> ENTRIES = List.of(
            new Entry("crittersandcompanions", "cac_tiny_takeover",
                    "Added Sugar: Critters and Companions Tiny Takeover babies")
    );

    private BabyPackRegistry() {}
}
