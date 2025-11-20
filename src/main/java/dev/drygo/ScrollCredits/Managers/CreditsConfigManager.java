package dev.drygo.ScrollCredits.Managers;

import dev.drygo.ScrollCredits.Models.CreditLine;
import dev.drygo.ScrollCredits.Models.DisplaySettings;
import dev.drygo.ScrollCredits.ScrollCredits;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Color;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.List;

public class CreditsConfigManager {

    private static ScrollCredits plugin;
    private static FileConfiguration config;
    private static DisplaySettings displaySettings;
    private static List<CreditLine> creditLines;
    private static double scrollSpeed;
    private static double startYOffset;
    private static double endYOffset;
    private static double lineSpacing;
    private static String worldName;
    private static double fixedX;
    private static double fixedY;
    private static double fixedZ;
    private static float fixedYaw;
    private static float fixedPitch;

    public static void init(ScrollCredits plugin) {
        CreditsConfigManager.plugin = plugin;
        config = plugin.getConfig();
        loadDisplaySettings();
        loadAnimationSettings();
        loadCreditLines();
    }

    private static void loadDisplaySettings() {
        ConfigurationSection displaySection = config.getConfigurationSection("display");
        if (displaySection == null) {
            displaySettings = DisplaySettings.defaults();
            return;
        }

        displaySettings = new DisplaySettings(
                displaySection.getBoolean("billboard", true),
                displaySection.getBoolean("see-through", false),
                displaySection.getBoolean("shadowed", true),
                displaySection.getInt("line-width", 200),
                parseColor(displaySection.getString("background-color", "0,0,0,0")),
                (byte) displaySection.getInt("default-opacity", 255),
                (float) displaySection.getDouble("default-scale", 1.0),
                (float) displaySection.getDouble("bold-scale", 1.5)
        );
    }

    private static void loadAnimationSettings() {
        ConfigurationSection animSection = config.getConfigurationSection("animation");
        if (animSection == null) {
            setDefaultAnimationSettings();
            return;
        }

        scrollSpeed = animSection.getDouble("scroll-speed", 0.015);
        startYOffset = animSection.getDouble("start-y-offset", -2.0);
        endYOffset = animSection.getDouble("end-y-offset", 4.0);
        lineSpacing = animSection.getDouble("line-spacing", 0.5);

        loadLocationSettings();
    }

    private static void loadLocationSettings() {
        ConfigurationSection locationSection = config.getConfigurationSection("animation.location");
        if (locationSection == null) {
            setDefaultLocationSettings();
            plugin.getLogger().warning("No se encontró configuración de ubicación, usando valores por defecto.");
            return;
        }

        worldName = locationSection.getString("world", "world");
        fixedX = locationSection.getDouble("x", 0.0);
        fixedY = locationSection.getDouble("y", 100.0);
        fixedZ = locationSection.getDouble("z", 0.0);
        fixedYaw = (float) locationSection.getDouble("yaw", 0.0);
        fixedPitch = (float) locationSection.getDouble("pitch", 0.0);

        plugin.getLogger().info("Ubicación de créditos cargada: " + worldName + " (" +
                fixedX + ", " + fixedY + ", " + fixedZ + ")");
    }

    private static void loadCreditLines() {
        creditLines = new ArrayList<>();
        List<String> lines = config.getStringList("credits.lines");

        if (lines.isEmpty()) {
            loadDefaultCredits();
            return;
        }

        for (String line : lines) {
            creditLines.add(parseCreditLine(line));
        }
    }

    private static CreditLine parseCreditLine(String rawLine) {
        float scale = extractScale(rawLine);
        String lineWithoutScale = removeScaleTag(rawLine);
        String formattedLine = formatColor(lineWithoutScale);
        String cleanText = org.bukkit.ChatColor.stripColor(formattedLine);
        return new CreditLine(formattedLine, cleanText, scale);
    }

