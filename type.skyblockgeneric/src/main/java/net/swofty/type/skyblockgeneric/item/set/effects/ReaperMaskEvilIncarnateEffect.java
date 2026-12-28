package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;

/** Applied by {@link ZombieProjectileAbsorptionEffect#onHit}. */
public final class ReaperMaskEvilIncarnateEffect extends ArmorSetEffect {
    @Override
    public String getName() { return "Evil Incarnate"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.ABILITY; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("While wearing:",
                "<8>• <a>Zombie Armor <7>triggers on all hits.",
                "<8>• <7>Store <a>2 <7>extra necromancer souls.",
                "<8>• <7>Summon <a>2 <7>more necromancy mobs.");
    }

    @Override
    public int getRequiredPieces(ArmorSetContext context) { return 1; }
}
