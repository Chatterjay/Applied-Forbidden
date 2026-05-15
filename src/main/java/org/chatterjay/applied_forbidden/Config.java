package org.chatterjay.applied_forbidden;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

@EventBusSubscriber(modid = Applied_forbidden.MODID, bus = EventBusSubscriber.Bus.MOD)
public class Config {

    // ------------------------------------------------------------------------
    // Enum
    // ------------------------------------------------------------------------

    public enum ResourceSource {
        AE2,
        CONTAINER,
        BOTH
    }

    // ------------------------------------------------------------------------
    // Builder
    // ------------------------------------------------------------------------

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // ========================================================================
    // [pedestal]
    // ========================================================================

    private static final ModConfigSpec.IntValue CHANNEL_USAGE;
    private static final ModConfigSpec.IntValue PEDESTAL_SCAN_INTERVAL;
    private static final ModConfigSpec.BooleanValue PEDESTAL_ENABLED;

    static {
        BUILDER.comment(" Automated Pedestal settings").push("pedestal");

        PEDESTAL_ENABLED = BUILDER
                .comment(
                        " Whether the Automated Pedestal integrates with the AE2 network.",
                        " When false, the pedestal functions as a normal FA pedestal.",
                        " Default: true."
                )
                .define("enabled", true);

        CHANNEL_USAGE = BUILDER
                .comment(
                        " Number of AE2 channels consumed by each Automated Pedestal.",
                        " Range: 1 — 8.  Default: 1."
                )
                .defineInRange("channel_usage", 1, 1, 8);

        PEDESTAL_SCAN_INTERVAL = BUILDER
                .comment(
                        " Interval in ticks between pedestal inventory scans.",
                        " Lower values = more responsive but higher CPU usage.",
                        " 20 ticks = 1 second.  Range: 20 — 200.  Default: 80 (4s)."
                )
                .defineInRange("scan_interval", 80, 20, 200);

        BUILDER.pop();
    }

    // ========================================================================
    // [forge]
    // ========================================================================

    private static final ModConfigSpec.IntValue FORGE_CHANNEL_USAGE;
    private static final ModConfigSpec.BooleanValue AUTO_TRIGGER_ENABLED;
    private static final ModConfigSpec.BooleanValue MANUAL_TRIGGER_RETAINED;
    private static final ModConfigSpec.BooleanValue MAX_LEVEL_EXTRA;
    private static final ModConfigSpec.BooleanValue FORGE_ENABLED;
    private static final ModConfigSpec.IntValue CRAFTING_QUEUE_MAX;

    static {
        BUILDER.comment(" Automated Forge settings").push("forge");

        FORGE_ENABLED = BUILDER
                .comment(
                        " Whether the Automated Forge integrates with the AE2 network.",
                        " When false, the forge functions as a normal FA forge.",
                        " Default: true."
                )
                .define("enabled", true);

        FORGE_CHANNEL_USAGE = BUILDER
                .comment(
                        " Number of AE2 channels consumed by the Automated Forge.",
                        " Range: 1 — 8.  Default: 1."
                )
                .defineInRange("channel_usage", 1, 1, 8);

        AUTO_TRIGGER_ENABLED = BUILDER
                .comment(
                        " Whether the Automated Forge automatically triggers rituals",
                        " when the required materials are available (level 3+).",
                        " Default: true."
                )
                .define("auto_trigger_enabled", true);

        MAX_LEVEL_EXTRA = BUILDER
                .comment(
                        " Whether the max-level forge (tier 5) unlocks full AE2",
                        " crafting-processor functionality (pushPattern, job queue).",
                        " Default: true."
                )
                .define("max_level_extra", true);

        MANUAL_TRIGGER_RETAINED = BUILDER
                .comment(
                        " Whether the original hammer-trigger mechanic is retained",
                        " alongside any automated trigger.  When false, the hammer",
                        " interaction is disabled while AE2 automation is active.",
                        " Default: true."
                )
                .define("manual_trigger_retained", true);

        CRAFTING_QUEUE_MAX = BUILDER
                .comment(
                        " Maximum number of AE2 crafting jobs the forge will queue.",
                        " Range: 1 — 64.  Default: 8."
                )
                .defineInRange("crafting_queue_max", 8, 1, 64);

        BUILDER.pop();
    }

    // ========================================================================
    // [resources]
    // ========================================================================

    private static final ModConfigSpec.EnumValue<ResourceSource> RESOURCE_SOURCE;

