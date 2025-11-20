package dev.drygo.ScrollCredits.Models;

import dev.drygo.ScrollCredits.API.Events.CreditsEndEvent;
import dev.drygo.ScrollCredits.Managers.CreditsConfigManager;
import dev.drygo.ScrollCredits.Managers.CreditsManager;
import dev.drygo.ScrollCredits.ScrollCredits;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Display;
import org.bukkit.entity.TextDisplay;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;
import net.kyori.adventure.text.Component;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class CreditSession {

    private final ScrollCredits plugin;
    private final List<TextDisplay> displays;
    private final List<CreditLine> creditLines;
    private final DisplaySettings settings;

    private BukkitRunnable task;
    private int currentLine;

    private final double scrollSpeed;
    private final double startYOffset;
    private final double endYOffset;
    private final double lineSpacing;
    private final Location baseLocation;

    public CreditSession(ScrollCredits plugin) {
        this.plugin = plugin;
        this.displays = new ArrayList<>();
        this.currentLine = 0;

        // Cargar configuración
        this.creditLines = CreditsConfigManager.getCreditLines();
        this.settings = CreditsConfigManager.getDisplaySettings();
        this.scrollSpeed = CreditsConfigManager.getScrollSpeed();
        this.startYOffset = CreditsConfigManager.getStartYOffset();
        this.endYOffset = CreditsConfigManager.getEndYOffset();
        this.lineSpacing = CreditsConfigManager.getLineSpacing();

        String worldName = CreditsConfigManager.getWorldName();
        World world = Bukkit.getWorld(worldName);

        if (world == null) {
            plugin.getLogger().warning("Mundo '" + worldName + "' no encontrado! Usando mundo principal.");
            world = Bukkit.getWorlds().get(0);
        }

        this.baseLocation = new Location(
                world,
                CreditsConfigManager.getFixedX(),
                CreditsConfigManager.getFixedY(),
                CreditsConfigManager.getFixedZ(),
                CreditsConfigManager.getFixedYaw(),
                CreditsConfigManager.getFixedPitch()
        );
    }

    public void start() {
        task = new BukkitRunnable() {
            @Override
            public void run() {
                updateDisplays();
                spawnNewLine();
            }
        };
        task.runTaskTimer(plugin, 0L, 1L);

        plugin.getLogger().info("Créditos iniciados en " + baseLocation.getWorld().getName() +
                " en " + baseLocation.getBlockX() + ", " + baseLocation.getBlockY() + ", " + baseLocation.getBlockZ());
    }

    private void spawnNewLine() {
        if (currentLine >= creditLines.size()) {
            return;
        }

        if (displays.isEmpty() ||
                getDisplayY(displays.get(displays.size() - 1)) > startYOffset + lineSpacing) {

            CreditLine line = creditLines.get(currentLine);
            TextDisplay display = createTextDisplay(line);
            displays.add(display);
            currentLine++;
        }
    }

    private void updateDisplays() {
        Iterator<TextDisplay> iterator = displays.iterator();
        while (iterator.hasNext()) {
            TextDisplay display = iterator.next();

            if (!display.isValid()) {
                iterator.remove();
                continue;
            }

            // Mover el display hacia arriba
            Location loc = display.getLocation();
            loc.add(0, scrollSpeed, 0);
            display.teleport(loc);

            // Remover si está fuera de vista
            if (getDisplayY(display) > endYOffset) {
                display.remove();
                iterator.remove();
            }

            // Actualizar opacidad basada en posición
            updateOpacity(display);
        }

        // Si terminaron todos los créditos, detener
        if (currentLine >= creditLines.size() && displays.isEmpty()) {
            stop();
        }
    }

    private TextDisplay createTextDisplay(CreditLine line) {
        Location spawnLoc = getSpawnLocation();

        TextDisplay display = baseLocation.getWorld().spawn(spawnLoc, TextDisplay.class, td -> {
            Component text = LegacyComponentSerializer
                    .legacySection()
                    .deserialize(line.getFormattedText());

            td.text(text);

            if (settings.isBillboard()) {
                td.setBillboard(Display.Billboard.CENTER);
            }
            td.setAlignment(TextDisplay.TextAlignment.CENTER);
            td.setBrightness(new Display.Brightness(15, 15));
            td.setBackgroundColor(settings.getBackgroundColor());
            td.setLineWidth(settings.getLineWidth());
            td.setSeeThrough(settings.isSeeThrough());
            td.setShadowed(settings.isShadowed());
            td.setTextOpacity(settings.getDefaultOpacity());

            // Determinar escala
            float scale;
            if (line.hasScale()) {
                scale = line.getScale();
            } else {
                boolean isBold = line.getFormattedText().contains("§l");
                scale = isBold ? settings.getBoldScale() : settings.getDefaultScale();
            }

            // Aplicar transformación de escala
            Transformation transformation = td.getTransformation();
            transformation.getScale().set(scale, scale, scale);
            td.setTransformation(transformation);
        });

        return display;
    }

    private Location getSpawnLocation() {
        // Clonar la ubicación base y ajustar Y al punto de inicio
        Location spawnLoc = baseLocation.clone();
        spawnLoc.setY(baseLocation.getY() + startYOffset);
        return spawnLoc;
    }

    private double getDisplayY(TextDisplay display) {
        // Y relativa a la ubicación base
        return display.getLocation().getY() - baseLocation.getY();
    }

    private void updateOpacity(TextDisplay display) {
        double relativeY = getDisplayY(display);
        byte opacity = settings.getDefaultOpacity();

        // Fade in cuando aparece
        if (relativeY < startYOffset + 0.5) {
            double fadeProgress = (relativeY - startYOffset) / 0.5;
            opacity = (byte) (settings.getDefaultOpacity() * Math.max(0, Math.min(1, fadeProgress)));
        }
        // Fade out cuando se va
        else if (relativeY > endYOffset - 0.5) {
            double fadeProgress = (endYOffset - relativeY) / 0.5;
            opacity = (byte) (settings.getDefaultOpacity() * Math.max(0, Math.min(1, fadeProgress)));
        }

        display.setTextOpacity(opacity);
    }

    public void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }

        displays.forEach(TextDisplay::remove);
        displays.clear();

        // Notificar al manager que esta sesión terminó
        CreditsManager.removeSession();
        Bukkit.getPluginManager().callEvent(new CreditsEndEvent());

        plugin.getLogger().info("Créditos detenidos.");
    }
}