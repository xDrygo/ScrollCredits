package dev.drygo.ScrollCredits.Managers;

import dev.drygo.ScrollCredits.API.Events.CreditsEndEvent;
import dev.drygo.ScrollCredits.API.Events.CreditsStartEvent;
import dev.drygo.ScrollCredits.Models.CreditSession;
import dev.drygo.ScrollCredits.ScrollCredits;
import org.bukkit.Bukkit;

public class CreditsManager {

    private static ScrollCredits plugin;
    private static CreditSession activeSession;

    public static void startCredits() {
        if (activeSession != null) {
            stopCredits();
        }

        Bukkit.getPluginManager().callEvent(new CreditsStartEvent());
        activeSession = new CreditSession(plugin);
        activeSession.start();
    }

    public static void stopCredits() {
        if (activeSession != null) {
            activeSession.stop();
            Bukkit.getPluginManager().callEvent(new CreditsEndEvent());
            activeSession = null;
        }
    }

    public static boolean hasActiveCredits() {
        return activeSession != null;
    }

    public static void cleanup() {
        stopCredits();
    }

    public static void removeSession() {
        activeSession = null;
    }

    public static void init(ScrollCredits plugin) {
        CreditsManager.plugin = plugin;
    }
}
