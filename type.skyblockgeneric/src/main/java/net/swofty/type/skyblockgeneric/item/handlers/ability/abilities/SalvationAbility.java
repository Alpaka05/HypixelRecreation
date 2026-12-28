package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import lombok.NonNull;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.minestom.server.tag.Tag;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.generic.data.datapoints.DatapointInteger;
import net.swofty.type.skyblockgeneric.event.actions.player.mobdamage.PlayerActionArrowDamageMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.item.handlers.ability.TeleportPath;
import net.swofty.type.skyblockgeneric.user.SkyBlockActionBar;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

/** The Terminator's beam, charged by three arrow hits. */
public final class SalvationAbility extends RegisteredAbility {
    private static final int HITS_REQUIRED = 3;
    private static final int MAX_TARGETS = 5;
    private static final double RANGE = 32;
    private static final double HIT_MARGIN = 0.5;
    /** Outweighs that the Terminator divides Crit Chance by 4. */
    private static final double GUARANTEED_CRIT = 1_000;
    private static final int INDICATOR_TICKS = 40;
    private static final List<String> INDICATORS = List.of("<c><l>T1", "<6><l>T2", "<a><l>T3!");
    private static final Tag<Integer> HITS = Tag.Transient("salvation-hits");

    public SalvationAbility() {
        super("SALVATION", "Salvation",
                (_, _) -> "<7>Can be cast after landing <6>3 <7>hits. Shoot a beam, penetrating up to <e>5 <7>enemies. The beam always crits.",
                AbilityActivation.LEFT_CLICK, 5, new ChargedSoulflowCost(),
                (player, _, _, _) -> shoot(player));
    }

    public static void onArrowHit(SkyBlockPlayer player) {
        int hits = Math.min(HITS_REQUIRED, hits(player) + 1);
        player.setTag(HITS, hits);
        SkyBlockActionBar.getFor(player).addReplacement(SkyBlockActionBar.BarSection.ABILITY,
                Text.of(INDICATORS.get(hits - 1)), INDICATOR_TICKS, hits);
    }

    private static int hits(SkyBlockPlayer player) {
        Integer hits = player.getTag(HITS);
        return hits == null ? 0 : hits;
    }

    private static boolean shoot(SkyBlockPlayer player) {
        Instance instance = player.getInstance();
        Pos eyes = player.getPosition().add(0, player.getEyeHeight(), 0);
        double length = eyes.distance(TeleportPath.crosshair(player, RANGE));
        for (double distance = 1; distance <= length; distance++) {
            instance.sendGroupedPacket(new ParticlePacket(Particle.WITCH, eyes.add(eyes.direction().mul(distance)), Vec.ZERO, 0, 2));
        }

        player.removeTag(HITS);
        SkyBlockItem arrow = player.getArrow();
        ItemStatistics ammunition = (arrow == null ? ItemStatistics.empty() : arrow.getAttributeHandler().getStatistics())
                .addBase(ItemStatistic.CRITICAL_CHANCE, GUARANTEED_CRIT);
        AbilityDamage.mobsInSight(player, RANGE, HIT_MARGIN).stream().limit(MAX_TARGETS)
                .forEach(mob -> PlayerActionArrowDamageMob.hit(player, mob, ammunition, 1));
        instance.playSound(Sound.sound(Key.key("entity.guardian.death"), Sound.Source.PLAYER, 1f, 2f), eyes);
        return true;
    }

    /** Left clicks before the third hit only shoot arrows, so they fail without a message. */
    private static final class ChargedSoulflowCost extends AbilityCost {
        private static final int SOULFLOW = 1;

        @Override
        public boolean canUse(@NonNull SkyBlockPlayer player) {
            return hits(player) >= HITS_REQUIRED && soulflow(player).getValue() >= SOULFLOW;
        }

        @Override
        public void onUse(@NonNull SkyBlockPlayer player, @NonNull RegisteredAbility ability) {
            DatapointInteger soulflow = soulflow(player);
            soulflow.setValue(soulflow.getValue() - SOULFLOW);
        }

        @Override
        public void onFail(@NonNull SkyBlockPlayer player) {
            if (hits(player) < HITS_REQUIRED) return;
            SkyBlockActionBar.getFor(player).addReplacement(SkyBlockActionBar.BarSection.MANA,
                    Text.of("<c><l>NOT ENOUGH SOULFLOW"), 40, 2);
        }

        @Override
        public String getLoreDisplay() {
            return "<8>Soulflow Cost: <3>" + SOULFLOW;
        }

        private static DatapointInteger soulflow(SkyBlockPlayer player) {
            return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.SOULFLOW, DatapointInteger.class);
        }
    }
}
