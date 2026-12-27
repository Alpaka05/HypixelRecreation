package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.minestom.server.particle.Particle;
import net.minestom.server.tag.Tag;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityRegistry;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility.AbilityActivation;
import net.swofty.type.skyblockgeneric.item.handlers.equipment.CrimsonEquipment;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetRegistry;
import net.swofty.type.skyblockgeneric.item.set.effects.HollowSpiritEffect;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.TemporaryConditionalStatistic;

import java.util.List;

/** The Hollow Wand combines two clicks into a spell that is paid with the Spirit stacks of Hollow Armor. */
public final class HollowWand {
    private static final Tag<Click> FIRST_CLICK = Tag.Transient("hollow-wand-click");
    private static final double RANGE = 25;
    private static final int TARGETS = 5;
    private static final int RAGING_WIND_LIMIT = 3;

    private HollowWand() {
    }

    private enum Click {
        LEFT,
        RIGHT
    }

    public enum Spell {
        SPIRIT_SPARK("Spirit Spark", "<c>✤✤", 10, "<7>Heal yourself and up to <a>5 <7>players within <a>25 <7>blocks for <c>8%❤ max HP<7>."),
        HOLLOWED_RUSH("Hollowed Rush", "<b>✦✦", 15, "<7>Grant up to <a>5 <7>players within <a>25 <7>blocks <b>+1.3x Mana Regen <7>for <a>6s<7>."),
        RAGING_WIND("Raging Wind", "<b>✦<c>✤", 20, "<7>Grant up to <a>5 <7>players within <a>25 <7>blocks <c>+30% Damage <7>and <c>+10 Ferocity <7>for <a>20s<7>. Stacks up to <a>3 <7>times."),
        ICHOR_POOL("Ichor Pool", "<c>✤<b>✦", 30, "<7>Spawn a pool with <a>8 <7>block radius. Up to 5 players standing within this pool gain <c>+1.2x Damage <7>and <c>+40 Ferocity<7>. Pool lasts for <a>20s<7>.");

        private final String name;
        private final String combination;
        private final int cost;
        private final String description;

        Spell(String name, String combination, int cost, String description) {
            this.name = name;
            this.combination = combination;
            this.cost = cost;
            this.description = description;
        }

        private String loreLine() {
            return "<8>⊳ [" + combination + "<8>] <d>" + name + " <8>(<6>" + cost + " ⚶<8>)";
        }

        public Text info() {
            return Text.parse("<6>Spell: " + name + " <8>[" + combination + "<8>] (<6>" + cost + " ⚶<8>)\n" + description);
        }

        private static Spell of(Click first, Click second) {
            if (first == Click.LEFT) return second == Click.LEFT ? SPIRIT_SPARK : ICHOR_POOL;
            return second == Click.RIGHT ? HOLLOWED_RUSH : RAGING_WIND;
        }
    }

    static void registerAll() {
        StringBuilder spells = new StringBuilder("<7>Cast a stack of <8>[<b>✦<8>]<7>. Combine stacks to cast different spells!");
        for (Spell spell : Spell.values()) spells.append("\n").append(spell.loreLine());
        spells.append("\n<8>Type '/wandinfo' for detailed ability info.");

        register("HOLLOW_SPIRIT_LEFT", AbilityActivation.LEFT_CLICK, Click.LEFT, "<7>Cast a stack of <8>[<c>✤<8>]<7>.");
        register("HOLLOW_SPIRIT_RIGHT", AbilityActivation.RIGHT_CLICK, Click.RIGHT, spells.toString());
    }

    private static void register(String id, AbilityActivation activation, Click click, String description) {
        AbilityRegistry.register(new RegisteredAbility(id, "Hollow Spirit", (_, _) -> description, activation, 0,
                new RegisteredAbility.NoAbilityCost(), (player, _, _, _) -> {
            onClick(player, click);
            return true;
        }));
    }

