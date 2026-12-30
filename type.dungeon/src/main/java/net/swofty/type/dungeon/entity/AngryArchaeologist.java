package net.swofty.type.dungeon.entity;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributePotionData.PotionData;
import net.swofty.dungeons.catacombs.mob.CatacombsMobStats.Stats;
import net.swofty.type.dungeon.run.CatacombsGame;
import net.swofty.type.dungeon.user.DungeonPlayer;
import net.swofty.type.skyblockgeneric.potion.PotionEffectService;
import net.swofty.type.skyblockgeneric.potion.PotionEffectType;

/** Runs at players and splashes three Healing V Potions on itself, and everyone close, when it is low on health. */
public final class AngryArchaeologist extends CatacombsHumanMob {
    private static final PotionData HEALING = new PotionData(PotionEffectType.HEALING.name(), 5, 5, true, false);
    private static final int POTIONS = 3;
    private static final int POTION_TICKS = 10;
    private static final double SPLASH_RADIUS = 4;
    private static final double LOW_HEALTH = 0.3;

    private int potionsThrown;
    private int nextPotionIn;

    public AngryArchaeologist(CatacombsGame game, Stats stats, Runnable onDeath) {
        super(game, stats, stats.displayName(), Behaviour.MELEE, onDeath);
    }

    @Override
    public void aiTick(long time) {
        super.aiTick(time);
        if (isFrozen() || isDead() || potionsThrown >= POTIONS) return;
        if (potionsThrown == 0 && getHealth() >= getAttributeValue(Attribute.MAX_HEALTH) * LOW_HEALTH) return;
        if (nextPotionIn-- > 0) return;
        nextPotionIn = POTION_TICKS;
        potionsThrown++;
        splash();
    }

    private void splash() {
        PotionEffectService.applySplashToMob(this, HEALING, 0, 0);
        updateCustomName(buildNameTag());
        for (DungeonPlayer player : targetsWithin(SPLASH_RADIUS)) {
            PotionEffectService.applySplashToPlayer(player, HEALING, 0, player.getDistance(this));
        }
        getInstance().sendGroupedPacket(new ParticlePacket(Particle.EFFECT, getPosition().add(0, 0.5, 0),
                new Vec(0.5, 0.5, 0.5), 0.1F, 100));
        getInstance().playSound(Sound.sound(Key.key("entity.splash_potion.break"), Sound.Source.HOSTILE, 1F, 1F), getPosition());
    }
}
