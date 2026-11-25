package com.mastermarisa.solmaid.config;

import com.mastermarisa.solmaid.SOLMaid;
import com.mastermarisa.solmaid.core.MilestoneTable;
import com.mastermarisa.solmaid.core.Rewards;
import com.mastermarisa.solmaid.logic.FoodFilter;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public final class Settings {
    private static final String CONFIG_FILE_NAME = SOLMaid.MOD_ID + "-server.toml";

    private static final List<String> LEGACY_KEYS = List.of(
            "hpPerMileStone", "armorPerMilestone", "attackDamagePerMilestone", "favorabilityPerMilestone");

    private static MilestoneTable table;
    private static Rewards rewards;

    private Settings() {
    }

    public static void invalidate() {
        table = null;
        rewards = null;
        FoodFilter.invalidate();
    }

    public static boolean ready() {
        return ServerConfig.SPEC.isLoaded();
    }

    public static MilestoneTable table() {
        if (!ready()) {
            return MilestoneTable.EMPTY;
        }
        if (table == null) {
            List<Integer> raw = new ArrayList<>(ServerConfig.milestones());
            List<Integer> clean = MilestoneTable.sanitize(raw);
            if (clean.size() != raw.size()) {
                SOLMaid.LOGGER.warn("Ignoring {} invalid entry/entries in 'milestones' (must be positive and strictly increasing). Using {}.",
                        raw.size() - clean.size(), clean);
            }
            table = new MilestoneTable(clean, rewards());
        }
        return table;
    }

    public static Rewards rewards() {
        if (!ready()) {
            return Rewards.NONE;
        }
        if (rewards == null) {
            rewards = new Rewards(
                    ServerConfig.hpPerMilestone(),
                    ServerConfig.armorPerMilestone(),
                    ServerConfig.attackDamagePerMilestone(),
                    ServerConfig.favorabilityPerMilestone());
        }
        return rewards;
    }

    public static boolean milestoneMessage() {
        return ServerConfig.milestoneMessage();
    }

    public static void register(IEventBus modBus) {
        modBus.addListener((ModConfigEvent.Loading event) -> handle(event.getConfig()));
        modBus.addListener((ModConfigEvent.Reloading event) -> handle(event.getConfig()));
    }

    private static void handle(ModConfig config) {
        if (!CONFIG_FILE_NAME.equals(config.getFileName())) {
            return;
        }
        invalidate();
        backupLegacyConfig(config.getFullPath());
    }

    private static void backupLegacyConfig(@Nullable Path path) {
        if (path == null || !Files.isReadable(path)) {
            return;
        }
        try {
            String content = Files.readString(path);
            boolean legacy = LEGACY_KEYS.stream().anyMatch(content::contains);
            if (!legacy) {
                return;
            }
            Path backup = path.resolveSibling(path.getFileName() + ".v1.bak");
            if (!Files.exists(backup)) {
                Files.copy(path, backup, StandardCopyOption.COPY_ATTRIBUTES);
            }
            SOLMaid.LOGGER.warn("Found 1.x-style config keys in {}. The original file was backed up to {}.",
                    path.getFileName(), backup.getFileName());
            SOLMaid.LOGGER.warn("Config keys now use snake_case; see the file's comments for the new names.");
        } catch (IOException e) {
            SOLMaid.LOGGER.warn("Could not back up the legacy config at {}: {}", path, e.toString());
        }
    }
}
