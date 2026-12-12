package me.SuperRonanCraft.BetterRTP.references.settings;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

import lombok.Getter;
import me.SuperRonanCraft.BetterRTP.BetterRTP;
import me.SuperRonanCraft.BetterRTP.references.file.FileOther;
import net.milkbowl.vault.chat.Chat;

public class GroupSettings {

    @Getter private final LinkedHashMap<String, Long> cooldowns = new LinkedHashMap<>();
    @Getter private final LinkedHashMap<String, Double> delays = new LinkedHashMap<>();
    private final List<String> rank = new ArrayList<>();
    private Chat chat;

    public void load() {
        cooldowns.clear();
        delays.clear();
        rank.clear();
        chat = null;
        ConfigurationSection section = FileOther.FILETYPE.CONFIG.getConfig()
                .getConfigurationSection("Settings.Cooldown.Groups");
        if (section != null)
            for (String key : section.getKeys(false)) {
                cooldowns.put(key.toLowerCase(), section.getLong(key));
                rank.add(key.toLowerCase());
            }
        section = FileOther.FILETYPE.CONFIG.getConfig().getConfigurationSection("Settings.Delay.Groups");
        if (section != null)
            for (String key : section.getKeys(false)) {
                String lower = key.toLowerCase();
                delays.put(lower, section.getDouble(key));
                if (!rank.contains(lower))
                    rank.add(lower);
            }
        BetterRTP.debug("Group cooldowns = " + cooldowns);
        BetterRTP.debug("Group delays = " + delays);
    }

    public long resolveCooldown(Player p, long fallback) {
        String group = getGroup(p);
        Long cooldown = group == null ? null : cooldowns.get(group);
        return cooldown == null ? fallback : cooldown;
    }

    public double resolveDelay(Player p, double fallback) {
        String group = getGroup(p);
        Double delay = group == null ? null : delays.get(group);
        return delay == null ? fallback : delay;
    }

    private String getGroup(Player p) {
        if (rank.isEmpty())
            return null;
        if (chat == null) {
            if (!BetterRTP.getInstance().getServer().getPluginManager().isPluginEnabled("Vault"))
                return null;
            RegisteredServiceProvider<Chat> rsp = BetterRTP.getInstance().getServer().getServicesManager().getRegistration(Chat.class);
            if (rsp == null)
                return null;
            chat = rsp.getProvider();
        }
        try {
            String primary = chat.getPrimaryGroup(p);
            if (primary != null)
                primary = primary.toLowerCase();
            if (primary != null && (cooldowns.containsKey(primary) || delays.containsKey(primary)))
                return primary;
            String best = null;
            for (String key : rank)
                if (chat.playerInGroup(p, key))
                    best = key;
            return best;
        } catch (Exception e) {
            return null;
        }
    }
}

