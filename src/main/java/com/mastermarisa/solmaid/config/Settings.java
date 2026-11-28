package com.mastermarisa.solmaid.config;

import com.mastermarisa.solmaid.SOLMaid;
import com.mastermarisa.solmaid.core.MilestoneTable;
import com.mastermarisa.solmaid.core.Rewards;
import com.mastermarisa.solmaid.logic.FoodFilter;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;

import java.util.ArrayList;
import java.util.List;

public final class Settings {
    private static final String CONFIG_FILE_NAME = SOLMaid.MOD_ID + "-server.toml";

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
    }
}