    private static void onClick(SkyBlockPlayer player, Click click) {
        Click first = player.getTag(FIRST_CLICK);
        if (first == null) {
            player.setTag(FIRST_CLICK, click);
            return;
        }
        player.removeTag(FIRST_CLICK);

        Spell spell = Spell.of(first, click);
        ArmorSetContext context = ArmorSetContext.of(ArmorSetRegistry.HOLLOW, player);
        HollowSpiritEffect spirit = HollowSpiritEffect.instance();
        if (!spirit.isActive(context) || !spirit.consumeStacks(context, spell.cost)) {
            player.sendMessage("<c>You don't have enough <6>⚶ Spirit <c>to cast {}!", spell.name);
            return;
        }
        cast(player, spell);
    }

    private static void cast(SkyBlockPlayer player, Spell spell) {
        List<SkyBlockPlayer> targets = CrimsonWeapons.nearbyPlayers(player, player.getPosition(), RANGE).stream()
                .sorted((a, b) -> Boolean.compare(b == player, a == player))
                .limit(spell == Spell.SPIRIT_SPARK ? TARGETS + 1 : TARGETS)
                .toList();
        switch (spell) {
            case SPIRIT_SPARK -> targets.stream().filter(CrimsonEquipment::canReceiveHealing).forEach(target ->
                    target.setHealth(Math.min(target.getMaxHealth(), target.getHealth() + target.getMaxHealth() * 0.08f)));
            case HOLLOWED_RUSH -> targets.forEach(target -> target.getStatistics().boostManaRegeneration(1.3, 6 * 20));
            case RAGING_WIND -> targets.stream().filter(HollowWand::canStackRagingWind).forEach(target ->
                    CrimsonWeapons.boost(target, Spell.RAGING_WIND.name, 20, ItemStatistics.builder()
                            .withAdditive(ItemStatistic.DAMAGE, 0.3)
                            .withBase(ItemStatistic.FEROCITY, 10D).build()));
            case ICHOR_POOL -> spawnIchorPool(player);
        }
        player.playSuccessSound();
    }

    private static boolean canStackRagingWind(SkyBlockPlayer player) {
        return player.getStatistics().getDisplayableActiveEffects().stream()
                .filter(effect -> Spell.RAGING_WIND.name.equals(effect.getDisplayName())).count() < RAGING_WIND_LIMIT;
    }

    private static void spawnIchorPool(SkyBlockPlayer player) {
        Instance instance = player.getInstance();
        Pos center = player.getPosition();
        long end = System.currentTimeMillis() + 20_000;
        ItemStatistics bonus = ItemStatistics.builder()
                .withMultiplicative(ItemStatistic.DAMAGE, 1.2)
                .withBase(ItemStatistic.FEROCITY, 40D).build();
        Tag<Long> poolBonus = Tag.Transient("ichor-pool");

        MinecraftServer.getSchedulerManager().submitTask(() -> {
            if (System.currentTimeMillis() >= end) return TaskSchedule.stop();
            CrimsonWeapons.particles(instance, Particle.FALLING_HONEY, center, 8, 80);
            instance.getPlayers().stream()
                    .filter(SkyBlockPlayer.class::isInstance)
                    .map(SkyBlockPlayer.class::cast)
                    .filter(target -> target.getPosition().distance(center) <= 8)
                    .limit(TARGETS)
                    .forEach(target -> {
                        Long active = target.getTag(poolBonus);
                        long now = System.currentTimeMillis();
                        target.setTag(poolBonus, now + 750);
                        if (active != null && active > now) return;
                        target.getStatistics().boostStatistic(TemporaryConditionalStatistic.builder()
                                .withStatistics(_ -> bonus)
                                .withExpiry(holder -> holder.getTag(poolBonus) > System.currentTimeMillis())
                                .build());
                    });
            return TaskSchedule.tick(10);
        });
    }
}
