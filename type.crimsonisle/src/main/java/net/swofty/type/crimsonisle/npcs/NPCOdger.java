package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.crimsonisle.gui.GUITrophyFish;
import net.swofty.type.generic.data.datapoints.DatapointToggles;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.generic.entity.npc.configuration.HumanConfiguration;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class NPCOdger extends HypixelNPC {

    public NPCOdger() {
        super(new HumanConfiguration() {
            @Override
            public String[] holograms(HypixelPlayer player) {
                return new String[]{"Odger", "<e><l>CLICK"};
            }

            @Override
            public String signature(HypixelPlayer player) {
                return "YDiw8Yj4pk0TFQwGfiO8XEGp+Afq4O6IETqnQOrIweXiqo3kKTCXxkPMkM7ALWuWpIL+e/3neOWFLNujAbahF4SCpeYBeXN2KHg4BJW3KwBiDMBWlOaiyody8yx9/B20N/aHB1jRgZIWagi+flvlUhEd0ipb8Mmaz2VP03SD17q2DkX8DpjmQ2LFpUC4f4rwum+tY81d8zmr/htMUPWOoeWr7pmwGukvuE/0/1TnUBdXWzlviuTlII2CSNIs6MFoFZpiocQLtkdzHy+NEL8afqHFvKBD8OE5hIz84v01bFfgdGXvA5LIGr4b8WzvdbCQx6HlcnkliWZtTraWGTDPCca99rQRY2/Sy++uPd6Qf1gE22J3bIfjniTVufz2/VaDpkuVqW/MtKR+7ZQOit9vjVosINxFQN0ZNjFTrSF4NR9Tlcy3qEDdUtziuA7RK1Gj//KG9McRODXJXek8GCkHZep1RQd5VIG5/u/4c97vDez5O25fxdGDiyu7J0n/Rb+xBbhWCua4yJam2FjWAbW6oEFqqHGAH5+PnWDzjMBaGPAnxGcksFDxZ+0gj+1wm+fqfiasIdD2dCimOrMyBIkUE/egP7hbpt+Tr3CjIkdfdIzcIAOeip1UszmxVEUiCKBA5xrP7xK6Y9TXQObvk4TGbhMRdb5vYmSpDsAVMUNgk60=";
            }

            @Override
            public String texture(HypixelPlayer player) {
                return "ewogICJ0aW1lc3RhbXAiIDogMTYwODMxNDEyODAyMCwKICAicHJvZmlsZUlkIiA6ICI0MWQzYWJjMmQ3NDk0MDBjOTA5MGQ1NDM0ZDAzODMxYiIsCiAgInByb2ZpbGVOYW1lIiA6ICJNZWdha2xvb24iLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmFjMDNiMTRiN2EyYTBjMmY4MDkwMzAzNWJiZmRmODk4ZmViNDA1ZDdiZTM5ODBiNjdiYzQ5NmYxNTNhOTBkZCIKICAgIH0KICB9Cn0=";
            }

            @Override
            public Pos position(HypixelPlayer player) {
                return new Pos(-373.5, 207, -810.5);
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
        if (isInDialogue(player)) return;

        DatapointToggles.Toggles toggles = player.getToggles();
        if (!toggles.get(DatapointToggles.Toggles.ToggleType.HAS_SPOKEN_TO_ODGER)) {
            setDialogue(player, "first-interaction").thenRun(() -> {
                if (toggles.get(DatapointToggles.Toggles.ToggleType.HAS_SPOKEN_TO_ODGER)) return;
                toggles.set(DatapointToggles.Toggles.ToggleType.HAS_SPOKEN_TO_ODGER, true);
                player.addAndUpdateItem(ItemType.STARTER_LAVA_ROD);
            });
            return;
        }

        player.openView(new GUITrophyFish());
    }

    @Override
    protected DialogueSet[] dialogues(HypixelPlayer player) {
        return new DialogueSet[]{
                DialogueSet.builder().key("first-interaction").lines(
                        "Crimson Isle fishing. Different.",
                        "Fish trophy like fish. But not same.",
                        "Unique way to fish. All trophy fish.",
                        "Bring trophy fish. To me. Reward.",
                        "Take this. Help you."
                ).build()
        };
    }
}