    static {
        BUILDER.comment(" Resource source settings").push("resources");

        RESOURCE_SOURCE = BUILDER
                .comment(
                        " Where the Automated Forge pulls materials from:",
                        "   AE2       — Applied Energistics 2 ME network only.",
                        "   CONTAINER — Adjacent inventories (chests, barrels, etc.).",
                        "   BOTH      — Either source (AE2 preferred).",
                        " Default: BOTH."
                )
                .defineEnum("resource_source", ResourceSource.BOTH);

        BUILDER.pop();
    }

    // ========================================================================
    // [debug]
    // ========================================================================

    private static final ModConfigSpec.BooleanValue DEV_BLOCK_ENABLED;

    static {
        BUILDER.comment(" Debug / development settings").push("debug");

        DEV_BLOCK_ENABLED = BUILDER
                .comment(
                        " Enable the Debug Fill Block (attaches to forge, fills",
                        " all essence bars on right-click).  Default: false."
                )
                .define("dev_block_enabled", false);

        BUILDER.pop();
    }

    // ========================================================================
    // [persistence]
    // ========================================================================

    private static final ModConfigSpec.BooleanValue PRESERVE_FORGE_DATA;

    static {
        BUILDER.comment(" Data persistence settings").push("persistence");

        PRESERVE_FORGE_DATA = BUILDER
                .comment(
                        " Whether the Automated Forge preserves its essence data (aureal,",
                        " blood, souls, experience) when broken and re-placed.",
                        " When false, the forge resets to default values.",
                        " Default: true."
                )
                .define("preserve_forge_data", true);

        BUILDER.pop();
    }

    // ========================================================================
    // [integration]
    // ========================================================================

    static {
        BUILDER.comment(" External integration settings").push("integration");

        BUILDER.comment(
                " Integration options for Jade / WTHIT, JEI / EMI,",
                " and other third-party mods are defined here."
        ).push("third_party");

        BUILDER.pop();

        BUILDER.pop();
    }

    // ========================================================================
    // Spec
    // ========================================================================

    static final ModConfigSpec SPEC = BUILDER.build();

    // ========================================================================
    // Accessors
    // ========================================================================

    /** Whether the Automated Pedestal integrates with AE2. */
    public static boolean pedestalEnabled;
    /** Number of AE2 channels consumed by each Automated Pedestal (1-8). */
    public static int channelUsage;
    /** Interval in ticks between pedestal inventory scans. */
    public static int pedestalScanInterval;
    /** Whether the Automated Forge integrates with AE2. */
    public static boolean forgeEnabled;
    /** Number of AE2 channels consumed by the Automated Forge (1-8). */
    public static int forgeChannelUsage;
    /** Whether the Automated Forge auto-triggers rituals at level 3+. */
    public static boolean autoTriggerEnabled;
    /** Whether max-level forge has full AE2 crafting-processor functionality. */
    public static boolean maxLevelExtra;
    /** Whether the original hammer-trigger is retained with AE2 automation. */
    public static boolean manualTriggerRetained;
    /** Maximum size of the AE2 crafting job queue. */
    public static int craftingQueueMax;
    /** Where the Automated Forge pulls materials from. */
    public static ResourceSource resourceSource;
    /** Whether the debug fill block is enabled. */
    public static boolean devBlockEnabled;
    /** Whether the Automated Forge preserves essence data when broken. */
    public static boolean preserveForgeData;

    // ========================================================================
    // Reload listener
    // ========================================================================

    @SubscribeEvent
    static void onLoad(final ModConfigEvent event) {
        pedestalEnabled = PEDESTAL_ENABLED.get();
        channelUsage = CHANNEL_USAGE.get();
        pedestalScanInterval = PEDESTAL_SCAN_INTERVAL.get();
        forgeEnabled = FORGE_ENABLED.get();
        forgeChannelUsage = FORGE_CHANNEL_USAGE.get();
        autoTriggerEnabled = AUTO_TRIGGER_ENABLED.get();
        maxLevelExtra = MAX_LEVEL_EXTRA.get();
        manualTriggerRetained = MANUAL_TRIGGER_RETAINED.get();
        craftingQueueMax = CRAFTING_QUEUE_MAX.get();
        resourceSource = RESOURCE_SOURCE.get();
        devBlockEnabled = DEV_BLOCK_ENABLED.get();
        preserveForgeData = PRESERVE_FORGE_DATA.get();
    }
}
