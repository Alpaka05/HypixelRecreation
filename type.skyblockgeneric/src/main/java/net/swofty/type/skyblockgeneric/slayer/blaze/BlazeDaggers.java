package net.swofty.type.skyblockgeneric.slayer.blaze;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemUpdater;
import net.swofty.type.skyblockgeneric.item.upgrade.PowerScrolls;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.AttackService;
import net.swofty.type.skyblockgeneric.utility.HitType;
import org.jetbrains.annotations.Nullable;

/**
 * The Blaze slayer daggers, their attunements and their abilities.
 *
 * <p>Two lines, each switching between two attunements on right click:
 * <ul>
 *   <li>Firedust → Kindlebane → Pyrochaos: Ashen (stone sword look) / Auric (golden sword look)</li>
 *   <li>Twilight → Mawdredge → Deathripper: Spirit (iron sword look) / Crystal (diamond sword look)</li>
 * </ul>
 * Hypixel's internal ids for them are FIREDUST, BURSTFIRE, HEARTFIRE and MAWDUST, BURSTMAW,
 * HEARTMAW. Switching shows the attunement as a title, which SkyHanni's dagger helper reads, and the
 * lore carries {@code Attuned: Ashen}, which it reads from the inventory.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class BlazeDaggers {
    private static final int ABILITY_DELAY_TICKS = 120;
    private static final double BURNING_VENGEANCE_CAP = 25_000_000;

    private static final Map<ItemType, Dagger> DAGGERS = Map.of(
        ItemType.FIREDUST_DAGGER, new Dagger(Line.FIREDUST, 1.2, 1.1, 15),
        ItemType.BURSTFIRE_DAGGER, new Dagger(Line.FIREDUST, 1.5, 1.2, 30),
        ItemType.HEARTFIRE_DAGGER, new Dagger(Line.FIREDUST, 2, 1.5, 45),
        ItemType.STARRED_HEARTFIRE_DAGGER, new Dagger(Line.FIREDUST, 2, 1.5, 45),
        ItemType.MAWDUST_DAGGER, new Dagger(Line.TWILIGHT, 1.5, 1.2, 15),
        ItemType.BURSTMAW_DAGGER, new Dagger(Line.TWILIGHT, 2.5, 1.5, 30),
        ItemType.HEARTMAW_DAGGER, new Dagger(Line.TWILIGHT, 3.5, 2, 45),
        ItemType.STARRED_HEARTMAW_DAGGER, new Dagger(Line.TWILIGHT, 3.5, 2, 45)
    );

    private static @Nullable Dagger daggerOf(@Nullable SkyBlockItem item) {
        ItemType type = item == null ? null : item.getAttributeHandler().getPotentialType();
        return type == null ? null : DAGGERS.get(type);
    }

    public static boolean isDagger(@Nullable SkyBlockItem item) {
        return daggerOf(item) != null;
    }

    /** The attunement the dagger is set to, or null if the item is no blaze dagger. */
    public static @Nullable Attunement attunementOf(@Nullable SkyBlockItem item) {
        Dagger dagger = daggerOf(item);
        if (dagger == null) {
            return null;
        }
        String stored = (String) item.getAttribute("blaze_attunement").getValue();
        return dagger.line().second.name().equals(stored) ? dagger.line().second : dagger.line().first;
    }

    /** Whether the dagger is on the second of its two attunements (golden / diamond sword look). */
    public static boolean onSecondMode(SkyBlockItem item) {
        Dagger dagger = daggerOf(item);
        return dagger != null && attunementOf(item) == dagger.line().second;
    }

    /** The vanilla look Hypixel switches the dagger to on its second attunement. */
    public static @Nullable String secondModeModel(SkyBlockItem item) {
        Dagger dagger = daggerOf(item);
        return dagger == null ? null : dagger.line().secondModel;
    }

    /** Right click: swap to the other attunement, show it as a title, update the held item. */
    public static void attune(SkyBlockPlayer player, SkyBlockItem item) {
        Dagger dagger = daggerOf(item);
        if (dagger == null) {
            return;
        }
        Attunement next = onSecondMode(item) ? dagger.line().first : dagger.line().second;
        item.getAttribute("blaze_attunement").setValue(next.name());
        player.setItemInMainHand(PlayerItemUpdater.playerUpdate(player, item.getItemStack()).build());
        player.showTitle(Title.title(Text.of(next.formatted()).asComponent(), Component.empty(),
            Title.Times.times(Duration.ZERO, Duration.ofMillis(800), Duration.ofMillis(200))));
        player.playSound(Sound.sound(Key.key("entity.blaze.shoot"), Sound.Source.PLAYER, 0.6f, 1.6f));
        PowerScrolls.trigger(player, item);
    }

    /** How much more a hit with this item does to a mob of these types; 1 for anything but a blaze dagger. */
    public static double damageMultiplier(@Nullable SkyBlockItem item, List<MobType> mobTypes) {
        Dagger dagger = daggerOf(item);
        if (dagger == null) {
            return 1;
        }
        double multiplier = mobTypes.contains(MobType.INFERNAL) ? dagger.infernalDamage() : 1;
        return mobTypes.contains(dagger.line().secondaryTarget) ? multiplier * dagger.secondaryDamage() : multiplier;
    }

    /** The Combat Wisdom this item adds for killing a mob of these types. */
    public static double combatWisdom(@Nullable SkyBlockItem item, List<MobType> mobTypes) {
        Dagger dagger = daggerOf(item);
        return dagger != null && mobTypes.contains(MobType.INFERNAL) ? dagger.combatWisdom() : 0;
    }

    /**
     * The dagger's strike made a Hellion Shield change its attunement: Burning Vengeance repeats the
     * strikes that led there, Wraith Drain heals, both six seconds later.
     */
    static void onShieldSwitch(SkyBlockPlayer player, SkyBlockItem item, SkyBlockMob mob, double recentDamage) {
        Dagger dagger = daggerOf(item);
        if (dagger == null) {
            return;
        }
        if (dagger.line() == Line.FIREDUST) {
            float repeated = (float) burningVengeance(recentDamage);
            mob.scheduler().buildTask(() -> AttackService.applyHit(player, mob, repeated, false, HitType.ENCHANTMENT))
                .delay(TaskSchedule.tick(ABILITY_DELAY_TICKS)).schedule();
        } else {
            player.scheduler().buildTask(() -> {
                float max = player.getMaxHealth();
                player.setHealth((float) Math.min(max, player.getHealth() + wraithDrain(max)));
            }).delay(TaskSchedule.tick(ABILITY_DELAY_TICKS)).schedule();
        }
    }

    static double burningVengeance(double recentDamage) {
        return Math.min(BURNING_VENGEANCE_CAP, recentDamage);
    }

    static double wraithDrain(double maxHealth) {
        return 200 + maxHealth * 0.04;
    }

    /** The dagger's lore between its stats and its rarity, or an empty list for any other item. */
    public static List<Text> lore(SkyBlockItem item) {
        Dagger dagger = daggerOf(item);
        if (dagger == null) {
            return List.of();
        }
        Line line = dagger.line();
        Attunement current = attunementOf(item);
        String infernal = MobType.INFERNAL.getColor() + MobType.INFERNAL.getNameTagSymbol() + " " + MobType.INFERNAL.getDisplayName();
        String secondary = line.secondaryTarget.getColor() + line.secondaryTarget.getNameTagSymbol() + " " + line.secondaryTarget.getDisplayName();

        List<Text> lore = new ArrayList<>();
        lore.add(Text.of("<7>Deal <c>{}x <7>damage to " + infernal + " <7>mobs.", number(dagger.infernalDamage())));
        lore.add(Text.of("<7>Deal <c>{}x <7>damage to " + secondary + " <7>mobs.", number(dagger.secondaryDamage())));
        lore.add(Text.of("<7>Gain <3>+{} Combat Wisdom <7>against", dagger.combatWisdom()));
        lore.add(Text.of(infernal + " <7>mobs."));
        lore.add(Text.literal(" "));
        lore.add(Text.of("<6>Ability: Attunement  <e><l>RIGHT CLICK"));
        lore.addAll(Text.of("<7><wrap:40>Swap between " + line.first.colourTag() + "{}<7> and " + line.second.colourTag()
                + "{}<7> mode in order to attack through Hellion Shields.</wrap>",
            line.first.cleanName(), line.second.cleanName()).lines());
        lore.add(Text.literal(" "));
        lore.add(Text.of("<7>Attuned: " + current.colourTag() + "{}", current.cleanName()));
        lore.add(Text.literal(" "));
        lore.add(Text.of("<6>Ability: {}", line.abilityName));
        lore.addAll(Text.of("<7><wrap:40>" + line.abilityDescription + "</wrap>").lines());
        return lore;
    }

    private static String number(double value) {
        return value == Math.rint(value) ? Long.toString((long) value) : Double.toString(value);
    }

    private enum Line {
        FIREDUST(Attunement.ASHEN, Attunement.AURIC, "minecraft:golden_sword", MobType.WITHER, "Burning Vengeance ﬗ",
            "On hit, <c>repeat<7> the last 8 hits of dealt damage after <a>6s<7> if the Hellion Shield has switched attunement."),
        TWILIGHT(Attunement.SPIRIT, Attunement.CRYSTAL, "minecraft:diamond_sword", MobType.SKELETAL, "Wraith Drain",
            "On hit, heal for <c>200<7> + <c>4%❤<7> after <a>6s<7> if the Hellion Shield has switched attunement.");

        private final Attunement first;
        private final Attunement second;
        private final String secondModel;
        /** The mob type this line does extra damage to besides Infernal. */
        private final MobType secondaryTarget;
        private final String abilityName;
        private final String abilityDescription;

        Line(Attunement first, Attunement second, String secondModel, MobType secondaryTarget,
             String abilityName, String abilityDescription) {
            this.first = first;
            this.second = second;
            this.secondModel = secondModel;
            this.secondaryTarget = secondaryTarget;
            this.abilityName = abilityName;
            this.abilityDescription = abilityDescription;
        }
    }

    private record Dagger(Line line, double infernalDamage, double secondaryDamage, int combatWisdom) {
    }
}
