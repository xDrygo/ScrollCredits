package dev.drygo.ScrollCredits.Models;

import org.bukkit.Color;

public class DisplaySettings {

    private final boolean billboard;
    private final boolean seeThrough;
    private final boolean shadowed;
    private final int lineWidth;
    private final Color backgroundColor;
    private final byte defaultOpacity;
    private final float defaultScale;
    private final float boldScale;

    public DisplaySettings(boolean billboard, boolean seeThrough, boolean shadowed,
                           int lineWidth, Color backgroundColor, byte defaultOpacity,
                           float defaultScale, float boldScale) {
        this.billboard = billboard;
        this.seeThrough = seeThrough;
        this.shadowed = shadowed;
        this.lineWidth = lineWidth;
        this.backgroundColor = backgroundColor;
        this.defaultOpacity = defaultOpacity;
        this.defaultScale = defaultScale;
        this.boldScale = boldScale;
    }

    public static DisplaySettings defaults() {
        return new DisplaySettings(
                true,
                false,
                true,
                200,
                Color.fromARGB(0, 0, 0, 0),
                (byte) 255,
                1.0f,
                1.5f
        );
    }

    public boolean isBillboard() {
        return billboard;
    }

    public boolean isSeeThrough() {
        return seeThrough;
    }

    public boolean isShadowed() {
        return shadowed;
    }

    public int getLineWidth() {
        return lineWidth;
    }

    public Color getBackgroundColor() {
        return backgroundColor;
    }

    public byte getDefaultOpacity() {
        return defaultOpacity;
    }

    public float getDefaultScale() {
        return defaultScale;
    }

    public float getBoldScale() {
        return boldScale;
    }
}