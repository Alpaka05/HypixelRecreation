package net.swofty.type.dungeon.entity;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.PlayerSkin;
import net.minestom.server.entity.metadata.avatar.MannequinMeta;
import net.minestom.server.network.player.ResolvableProfile;
import net.swofty.dungeons.catacombs.mob.CatacombsMobStats.Stats;
import net.swofty.type.dungeon.run.CatacombsGame;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

/**
 * A dungeon enemy with a player model. Only unsigned skins are known for them, which clients show on mannequins
 * but not on players. Enemies without a known skin show the default one.
 */
public class CatacombsHumanMob extends CatacombsMob {
    private static final String BONZO_SKIN = "12716ecbf5b8da00b05f316ec6af61e8bd02805b21eb8e440151468dc656549c";
    private static final Map<String, String> SKINS = Map.of(
            "BONZO", BONZO_SKIN,
            "WATCHER_BONZO", BONZO_SKIN,
            "SCARF", "7de7bbbdf22bfe17980d4e20687e386f11d59ee1db6f8b4762391b79a5ac532d",
            "PROFESSOR", "9971cee8b833a62fc2a612f3503437fdf93cad692d216b8cf90bbb0538c47dd8",
            "SHADOW_ASSASSIN", "3399e00f404411e465d74388df132d51fe868ecf86f1c073faffa1d9172ec0f3",
            "ANGRY_ARCHAEOLOGIST", "c48c783458e4cf8518e8ab5863fbc4cb948f90568eeb9a60d16c4fde2b96c033");

    public CatacombsHumanMob(CatacombsGame game, Stats stats, String name, Behaviour behaviour, Runnable onDeath) {
        this(game, stats, name, behaviour, onDeath, SKINS.get(stats.id()));
    }

    protected CatacombsHumanMob(CatacombsGame game, Stats stats, String name, Behaviour behaviour, Runnable onDeath,
                                @Nullable String skin) {
        super(game, EntityType.MANNEQUIN, stats, name, behaviour, onDeath);
        if (skin == null) return;
        String textures = "{\"textures\":{\"SKIN\":{\"url\":\"http://textures.minecraft.net/texture/" + skin + "\"}}}";
        PlayerSkin unsigned = new PlayerSkin(
                Base64.getEncoder().encodeToString(textures.getBytes(StandardCharsets.UTF_8)), null);
        editEntityMeta(MannequinMeta.class, meta -> meta.setProfile(new ResolvableProfile(unsigned)));
    }

    /** Mannequins have no death sound of their own. */
    @Override
    protected void rewardKill(SkyBlockPlayer player) {
        super.rewardKill(player);
        player.playSound(Sound.sound(Key.key("entity.player.death"), Sound.Source.PLAYER, 1F, 1F), Sound.Emitter.self());
    }
}
