package dev.drygo.ScrollCredits.Models;

public class CreditLine {

    private final String formattedText;
    private final String cleanText;
    private final float scale;

    public CreditLine(String formattedText, String cleanText, float scale) {
        this.formattedText = formattedText;
        this.cleanText = cleanText;
        this.scale = scale;
    }

    public String getFormattedText() {
        return formattedText;
    }

    public String getCleanText() {
        return cleanText;
    }

    public float getScale() {
        return scale;
    }

    public boolean hasScale() {
        return scale > 0;
    }
}