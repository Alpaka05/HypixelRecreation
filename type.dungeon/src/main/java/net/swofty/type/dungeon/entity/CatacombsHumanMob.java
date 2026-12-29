package net.swofty.type.dungeon.entity;

import net.minestom.server.entity.EntityType;
import net.swofty.dungeons.catacombs.mob.CatacombsMobStats.Stats;
import net.swofty.type.dungeon.run.CatacombsGame;
import net.swofty.type.skyblockgeneric.entity.mob.impl.MobPlayerSkin;
import org.jetbrains.annotations.Nullable;

/** A dungeon enemy with a player model. No skins are available for them, so they show the default one. */
public class CatacombsHumanMob extends CatacombsMob implements MobPlayerSkin {
    public CatacombsHumanMob(CatacombsGame game, Stats stats, String name, Behaviour behaviour, Runnable onDeath) {
        super(game, EntityType.PLAYER, stats, name, behaviour, onDeath);
    }

    @Override
    public @Nullable String getSkinTexture() {
        return null;
    }

    @Override
    public @Nullable String getSkinSignature() {
        return null;
    }
}
