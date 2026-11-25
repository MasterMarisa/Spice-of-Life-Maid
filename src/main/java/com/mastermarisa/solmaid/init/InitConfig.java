package com.mastermarisa.solmaid.init;

import com.google.common.collect.Lists;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

import java.util.List;

public class InitConfig {
    public static List<? extends Integer> MILESTONES() { return Server.MILESTONES.get(); }

    public static boolean ENABLE_BLACKLIST() { return Server.ENABLE_BLACKLIST.get(); }

    public static List<? extends String> BLACKLIST() { return Server.BLACKLIST.get(); }

    public static int HP() { return Server.HP.get(); }

    public static int ARMOR() { return Server.ARMOR.get(); }

    public static int ATTACK_DAMAGE() { return Server.ATTACK_DAMAGE.get(); }

    public static int FAVORABILITY() { return Server.FAVORABILITY.get(); }

    private static class Client {

    }

    private static class Server {
        private static final ForgeConfigSpec.Builder BUILDER;
        private static final ForgeConfigSpec SPEC;
        public static final ForgeConfigSpec.ConfigValue<List<? extends Integer>> MILESTONES;
        public static final ForgeConfigSpec.BooleanValue ENABLE_BLACKLIST;
        public static final ForgeConfigSpec.ConfigValue<List<? extends String>> BLACKLIST;
        public static final ForgeConfigSpec.IntValue HP;
        public static final ForgeConfigSpec.IntValue ARMOR;
        public static final ForgeConfigSpec.IntValue ATTACK_DAMAGE;
        public static final ForgeConfigSpec.IntValue FAVORABILITY;

        public static void register(ModLoadingContext context) {
            context.registerConfig(ModConfig.Type.SERVER, SPEC);
        }

        static {
            BUILDER = new ForgeConfigSpec.Builder();

            MILESTONES = BUILDER
                    .translation("config.solmaid.server.milestones")
                    .defineList("milestones", Lists.newArrayList(10, 20, 30, 40, 50), i -> i instanceof Integer);

            ENABLE_BLACKLIST = BUILDER
                    .translation("config.solmaid.server.enable_blacklist")
                    .define("enable_blacklist", true);

            BLACKLIST = BUILDER
                    .translation("config.solmaid.server.blacklist")
                    .defineList("blacklist", Lists.newArrayList("minecraft:rotten_flesh"), (e) -> e instanceof String);

            HP = BUILDER.translation("config.solmaid.server.hp_per_milestone")
                    .defineInRange("hpPerMileStone", 4, 0, 1000);

            ARMOR = BUILDER.translation("config.solmaid.server.armor_per_milestone")
                    .defineInRange("armorPerMilestone", 1, 0, 1000);

            ATTACK_DAMAGE = BUILDER
                    .translation("config.solmaid.server.attack_damage_per_milestone")
                    .defineInRange("attackDamagePerMilestone", 1, 0, 1000);

            FAVORABILITY = BUILDER
                    .translation("config.solmaid.server.favorability_per_milestone")
                    .defineInRange("favorabilityPerMilestone", 16, 0, 1000);

            SPEC = BUILDER.build();
        }
    }

    public static void register(ModLoadingContext context) {
        Server.register(context);
    }
}
