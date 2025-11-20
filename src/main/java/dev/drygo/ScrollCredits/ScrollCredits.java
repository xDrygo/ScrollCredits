package dev.drygo.ScrollCredits;

import dev.drygo.ScrollCredits.Managers.ConfigManager;
import dev.drygo.ScrollCredits.Managers.CreditsManager;
import dev.drygo.ScrollCredits.Utils.ChatUtils;
import dev.drygo.ScrollCredits.Utils.DebugUtils;
import dev.drygo.ScrollCredits.Utils.LoadUtils;
import dev.drygo.ScrollCredits.Utils.LogsUtils;
import org.bukkit.plugin.java.JavaPlugin;

public class ScrollCredits extends JavaPlugin {
    public String prefix;
    public String version;

    @Override
    public void onEnable() {
        version = getDescription().getVersion();
        DebugUtils.init(this);
        ConfigManager.init(this);
        CreditsManager.init(this);
        ChatUtils.init(this);
        LogsUtils.init(this);
        LoadUtils.init(this);
        LoadUtils.loadFeatures();
        LogsUtils.sendStartupMessage();
    }

    @Override
    public void onDisable() {
        LogsUtils.sendShutdownMessage();
    }
}
