package net.swofty.type.skyblockgeneric.community.project;

import net.swofty.commons.StringUtility;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.user.categories.Rank;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** What is engraved on the item a City Project hands out for enough contributions. */
public record Memento(UUID earner, Rank rank, String username, int contributions, long earnedAt) {

    public static Memento earnedBy(SkyBlockPlayer player, int contributions, long now) {
        return new Memento(player.getUuid(), player.getRank(), player.getUsername(), contributions, now);
    }

    public void engrave(SkyBlockItem item) {
        item.getAttributeHandler().setMemento(String.join(";", earner.toString(), rank.name(), username,
                String.valueOf(contributions), String.valueOf(earnedAt)));
    }

    public static @Nullable Memento of(SkyBlockItem item) {
        String engraved = item.getAttributeHandler().getMemento();
        if (engraved.isEmpty()) return null;
        String[] parts = engraved.split(";");
        return new Memento(UUID.fromString(parts[0]), Rank.valueOf(parts[1]), parts[2], Integer.parseInt(parts[3]),
                Long.parseLong(parts[4]));
    }

    public static List<String> lore(SkyBlockItem item, @Nullable SkyBlockPlayer holder) {
        List<Text> lore = new ArrayList<>();
        CityProjectRegistry.getProjects().stream()
                .filter(project -> project.bonuses().stream()
                        .anyMatch(bonus -> bonus.memento() == item.getAttributeHandler().getPotentialType()))
                .findFirst().ifPresent(project -> {
                    lore.add(Text.of("<7>Commemorates your participation in"));
                    lore.add(Text.of("<7>the <b>{} <7>city project.", project.name()));
                });
        Memento memento = of(item);
        if (memento != null) {
            lore.add(Text.empty());
            if (holder != null && holder.getUuid().equals(memento.earner())) {
                lore.add(Text.of("<7>Earned by: {}", memento.rank().displayName(memento.username())));
            }
            lore.add(Text.of("<7>Total Contributions: <a>{}", memento.contributions()));
            lore.add(Text.of("<8>{}", StringUtility.formatAsDate(memento.earnedAt())));
        }
        lore.add(Text.empty());
        lore.add(Text.of("<8>Memento acquirer name becomes"));
        lore.add(Text.of("<8>hidden if traded."));
        return lore.stream().map(Text::serialize).toList();
    }
}
