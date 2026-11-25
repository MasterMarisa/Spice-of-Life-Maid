package com.mastermarisa.solmaid.config;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public final class ServerConfig {
    public static final ModConfigSpec SPEC;

    private static final ModConfigSpec.ConfigValue<List<? extends Integer>> MILESTONES;
    private static final ModConfigSpec.IntValue HP_PER_MILESTONE;
    private static final ModConfigSpec.IntValue ARMOR_PER_MILESTONE;
    private static final ModConfigSpec.IntValue ATTACK_DAMAGE_PER_MILESTONE;
    private static final ModConfigSpec.IntValue FAVORABILITY_PER_MILESTONE;
    private static final ModConfigSpec.BooleanValue MILESTONE_MESSAGE;

    private static final ModConfigSpec.BooleanValue ENABLE_BLACKLIST;
    private static final ModConfigSpec.ConfigValue<List<? extends String>> BLACKLIST;
    private static final ModConfigSpec.BooleanValue ENABLE_WHITELIST;
    private static final ModConfigSpec.ConfigValue<List<? extends String>> WHITELIST;

    private static final ModConfigSpec.BooleanValue HEAL_ON_EAT;
    private static final ModConfigSpec.DoubleValue HEAL_PER_NUTRITION;
    private static final ModConfigSpec.DoubleValue HEAL_CAP;

    private static final ModConfigSpec.BooleanValue SOLCARROT_SYNC;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        MILESTONES = builder
                .comment("Increasing list of distinct-food counts required to unlock each milestone.",
                        "Non-positive or non-increasing entries are ignored (with a warning) instead of resetting the list.")
                .defineList("milestones", List.of(10, 20, 30, 40, 50),
                        () -> 10, o -> o instanceof Integer);
        HP_PER_MILESTONE = builder
                .comment("Max health granted per milestone (2 = one heart).")
                .defineInRange("hp_per_milestone", 4, 0, 1000);
        ARMOR_PER_MILESTONE = builder
                .comment("Armor granted per milestone.")
                .defineInRange("armor_per_milestone", 1, 0, 1000);
        ATTACK_DAMAGE_PER_MILESTONE = builder
                .comment("Attack damage granted per milestone.")
                .defineInRange("attack_damage_per_milestone", 1, 0, 1000);
        FAVORABILITY_PER_MILESTONE = builder
                .comment("Favorability granted once per milestone.")
                .defineInRange("favorability_per_milestone", 16, 0, 1000);
        MILESTONE_MESSAGE = builder
                .comment("Notify the owner with a single merged chat message when new milestones are reached.")
                .define("milestone_message", true);

        ENABLE_BLACKLIST = builder
                .comment("Reject foods listed in 'blacklist'. Ignored while the whitelist is enabled.")
                .define("enable_blacklist", true);
        BLACKLIST = builder
                .comment("Item ids to reject. Supports tags with a leading '#', e.g. \"#c:foods\".")
                .defineList("blacklist", List.of("minecraft:rotten_flesh"),
                        () -> "", o -> o instanceof String);
        ENABLE_WHITELIST = builder
                .comment("Accept ONLY the foods listed in 'whitelist'.",
                        "This disables 'blacklist' and 'enable_blacklist' entirely.")
                .define("enable_whitelist", false);
        WHITELIST = builder
                .comment("Item ids to accept. Supports tags with a leading '#', e.g. \"#c:foods\".",
                        "Enabling the whitelist with an empty list means NOTHING counts.")
                .defineList("whitelist", List.<String>of(),
                        () -> "", o -> o instanceof String);

        HEAL_ON_EAT = builder
                .comment("Heal the maid when she finishes eating, based on the food's value.")
                .define("heal_on_eat", true);
        HEAL_PER_NUTRITION = builder
                .comment("Healed health per point of food value (2.0 = one heart).")
                .defineInRange("heal_per_nutrition", 0.5, 0.0, 100.0);
        HEAL_CAP = builder
                .comment("Upper bound for a single heal, in health points.")
                .defineInRange("heal_cap", 6.0, 0.0, 1000.0);

        SOLCARROT_SYNC = builder
                .comment("Merge food progress with the maid's owner from Spice of Life: Carrot Edition (both ways;",
                        "the attribute/heart effects of each mod are still decided by that mod itself).",
                        "Only takes effect when that mod is installed. Disabled by default.")
                .define("solcarrot_sync", false);

        SPEC = builder.build();
    }

    private ServerConfig() {
    }

    public static List<? extends Integer> milestones() {
        return MILESTONES.get();
    }

    public static int hpPerMilestone() {
        return HP_PER_MILESTONE.getAsInt();
    }

    public static int armorPerMilestone() {
        return ARMOR_PER_MILESTONE.getAsInt();
    }

    public static int attackDamagePerMilestone() {
        return ATTACK_DAMAGE_PER_MILESTONE.getAsInt();
    }

    public static int favorabilityPerMilestone() {
        return FAVORABILITY_PER_MILESTONE.getAsInt();
    }

    public static boolean milestoneMessage() {
        return MILESTONE_MESSAGE.getAsBoolean();
    }

    public static boolean enableBlacklist() {
        return ENABLE_BLACKLIST.getAsBoolean();
    }

    public static List<? extends String> blacklist() {
        return BLACKLIST.get();
    }

    public static boolean enableWhitelist() {
        return ENABLE_WHITELIST.getAsBoolean();
    }

    public static List<? extends String> whitelist() {
        return WHITELIST.get();
    }

    public static boolean healOnEat() {
        return HEAL_ON_EAT.getAsBoolean();
    }

    public static double healPerNutrition() {
        return HEAL_PER_NUTRITION.getAsDouble();
    }

    public static double healCap() {
        return HEAL_CAP.getAsDouble();
    }

    public static boolean solcarrotSync() {
        return SOLCARROT_SYNC.getAsBoolean();
    }
}
