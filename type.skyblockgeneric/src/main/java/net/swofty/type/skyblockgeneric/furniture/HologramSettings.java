package net.swofty.type.skyblockgeneric.furniture;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.format.NamedTextColor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** What a placed Hologram shows, stored with its furniture placement. */
public record HologramSettings(List<String> lines, @Nullable ParticleColor particles, boolean modelHidden) {
    public static final int LINES = 3;
    public static final int MAX_LINE_LENGTH = 35;

    @Getter
    @RequiredArgsConstructor
    public enum ParticleColor {
        BLACK(NamedTextColor.BLACK), DARK_BLUE(NamedTextColor.DARK_BLUE), DARK_GREEN(NamedTextColor.DARK_GREEN),
        DARK_AQUA(NamedTextColor.DARK_AQUA), DARK_RED(NamedTextColor.DARK_RED), DARK_PURPLE(NamedTextColor.DARK_PURPLE),
        GOLD(NamedTextColor.GOLD), GRAY(NamedTextColor.GRAY), DARK_GRAY(NamedTextColor.DARK_GRAY), BLUE(NamedTextColor.BLUE),
        GREEN(NamedTextColor.GREEN), AQUA(NamedTextColor.AQUA), RED(NamedTextColor.RED),
        LIGHT_PURPLE(NamedTextColor.LIGHT_PURPLE), YELLOW(NamedTextColor.YELLOW), WHITE(NamedTextColor.WHITE);

        private final NamedTextColor color;
    }

    public static HologramSettings of(FurniturePlacement placement) {
        Map<String, String> settings = placement.settings();
        List<String> lines = new ArrayList<>();
        for (int line = 0; line < LINES; line++) lines.add(settings.getOrDefault("line" + line, ""));
        String particles = settings.get("particles");
        return new HologramSettings(lines, particles == null ? null : ParticleColor.valueOf(particles),
                Boolean.parseBoolean(settings.get("modelHidden")));
    }

    public Map<String, String> serialize() {
        Map<String, String> settings = new HashMap<>();
        for (int line = 0; line < LINES; line++) settings.put("line" + line, lines.get(line));
        if (particles != null) settings.put("particles", particles.name());
        settings.put("modelHidden", String.valueOf(modelHidden));
        return settings;
    }

    public boolean hasText() {
        return lines.stream().anyMatch(line -> !line.isBlank());
    }

    /** Without any text the model comes back, otherwise nobody could find the Hologram again. */
    public HologramSettings withLine(int index, String text) {
        List<String> changed = new ArrayList<>(lines);
        changed.set(index, text);
        HologramSettings settings = new HologramSettings(changed, particles, modelHidden);
        return settings.hasText() ? settings : settings.withModelHidden(false);
    }

    /** All colors one after another, then no particles at all. */
    public HologramSettings withNextParticles() {
        int next = particles == null ? 0 : particles.ordinal() + 1;
        return new HologramSettings(lines, next < ParticleColor.values().length ? ParticleColor.values()[next] : null, modelHidden);
    }

    public HologramSettings withModelHidden(boolean hidden) {
        return new HologramSettings(lines, particles, hidden);
    }
}
