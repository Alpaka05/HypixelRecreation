package net.swofty.type.dungeonhub.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.dungeonhub.race.DungeonHubRaces;
import net.swofty.type.dungeonhub.race.GUIDungeonHubRaces;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.generic.entity.npc.configuration.HumanConfiguration;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.accessory.ClaimedAccessories;
import net.swofty.type.skyblockgeneric.gui.inventories.ClaimRewardView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class NPCGuildford extends HypixelNPC {
    public NPCGuildford() {
        super(new HumanConfiguration() {
            @Override
            public String[] holograms(HypixelPlayer player) {
                return new String[]{"Guildford", "<e><l>CLICK"};
            }

            @Override
            public String texture(HypixelPlayer player) {
                return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2VmNDVlMWM3MDUxN2MxMTQ3YTA5YjYzZTRkZWE3ZWNiZTJkYzc4ZTlhNjJlZTc3ODNmN2Q5MWE1Y2FlYzJjZSIsIm1ldGFkYXRhIjp7fX19LCJwcm9maWxlSWQiOiIxMjBlYWM3ZDZjMmMyNDlmYjRjZDk1MGNkYzNiZWE2NSIsInByb2ZpbGVOYW1lIjoibmVhODkiLCJpc1B1YmxpYyI6dHJ1ZSwidGltZXN0YW1wIjoxNzgyMDcxMjI1MzczfQ==";
            }

            @Override
            public String signature(HypixelPlayer player) {
                return "";
            }

            @Override
            public Pos position(HypixelPlayer player) {
                return new Pos(-18.5, 86.0625, 4.5, 135, 0);
            }

            @Override
            public boolean looking(HypixelPlayer player) {
                return true;
            }
        });
    }

    @Override
    public void onClick(NPCInteractEvent event) {
        SkyBlockPlayer player = (SkyBlockPlayer) event.player();
        ItemType talisman = DungeonHubRaces.earnedTalisman(player);
        if (talisman == null || ClaimedAccessories.has(player, talisman)) {
            player.openView(new GUIDungeonHubRaces(), new GUIDungeonHubRaces.State(false));
            return;
        }
        player.openView(new ClaimRewardView(), new ClaimRewardView.State(new SkyBlockItem(talisman),
                () -> !ClaimedAccessories.has(player, talisman), () -> {
            ClaimedAccessories.mark(player, talisman);
            for (ItemType lower : DungeonHubRaces.talismansBelow(talisman)) {
                ClaimedAccessories.mark(player, lower);
                player.removeItemFromPlayer(lower, 1);
            }
        }));
    }
}
