package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.wisp;

import java.util.List;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.minestom.server.tag.Tag;
import net.minestom.server.timer.Task;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEventHandler;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.HealOverTime;
import net.swofty.type.skyblockgeneric.utility.RarityValue;

@PetAbilityRegistration(pet = PetHandler.WISP, minimumRarity = Rarity.RARE, order = 3)
public final class ExtinguishAbility implements PetAbility {
    private static final int SECONDS = 8;
    /** Hypixel does not publish the size of the pool. */
    private static final double RADIUS = 2;
    private static final RarityValue<Integer> HEAL_NOW = new RarityValue<>(0, 0, 15, 20, 25, 0, 0);
    private static final RarityValue<Integer> HEAL_PER_SECOND = new RarityValue<>(0, 0, 4, 7, 10, 0, 0);
    private static final Tag<Task> HEALING = Tag.Transient("wisp_pool_healing");

    private Pos pool;
    private int secondsUntilNext;
    private boolean bathed;

    @Override
    public String getName() {
        return "Extinguish";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        return List.of(
                "<7>While in combat on the Crimson Isle,",
                "<7>spawn a pool every <a>" + SECONDS + "s<7>.",
                "<7>Bathing in it heals <c>" + HEAL_NOW.getForRarity(rarity) + "%❤ <7>now and",
                "<c>" + HEAL_PER_SECOND.getForRarity(rarity) + "%❤<7>/s for <a>" + SECONDS + "s<7>."
        );
    }

    @PetEventHandler
    public void onPulse(PetEvent.Pulse event) {
        SkyBlockPlayer player = event.player();
        if (secondsUntilNext > 0) secondsUntilNext--;
        if (secondsUntilNext == 0) {
            pool = null;
            if (!player.isInCombat() || HypixelConst.getTypeLoader().getType() != ServerType.SKYBLOCK_CRIMSON_ISLE) return;
            pool = player.getPosition();
            bathed = false;
            secondsUntilNext = SECONDS;
        }
        player.sendPacketToViewersAndSelf(new ParticlePacket(Particle.SPLASH, pool.add(0, 0.2, 0),
                new Vec(RADIUS / 2, 0, RADIUS / 2), 0, 60));
        if (bathed || player.getPosition().distance(pool) > RADIUS) return;
        bathed = true;
        double maxHealth = player.getMaxHealth();
        HealOverTime.heal(player, maxHealth * HEAL_NOW.getForRarity(event.rarity()) / 100);
        HealOverTime.start(player, HEALING, maxHealth * HEAL_PER_SECOND.getForRarity(event.rarity()) / 100, SECONDS);
    }
}