    private static float extractScale(String text) {
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("<s:(\\d+\\.?\\d*)>");
        java.util.regex.Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            try {
                return Float.parseFloat(matcher.group(1));
            } catch (NumberFormatException e) {
                plugin.getLogger().warning("Valor de escala inválido en: " + text);
                return -1f;
            }
        }
        return -1f;
    }

    private static String removeScaleTag(String text) {
        return text.replaceAll("<s:\\d+\\.?\\d*>", "");
    }

    private static String formatColor(String message) {
        message = replaceHexColors(message);
        return org.bukkit.ChatColor.translateAlternateColorCodes('&', message);
    }

    private static String replaceHexColors(String message) {
        java.util.regex.Pattern hexPattern = java.util.regex.Pattern.compile("#([A-Fa-f0-9]{6})");
        java.util.regex.Matcher matcher = hexPattern.matcher(message);
        StringBuilder buffer = new StringBuilder();

        while (matcher.find()) {
            String hexColor = matcher.group(1);
            StringBuilder color = new StringBuilder("&x");
            for (char c : hexColor.toCharArray()) {
                color.append("&").append(c);
            }
            matcher.appendReplacement(buffer, color.toString());
        }
        matcher.appendTail(buffer);
        return buffer.toString();
    }

    private static void loadDefaultCredits() {
        creditLines.add(parseCreditLine("&6&l<s:2.0>TURTLE CLUB"));
        creditLines.add(parseCreditLine(""));
        creditLines.add(parseCreditLine("&7&oDesarrollado por"));
        creditLines.add(parseCreditLine("&b&l<s:1.3>Luis"));
        creditLines.add(parseCreditLine(""));
        creditLines.add(parseCreditLine("&7&oDiseño y Concepto"));
        creditLines.add(parseCreditLine("&aTurtleClub Team"));
        creditLines.add(parseCreditLine(""));
        creditLines.add(parseCreditLine("&7&oAgradecimientos Especiales"));
        creditLines.add(parseCreditLine("&eComunidad de Jugadores"));
        creditLines.add(parseCreditLine(""));
        creditLines.add(parseCreditLine("&8<s:0.8>Versión 1.0"));
        creditLines.add(parseCreditLine(""));
        creditLines.add(parseCreditLine("#FFD700&l<s:1.8>¡Gracias por Jugar!"));
    }

    private static Color parseColor(String colorStr) {
        try {
            String[] parts = colorStr.split(",");
            if (parts.length == 4) {
                int a = Integer.parseInt(parts[0].trim());
                int r = Integer.parseInt(parts[1].trim());
                int g = Integer.parseInt(parts[2].trim());
                int b = Integer.parseInt(parts[3].trim());
                return Color.fromARGB(a, r, g, b);
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Color inválido: " + colorStr + ", usando transparente");
        }
        return Color.fromARGB(0, 0, 0, 0);
    }

    private TextColor parseTextColor(String colorStr) {
        try {
            // Intentar color hexadecimal
            if (colorStr.startsWith("#")) {
                return TextColor.fromHexString(colorStr);
            }
            // Intentar NamedTextColor
            return NamedTextColor.NAMES.value(colorStr.toLowerCase());
        } catch (Exception e) {
            plugin.getLogger().warning("Color de texto inválido: " + colorStr + ", usando WHITE");
            return NamedTextColor.WHITE;
        }
    }

    private static void setDefaultLocationSettings() {
        worldName = "world";
        fixedX = 0.0;
        fixedY = 100.0;
        fixedZ = 0.0;
        fixedYaw = 0.0f;
        fixedPitch = 0.0f;
    }

    private static void setDefaultAnimationSettings() {
        scrollSpeed = 0.015;
        startYOffset = -2.0;
        endYOffset = 4.0;
        lineSpacing = 0.5;
    }

    public static DisplaySettings getDisplaySettings() {
        return displaySettings;
    }

    public static List<CreditLine> getCreditLines() {
        return new ArrayList<>(creditLines);
    }

    public static double getScrollSpeed() {
        return scrollSpeed;
    }

    public static double getStartYOffset() {
        return startYOffset;
    }

    public static double getEndYOffset() {
        return endYOffset;
    }

    public static double getLineSpacing() {
        return lineSpacing;
    }

    public static String getWorldName() {
        return worldName;
    }

    public static double getFixedX() {
        return fixedX;
    }

    public static double getFixedY() {
        return fixedY;
    }

    public static double getFixedZ() {
        return fixedZ;
    }

    public static float getFixedYaw() {
        return fixedYaw;
    }

    public static float getFixedPitch() {
        return fixedPitch;
    }
}