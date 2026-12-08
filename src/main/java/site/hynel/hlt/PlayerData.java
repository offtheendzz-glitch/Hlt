package site.hynel.hlt;

import java.util.UUID;

public final class PlayerData {
    public final UUID uuid;
    public int rating, kills, deaths, streak, bestStreak;
    public String icon, color;

    public PlayerData(UUID uuid, int defaultRating, String defaultIcon, String defaultColor) {
        this.uuid = uuid;
        this.rating = defaultRating;
        this.icon = defaultIcon;
        this.color = defaultColor;
    }

    public double kd() {
        return deaths == 0 ? kills : (double) kills / deaths;
    }
}
