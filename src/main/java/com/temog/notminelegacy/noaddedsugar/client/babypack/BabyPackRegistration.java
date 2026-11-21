package com.temog.notminelegacy.noaddedsugar.client.babypack;

import com.mojang.logging.LogUtils;
import com.temog.notminelegacy.noaddedsugar.NoAddedSugar;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.forgespi.locating.IModFile;
import org.slf4j.Logger;

import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registers every {@link BabyPackRegistry} entry as a built-in CLIENT resource pack
 * ({@code META-INF/resourcepacks/<folder>}) at TOP priority, each one only when its target mod is loaded.
 * First entry: Critters and Companions ({@code crittersandcompanions}), {@code cac_tiny_takeover}.
 *
 * <p><b>What the CAC pack is for.</b> The Tiny Takeover baby models of the five CAC mobs with a sleep cycle
 * (ferret, otter, red panda, shima enaga, snail) are served from the pack UNDER THE
 * {@code crittersandcompanions} NAMESPACE, at CAC's own baby paths:
 * <ul>
 *   <li>{@code assets/crittersandcompanions/geo/entity/baby_<mob>.geo.json}</li>
 *   <li>{@code assets/crittersandcompanions/animations/entity/baby_<mob>.animation.json}</li>
 *   <li>{@code assets/crittersandcompanions/textures/entity/baby_*.png}</li>
 * </ul>
 * Those exact paths matter: CAC's {@code AgingGeoModel} requests them for any baby, Building Bridges' closed-eyes
 * layer derives its overlay name from the baby texture file name, and the snail dye factory reads
 * {@code crittersandcompanions:geo/entity/baby_snail.geo.json} and {@code baby_snail.png} directly. Further files
 * dropped under {@code assets/crittersandcompanions/} are picked up with no further Java. Building Bridges keeps its
 * own baby sleep clips and {@code baby_*_eyes_closed.png} in the {@code buildingbridges} namespace and asks
 * {@code BabyPackApi.isRegistered("cac_tiny_takeover")} (by reflection) before playing the clips or drawing the
 * baby eyelids, because both are authored for these rigs only. The check reports registration, not effective pack
 * order: a user pack placed above this one is not detected.
 *
 * <p><b>Why a TOP pack beats the CAC jar.</b> Forge mounts every mod jar as its own resource pack at
 * {@code Pack.Position.BOTTOM} (ClientModLoader.clientPackFinder), while these packs are {@code required = true} at
 * {@code Pack.Position.TOP}. In the resource manager the LAST pack wins for a single file
 * ({@code FallbackResourceManager.getResource} walks the packs back to front) and also for a listing
 * ({@code listResources} lets a later pack overwrite an earlier one); GeckoLib 4.8.2 loads geo and animation files
 * through exactly that manager ({@code GeckoLibCache.loadResources} lists, then {@code FileLoader.getFileContents}
 * calls {@code getResourceOrThrow}). The mod load order and the {@code mods.toml} {@code ordering} fields therefore
 * play no role, which is why Added Sugar declares no dependency entry for CAC. UNVERIFIED-F: all Forge/Minecraft
 * internals named here were read in the mapped source under _reference/upstream/forge-1.20.1-mapped-src, not
 * observed in a running game. The pack is required but NOT position-fixed ({@code Pack.readMetaAndCreate} passes
 * fixedPosition=false), so a player could still move a resource pack of their own above it through the pack screen.
 *
 * <p><b>Always on, no config gate.</b> {@code AddPackFindersEvent} for client resources is posted right after
 * {@code gatherAndInitializeMods} (ClientModLoader.begin), but Forge loads the COMMON/CLIENT config specs in the
 * later CONFIG_LOAD state (ModStateProvider), so a {@code ForgeConfigSpec} value cannot be read here:
 * {@code ConfigValue.get()} would throw. These packs are deliberately unconditional. Do not add a spec key that
 * pretends to gate them.
 *
 * <p>Client resources only: nothing here is read by a dedicated server, which never receives this event type.
 */
@Mod.EventBusSubscriber(modid = NoAddedSugar.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class BabyPackRegistration {
    private static final Logger LOGGER = LogUtils.getLogger();

    /** Folders handed to the repository; filled at AddPackFindersEvent, read later by other mods via the API. */
    private static final Set<String> REGISTERED = ConcurrentHashMap.newKeySet();

    private BabyPackRegistration() {}

    /** Whether the baby pack in {@code folder} was registered (false if its mod is absent or the pack was not found). */
    public static boolean isRegistered(String folder) {
        return folder != null && REGISTERED.contains(folder);
    }

    @SubscribeEvent
    public static void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) {
            return;
        }

        IModFile modFile;
        try {
            modFile = ModList.get().getModFileById(NoAddedSugar.MODID).getFile();
        } catch (Exception e) {
            LOGGER.error("[AddedSugar] Could not resolve own mod file; baby packs skipped", e);
            return;
        }

        for (BabyPackRegistry.Entry entry : BabyPackRegistry.ENTRIES) {
            if (!ModList.get().isLoaded(entry.modId())) {
                // Without the target mod there is nothing to override: contribute no pack at all.
                continue;
            }
            try {
                Path resourcePath = modFile.findResource("META-INF", "resourcepacks", entry.folder());

                Pack pack = Pack.readMetaAndCreate(
                        NoAddedSugar.MODID + "/" + entry.folder(),
                        Component.literal(entry.title()),
                        true,
                        id -> new PathPackResources(id, resourcePath, true),
                        event.getPackType(),
                        Pack.Position.TOP,
                        PackSource.BUILT_IN
                );

                // readMetaAndCreate returns null when the pack path or its pack.mcmeta is missing; accepting a
                // null Pack would NPE later at pack-repository build time, far from the cause.
                if (pack == null) {
                    LOGGER.warn("[AddedSugar] Baby pack '{}' not found in jar ({}) - skipping",
                            entry.folder(), resourcePath);
                    continue;
                }

                event.addRepositorySource(consumer -> consumer.accept(pack));
                REGISTERED.add(entry.folder());
                LOGGER.info("[AddedSugar] Registered baby pack '{}' for {} at TOP priority",
                        entry.folder(), entry.modId());
            } catch (Exception e) {
                LOGGER.error("[AddedSugar] Failed to register baby pack '{}'", entry.folder(), e);
            }
        }
    }
}
