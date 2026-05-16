package org.chatterjay.applied_forbidden;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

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
    // [time_reduction]
    // ========================================================================

    private static final ModConfigSpec.BooleanValue TIME_REDUCTION_ENABLED;
    private static final ModConfigSpec.ConfigValue<List<? extends Double>> TIME_REDUCTION_MULTIPLIERS;

    static {
        BUILDER.comment(" Ritual time reduction settings").push("time_reduction");

        TIME_REDUCTION_ENABLED = BUILDER
                .comment(
                        " Whether the forge speeds up ritual completion based on level.",
                        " Default: true."
                )
                .define("enabled", true);

        TIME_REDUCTION_MULTIPLIERS = BUILDER
                .comment(
                        " Multipliers for each forge level [1..5].",
                        " The ritual duration is multiplied by this value.",
                        " Lower = faster.  Values: 0 = instant, 1 = normal.",
                        " Default: [1.0, 0.95, 0.85, 0.70, 0.50]"
                )
                .defineList("multipliers",
                        List.of(1.0, 0.95, 0.85, 0.70, 0.50),
                        entry -> entry instanceof Double d && d >= 0.0 && d <= 1.0);

        BUILDER.pop();
    }

    // ========================================================================
    // [consumption_reduction]
    // ========================================================================

    private static final ModConfigSpec.BooleanValue CONSUMPTION_REDUCTION_ENABLED;
    private static final ModConfigSpec.DoubleValue CONSUMPTION_REDUCTION_RATE;
    private static final ModConfigSpec.IntValue CONSUMPTION_REDUCTION_APPLY_FROM_LEVEL;

    static {
        BUILDER.comment(" Essence consumption reduction settings").push("consumption_reduction");

        CONSUMPTION_REDUCTION_ENABLED = BUILDER
                .comment(
                        " Whether high-level forges consume fewer essences.",
                        " Default: true."
                )
                .define("enabled", true);

        CONSUMPTION_REDUCTION_RATE = BUILDER
                .comment(
                        " Reduction rate applied (e.g. 0.25 = 25% reduction).",
                        " Range: 0.0 — 1.0.  Default: 0.25."
                )
                .defineInRange("rate", 0.25, 0.0, 1.0);

        CONSUMPTION_REDUCTION_APPLY_FROM_LEVEL = BUILDER
                .comment(
                        " Minimum forge level for consumption reduction.",
                        " Default: 4."
                )
                .defineInRange("apply_from_level", 4, 1, 5);

        BUILDER.pop();
    }

    // ========================================================================
    // [regeneration]
    // ========================================================================

    private static final ModConfigSpec.BooleanValue REGENERATION_ENABLED;
    private static final ModConfigSpec.DoubleValue RITUAL_RETURN_RATE;
    private static final ModConfigSpec.IntValue MAX_CACHE_PER_RESOURCE;

    static {
        BUILDER.comment(" Ritual return settings (Tier 5)").push("regeneration");

        REGENERATION_ENABLED = BUILDER
                .comment(
                        " Whether ritual return is enabled for Tier 5 forges.",
                        " Default: true."
                )
                .define("enabled", true);

        RITUAL_RETURN_RATE = BUILDER
                .comment(
                        " Portion of consumed essences returned after each ritual.",
                        " Applied after Tier 4 consumption reduction (on actual cost).",
                        " Range: 0.0 — 1.0.  Default: 0.1 (10%)."
                )
                .defineInRange("ritual_return_rate", 0.1, 0.0, 1.0);

        MAX_CACHE_PER_RESOURCE = BUILDER
                .comment(
                        " Maximum cached units per resource type.",
                        " Range: 100 — 50000.  Default: 5000."
                )
                .defineInRange("max_cache_per_resource", 5000, 100, 50000);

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
    /** Whether ritual time reduction is enabled. */
    public static boolean timeReductionEnabled;
    /** Time multipliers per forge level [1..5]. */
    @SuppressWarnings("unchecked")
    public static List<Double> timeReductionMultipliers;
    /** Whether essence consumption reduction is enabled. */
    public static boolean consumptionReductionEnabled;
    /** Essence consumption reduction rate (0.0 — 1.0). */
    public static double consumptionReductionRate;
    /** Minimum forge level for consumption reduction. */
    public static int consumptionReductionApplyFromLevel;
    /** Whether the Automated Forge preserves essence data when broken. */
    public static boolean preserveForgeData;
    /** Whether ritual return is enabled (Tier 5). */
    public static boolean regenerationEnabled;
    /** Ritual return rate (portion of consumed essences). */
    public static double ritualReturnRate;
    /** Maximum cache per resource type. */
    public static int maxCachePerResource;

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
        timeReductionEnabled = TIME_REDUCTION_ENABLED.get();
        timeReductionMultipliers = (List<Double>) (List<?>) TIME_REDUCTION_MULTIPLIERS.get();
        consumptionReductionEnabled = CONSUMPTION_REDUCTION_ENABLED.get();
        consumptionReductionRate = CONSUMPTION_REDUCTION_RATE.get();
        consumptionReductionApplyFromLevel = CONSUMPTION_REDUCTION_APPLY_FROM_LEVEL.get();
        regenerationEnabled = REGENERATION_ENABLED.get();
        ritualReturnRate = RITUAL_RETURN_RATE.get();
        maxCachePerResource = MAX_CACHE_PER_RESOURCE.get();
    }
}
