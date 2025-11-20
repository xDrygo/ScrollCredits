package dev.drygo.ScrollCredits.API;

import dev.drygo.ScrollCredits.Managers.CreditsManager;

public class ScrollCreditsAPI {
    public static void start() {
        CreditsManager.startCredits();
    }
    public static void stop() {
        CreditsManager.stopCredits();
    }
}
