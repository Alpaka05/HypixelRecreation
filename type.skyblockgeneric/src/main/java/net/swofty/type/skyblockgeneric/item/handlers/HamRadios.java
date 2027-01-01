package net.swofty.type.skyblockgeneric.item.handlers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.timer.ExecutionType;
import net.minestom.server.timer.Scheduler;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributeRadioChannel;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.ItemRequirementsComponent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

/** The Blazetekk Ham Radio: it strengthens two players on the same channel, and a lone one half as much. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class HamRadios {
    static final double RANGE = 110;
    private static final int INVENTORY_SLOTS = 36;
    private static final ItemStatistics PAIRED = ItemStatistics.builder().withBase(ItemStatistic.DEFENSE, 60D)
            .withBase(ItemStatistic.TRUE_DEFENSE, 40D).withBase(ItemStatistic.COMBAT_WISDOM, 5D)
            .withBase(ItemStatistic.VITALITY, 2D).build();
    private static final ItemStatistics ALONE = ItemStatistics.multiply(PAIRED, 0.5);
    private static final List<Channel> CHANNELS = List.of(
            new Channel("610 AM", "... brz ..."), new Channel("S&R 40.5 FM", ".. grz ... rrzz .."),
            new Channel("SETI.930Mhz", ".. gblgb .. bz .."), new Channel("1512 AM", "... brz .. brz ..."),
            new Channel("Bluetooth 2.48 GHz", "- zoom -"), new Channel("2325 XM", ".. grchz .."),
            new Channel("Infrared", "zzz"), new Channel("GPS.1227Mhz", "... googl ..."), new Channel("103.5 FM", "... ?"));

    /** How many others are on the channel of each player who carries a radio. */
    private static volatile Map<UUID, Integer> enjoyers = Map.of();

    public static void start(Scheduler scheduler) {
        scheduler.submitTask(() -> {
            update(SkyBlockGenericLoader.getLoadedPlayers());
            return TaskSchedule.seconds(1);
        }, ExecutionType.TICK_END);
    }

    static void update(List<SkyBlockPlayer> players) {
        Map<SkyBlockPlayer, Integer> tuned = new HashMap<>();
        for (SkyBlockPlayer player : players) {
            SkyBlockItem radio = player.getInstance() == null ? null : carriedRadio(player);
            if (radio != null) tuned.put(player, channel(radio));
        }
        Map<UUID, Integer> counts = new HashMap<>();
        tuned.forEach((player, channel) -> counts.put(player.getUuid(), (int) tuned.entrySet().stream()
                .filter(other -> other.getKey() != player && other.getValue().equals(channel)
                        && other.getKey().getInstance() == player.getInstance()
                        && other.getKey().getPosition().distance(player.getPosition()) <= RANGE)
                .count()));
        enjoyers = Map.copyOf(counts);
    }

    public static ItemStatistics statistics(SkyBlockPlayer player) {
        return switch (enjoyers.get(player.getUuid())) {
            case 0 -> ALONE;
            case 1 -> PAIRED;
            case null, default -> ItemStatistics.empty();
        };
    }

    public static void switchChannel(SkyBlockPlayer player, SkyBlockItem radio) {
        int next = (channel(radio) + 1) % CHANNELS.size();
        attribute(radio).setValue(next);
        player.setItemInHand(radio);
        player.sendMessage("<7>{}", CHANNELS.get(next).noise());
    }

    public static List<String> lore(SkyBlockItem radio, @Nullable SkyBlockPlayer viewer) {
        int nearby = viewer == null ? 0 : enjoyers.getOrDefault(viewer.getUuid(), 0);
        return List.of("<6>Ability: Telecommunications",
                "<7>If exactly two players within <a>110 <7>blocks are",
                "<7>on the same channel, both gain:",
                " <a>+60 <stat:defense>",
                " <f>+40 <stat:true_defense>",
                " <3>+5 <stat:combat_wisdom>",
                " <4>+2 <stat:vitality>",
                "<8>Earn half stats while alone!",
                "",
                "<6>Ability: Tuning 4 Dummies <e><l>CLICK",
                "<7>Switches to the next radio channel.",
                "",
                "<7>Your channel: <b>" + CHANNELS.get(channel(radio)).name(),
                "<7>Nearby: <b>" + nearby + " enjoyers");
    }

    private static @Nullable SkyBlockItem carriedRadio(SkyBlockPlayer player) {
        for (int slot = 0; slot < INVENTORY_SLOTS; slot++) {
            ItemStack stack = player.getInventory().getItemStack(slot);
            if (stack.material() != Material.PLAYER_HEAD) continue;
            SkyBlockItem item = new SkyBlockItem(stack);
            if (item.getAttributeHandler().getPotentialType() == ItemType.BLAZETEKK_HAM_RADIO
                    && ItemRequirementsComponent.canUse(item, player)) return item;
        }
        return null;
    }

    private static int channel(SkyBlockItem radio) {
        return Math.floorMod(attribute(radio).getValue(), CHANNELS.size());
    }

    private static ItemAttributeRadioChannel attribute(SkyBlockItem radio) {
        return (ItemAttributeRadioChannel) radio.getAttribute("radio_channel");
    }

    private record Channel(String name, String noise) {
    }
}
