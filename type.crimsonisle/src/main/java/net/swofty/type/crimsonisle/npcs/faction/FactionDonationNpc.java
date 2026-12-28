package net.swofty.type.crimsonisle.npcs.faction;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.skyblockgeneric.crimson.CrimsonFaction;
import net.swofty.type.skyblockgeneric.crimson.CrimsonIsleService;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCrimsonIsle.CrimsonIsleData;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;

/**
 * An NPC that trades one item for reputation and then has to be left alone for a while.
 * Subclasses provide the dialogues "outsider", "request", "delivered" and "waiting".
 */
public abstract class FactionDonationNpc extends CrimsonNpc {
    private final CrimsonFaction faction;
    private final String key;
    private final int reputation;
    private final Duration cooldown;

    protected FactionDonationNpc(String name, EntityType type, Pos position, CrimsonFaction faction,
                                 String key, int reputation, Duration cooldown) {
        super(name, type, position);
        this.faction = faction;
        this.key = key;
        this.reputation = reputation;
        this.cooldown = cooldown;
    }

    protected abstract @Nullable ItemType requestedItem(SkyBlockPlayer player);

    protected void onDelivered(CrimsonIsleData data) {
    }

    @Override
    public void onClick(NPCInteractEvent event) {
        SkyBlockPlayer player = (SkyBlockPlayer) event.player();
        if (isInDialogue(player)) return;

        CrimsonIsleData data = CrimsonIsleService.getData(player);
        if (data.getFaction() != faction) {
            setDialogue(player, "outsider");
            return;
        }
        if (data.isOnCooldown(key, System.currentTimeMillis())) {
            setDialogue(player, "waiting");
            return;
        }

        ItemType item = requestedItem(player);
        if (item == null || player.takeItem(item, 1) == null) {
            setDialogue(player, "request");
            return;
        }

        data.getNpcCooldowns().put(key, System.currentTimeMillis() + cooldown.toMillis());
        onDelivered(data);
        CrimsonIsleService.save(player, data);
        setDialogue(player, "delivered");
        CrimsonIsleService.changeReputation(player, faction, reputation);
    }
}
