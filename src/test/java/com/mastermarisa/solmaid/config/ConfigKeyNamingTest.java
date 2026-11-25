package com.mastermarisa.solmaid.config;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigKeyNamingTest {
    private static Set<String> allKeys() {
        Set<String> keys = new LinkedHashSet<>();
        collect(ServerConfig.SPEC.getValues(), keys);
        return keys;
    }

    private static void collect(UnmodifiableConfig config, Set<String> keys) {
        for (var entry : config.valueMap().entrySet()) {
            if (entry.getValue() instanceof UnmodifiableConfig nested) {
                collect(nested, keys);
            } else {
                keys.add(entry.getKey());
            }
        }
    }

    @Test
    void everyKeyIsSnakeCase() {
        Set<String> keys = allKeys();
        assertFalse(keys.isEmpty(), "没有读到任何配置键，SPEC 结构可能变了");
        for (String key : keys) {
            assertTrue(key.matches("[a-z0-9_]+"), "配置键不是 snake_case: " + key);
        }
    }

    @Test
    void expectedKeysExist() {
        Set<String> keys = allKeys();
        assertTrue(keys.containsAll(List.of(
                "milestones",
                "hp_per_milestone",
                "armor_per_milestone",
                "attack_damage_per_milestone",
                "favorability_per_milestone",
                "milestone_message",
                "enable_blacklist",
                "blacklist",
                "enable_whitelist",
                "whitelist",
                "heal_on_eat",
                "heal_per_nutrition",
                "heal_cap",
                "solcarrot_sync")), "缺少键: " + keys);
    }

    @Test
    void legacyCamelCaseKeysAreGone() {
        Set<String> keys = allKeys();
        for (String legacy : List.of("hpPerMileStone", "armorPerMilestone",
                "attackDamagePerMilestone", "favorabilityPerMilestone")) {
            assertFalse(keys.contains(legacy), "1.x 的驼峰键不应该再存在: " + legacy);
        }
    }
}
