package site.endmc.cosmetics.effect;

public record CosmeticEffect(String id, String name, String category, int price, String icon,
                              String particle, String sound, String shape, int count, double spread,
                              int duration, String description) { }
