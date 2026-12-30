package net.swofty.type.skyblockgeneric.skilltree;

import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointHOTF;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.AxeComponent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class HotfAbilityService {
    public static final String DAMAGE_BOOST = "damage_boost";
    public static final String AXE_TOSS = "axe_toss";
    public static final String MANIAC_SLICER = "maniac_slicer";

    private static final int MANA_PER_SWEEP = 100;
    private static final Map<UUID, ActiveAbility> ACTIVE = new ConcurrentHashMap<>();

    private HotfAbilityService() {
    }

    public static @Nullable TreeNodeDefinition selectedAbility(SkyBlockPlayer player) {
        SkillTreeState tree = HotfService.activeTree(player);
        String selected = tree.getSelectedAbility();
        return selected == null || tree.level(selected) <= 0 ? null : HotfService.definition().node(selected);
    }

    /** Uses the selected ability if it is ready. Every throw of an axe gets here, so waiting for it says nothing. */
    public static void use(SkyBlockPlayer player) {
        TreeNodeDefinition ability = selectedAbility(player);
        if (ability == null) return;
        DatapointHOTF.PlayerHOTFData data = HotfService.data(player);
        long now = System.currentTimeMillis();
        if (data.getAbilityReadyAt() > now) return;

        int level = HotfPerks.abilityLevel(HotfService.activeTree(player).level(HotfService.CENTER));
        double sweep = 0;
        if (ability.id().equals(MANIAC_SLICER)) {
            sweep = sweepForMana(player.getMana());
            player.setMana(0);
        }
        ACTIVE.values().removeIf(ActiveAbility::expired);
        ACTIVE.put(player.getUuid(), new ActiveAbility(ability.id(), sweep, now + durationSeconds(ability.id(), level) * 1000L));

        int cooldown = cooldownSeconds(ability.id(), level);
        data.setAbilityReadyAt(now + cooldown * 1000L);
        HotfService.save(player);
        player.sendMessage("<a>You used your <6>{} <a>Axe Ability!", ability.name());
        player.scheduler().buildTask(() -> player.sendMessage("<6>{} <a>is now available!", ability.name()))
                .delay(TaskSchedule.seconds(cooldown)).schedule();
    }

    static double sweepForMana(double mana) {
        return Math.floor(mana / MANA_PER_SWEEP);
    }

    static int durationSeconds(String ability, int level) {
        return ability.equals(MANIAC_SLICER) ? 15 + 5 * level : 10;
    }

    static int cooldownSeconds(String ability, int level) {
        return switch (ability) {
            case DAMAGE_BOOST -> 215 - 5 * level;
            case AXE_TOSS -> 121 - level;
            default -> 61 - level;
        };
    }

    public static boolean isActive(SkyBlockPlayer player, String ability) {
        ActiveAbility active = ACTIVE.get(player.getUuid());
        return active != null && !active.expired() && active.id().equals(ability);
    }

    public static ItemStatistics statistics(SkyBlockPlayer player) {
        return isActive(player, MANIAC_SLICER)
                ? ItemStatistics.builder().withBase(ItemStatistic.SWEEP, ACTIVE.get(player.getUuid()).sweep()).build()
                : ItemStatistics.empty();
    }

    public static double damageMultiplier(SkyBlockPlayer player) {
        return isActive(player, DAMAGE_BOOST) && HotfPerks.onGalatea()
                && new SkyBlockItem(player.getItemInMainHand()).hasComponent(AxeComponent.class) ? 2 : 1;
    }

    private record ActiveAbility(String id, double sweep, long expiresAt) {
        private boolean expired() {
            return System.currentTimeMillis() >= expiresAt;
        }
    }
}
