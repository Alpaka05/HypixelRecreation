package net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.bestiary;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.commons.StringUtility;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.data.datapoints.DatapointToggles.Toggles.ToggleType;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryData;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryFamily;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryMilestones;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryRegistry;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointBestiary.PlayerBestiary;
import net.swofty.type.skyblockgeneric.entity.mob.BestiaryMob;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class BestiaryLore {
    private static final String BAR = "─────────────────";
    private static final int DESCRIPTION_WIDTH = 36;

    public static List<Text> overview(PlayerBestiary bestiary) {
        List<Text> lore = new ArrayList<>(List.of(
                Text.of("<7>The Bestiary is a compendium of"),
                Text.of("<7>mobs in SkyBlock. It contains detailed"),
                Text.of("<7>information on loot drops, your mob"),
                Text.of("<7>stats, and more!"),
                Text.empty(),
                Text.of("<7>Kill mobs within <a>Families <7>to progress"),
                Text.of("<7>and earn <a>rewards<7>, including <b>✯ Magic"),
                Text.of("<b>Find <7>bonuses towards mobs in the"),
                Text.of("<7>Family."),
                Text.empty()));
        lore.addAll(families(bestiary, BestiaryRegistry.families()));
        return lore;
    }

    static List<Text> families(PlayerBestiary bestiary, List<BestiaryFamily> families) {
        int found = (int) families.stream().filter(family -> bestiary.getKills(family) > 0).count();
        int completed = (int) families.stream()
                .filter(family -> bestiary.getTier(family) == family.maxTier()).count();
        return List.of(
                Text.of("<7>Families Found: {}", percent(found, families.size())),
                bar(found, families.size()),
                Text.empty(),
                Text.of("<7>Families Completed: {}", percent(completed, families.size())),
                bar(completed, families.size()));
    }

    static List<Text> family(SkyBlockPlayer player, BestiaryFamily family) {
        int kills = player.getBestiaryData().getKills(family);
        int deaths = family.mobIds().stream().mapToInt(player.getDeathData()::getAmount).sum();
        int tier = family.tier(kills);

        List<Text> lore = new ArrayList<>();
        BestiaryMob mob = BestiaryRegistry.mob(family.mobIds().getFirst());
        if (mob != null) {
            lore.add(mobTypes(mob));
            lore.add(Text.empty());
        }
        if (family.description() != null) {
            StringUtility.splitByWordAndLength(family.description(), DESCRIPTION_WIDTH)
                    .forEach(line -> lore.add(Text.of("<7>{}", line)));
            lore.add(Text.empty());
        }
        lore.add(Text.of("<7>Kills: <a>{:,}", kills));
        lore.add(Text.of("<7>Deaths: <a>{:,}", deaths));
        lore.add(Text.empty());

        if (tier > 0) {
            lore.add(Text.of("<a>{} Bonuses", family.name()));
            lore.addAll(bonuses(family, tier, ""));
            lore.add(Text.empty());
        }
        if (tier < family.maxTier()) {
            int current = kills - family.killsOf(tier);
            int needed = family.killsOf(tier + 1) - family.killsOf(tier);
            lore.add(Text.of("<7>Progress to Tier {:roman}: {}", tier + 1, percent(current, needed)));
            lore.add(bar(current, needed));
            lore.add(Text.empty());
        }
        if (player.getToggles().get(ToggleType.BESTIARY_OVERALL_PROGRESS)) {
            int counted = Math.min(kills, family.maxKills());
            lore.add(Text.of("<7>Overall Progress: {}", percent(counted, family.maxKills()))
                    .appendIf(tier == family.maxTier(), " <7>(<c><l>MAX!</l><7>)"));
            lore.add(bar(counted, family.maxKills()));
            if (tier < family.maxTier()) lore.add(Text.of("<8>Capped at Tier {:roman}", family.maxTier()));
            lore.add(Text.empty());
        }
        if (tier < family.maxTier()) {
            lore.add(Text.of("<7>Tier {:roman} Rewards", tier + 1));
            lore.addAll(bonuses(family, 1, "  "));
            lore.add(Text.of("  <8>+<b>1 SkyBlock XP"));
            lore.add(Text.empty());
        }
        lore.removeLast();
        return lore;
    }

    private static List<Text> bonuses(BestiaryFamily family, int tiers, String indent) {
        if (family.pest()) {
            return List.of(Text.of(indent + "<8>+<a>{:.1} <stat:farming_fortune>", BestiaryData.farmingFortune(tiers)));
        }
        List<Text> lore = new ArrayList<>(List.of(
                Text.of(indent + "<8>+<a>{} <stat:magic_find>", BestiaryData.magicFind(tiers)),
                Text.of(indent + "<8>+<a>{} <stat:strength>", BestiaryData.strength(tiers)),
                Text.of(indent + "<8>+<6>{}% <7>coin gain", BestiaryData.coinPercentage(tiers))));
        int chance = BestiaryData.extraOrbChance(tiers);
        int guaranteed = chance / 100;
        if (guaranteed > 0) lore.add(Text.of(indent + "<8>+<a>100% <7>chance for <a>+{} <7>XP orbs", guaranteed));
        if (chance % 100 > 0) {
            lore.add(Text.of(indent + "<8>+<a>{}% <7>chance for <a>+{} <7>XP orbs", chance % 100, guaranteed + 1));
        }
        return lore;
    }

    static List<Text> milestones(PlayerBestiary bestiary) {
        int tiers = bestiary.getTotalTiers();
        int milestone = bestiary.getMilestone();
        List<Text> lore = new ArrayList<>(List.of(
                Text.of("<7>Reach new <a>Milestones <7>in your Bestiary"),
                Text.of("<7>by unlocking unique Family tiers."),
                Text.empty(),
                Text.of("<7>Bonus: <8>+<a>{} <stat:health>", milestone * BestiaryMilestones.HEALTH_PER_MILESTONE),
                Text.empty(),
                Text.of("<7>Total Tiers Unlocked: <a>{:,}", tiers)));
        if (milestone < BestiaryMilestones.highest()) {
            int current = tiers % BestiaryMilestones.TIERS_PER_MILESTONE;
            lore.add(Text.of("<7>Progress to Milestone {}: {}", milestone + 1,
                    percent(current, BestiaryMilestones.TIERS_PER_MILESTONE)));
            lore.add(bar(current, BestiaryMilestones.TIERS_PER_MILESTONE));
            lore.add(Text.empty());
            lore.addAll(milestoneRewards(milestone + 1));
        }
        return lore;
    }

    static List<Text> milestoneRewards(int milestone) {
        List<Text> lore = new ArrayList<>(List.of(
                Text.of("<7>Milestone {} Rewards", milestone),
                Text.of("  <8>+<a>{} <stat:health>", BestiaryMilestones.HEALTH_PER_MILESTONE)));
        int combatXp = BestiaryMilestones.combatXp(milestone);
        if (combatXp > 0) lore.add(Text.of("  <8>+<3>{:,} <7>Combat Experience", combatXp));
        int skyBlockXp = BestiaryMilestones.skyBlockXp(milestone);
        if (skyBlockXp > 0) lore.add(Text.of("  <8>+<b>{} SkyBlock XP", skyBlockXp));
        return lore;
    }

    static Text mobTypes(BestiaryMob mob) {
        List<MobType> types = mob.getMobTypes();
        return Text.of(types.size() == 1 ? "<7>Mob Type: {}" : "<7>Mob Types: {}",
                Text.join(Text.of("<7>, "), types.stream().map(MobType::getFullDisplayName).toList()));
    }

    /** Rounded down, so that nothing reads as 100% before it is. */
    static Text percent(int current, int total) {
        double percent = total == 0 ? 0 : Math.floor(current * 1000D / total) / 10;
        String shown = percent == Math.rint(percent) ? String.valueOf((int) percent) : String.valueOf(percent);
        return Text.of(percent >= 100 ? "<a>{}%" : "<e>{}%", shown);
    }

    static Text bar(int current, int total) {
        int filled = total == 0 ? 0 : (int) ((long) current * BAR.length() / total);
        return Text.of("<3><m>{}<f>{}<r> <b>{:,}<3>/<b>{:short}", BAR.substring(0, filled), BAR.substring(filled),
                current, total);
    }
}
