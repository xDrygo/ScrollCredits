package dev.drygo.ScrollCredits.Utils;


import dev.drygo.ScrollCredits.Commands.ScrollCreditsCommand;
import dev.drygo.ScrollCredits.Commands.ScrollCreditsTabCompleter;
import dev.drygo.ScrollCredits.Managers.ConfigManager;
import dev.drygo.ScrollCredits.ScrollCredits;

import java.util.Objects;

public class LoadUtils {

    private static ScrollCredits plugin;

    public static void init(ScrollCredits plugin) {
        LoadUtils.plugin = plugin;
    }

    public static void loadFeatures() {
        loadFiles();
        loadCommands();
        loadListeners();
        loadPlaceholderAPI();
    }

    public static void loadFiles() {
        ConfigManager.loadConfig();
        ConfigManager.reloadMessages();
        ConfigManager.setPrefix(ConfigManager.getMessageConfig().getString("prefix"));
    }

    private static void loadListeners() {
        /*
        plugin.getServer().getPluginManager().registerEvents(new MenuListener(), plugin);

         */
    }

    private static void loadCommands() {
        if (plugin.getCommand("scrollcredits") == null) {
            plugin.getLogger().severe("❌ Error: /scrollcredits command is not registered in plugin.yml");
        } else {
            Objects.requireNonNull(plugin.getCommand("scrollcredits")).setExecutor(new ScrollCreditsCommand(plugin));
            Objects.requireNonNull(plugin.getCommand("scrollcredits")).setTabCompleter(new ScrollCreditsTabCompleter());
            plugin.getLogger().info("✅ /scrollcredits command was successfully loaded.");
        }
    }

    private static void loadPlaceholderAPI() {
        /*
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new XAirDropsExpansion(plugin).register();
            plugin.getLogger().info("✅ PlaceholderAPI detected. PAPI dependency successfully loaded.");
        } else {
            plugin.getLogger().warning("⚠ PlaceholderAPI not detected. Disabling plugin...");
            plugin.getServer().getPluginManager().disablePlugin(plugin);
        }
         */
    }
}
