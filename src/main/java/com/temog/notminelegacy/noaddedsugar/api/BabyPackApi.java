package com.temog.notminelegacy.noaddedsugar.api;

import com.temog.notminelegacy.noaddedsugar.client.babypack.BabyPackRegistration;

/**
 * Stable entry point for other Temog mods (reached by reflection, no compile dependency), for example Building
 * Bridges asking whether the Tiny Takeover baby rigs are present before playing baby sleep clips.
 *
 * <p>STABILITY: the fully qualified class name and the signature {@code public static boolean isRegistered(String)}
 * are a reflection target. Renaming or moving either silently disables the callers' baby clips (they fail to
 * false, no crash).
 */
public final class BabyPackApi {
    private BabyPackApi() {}

    /**
     * @param folder pack folder name, e.g. {@code "cac_tiny_takeover"}
     * @return true if that baby pack was registered this session (target mod loaded and pack found)
     */
    public static boolean isRegistered(String folder) {
        return BabyPackRegistration.isRegistered(folder);
    }
}
