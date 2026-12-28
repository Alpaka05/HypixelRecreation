package net.swofty.type.crimsonisle.kuudra;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.crimson.CrimsonIsleService;
import net.swofty.type.skyblockgeneric.crimson.KuudraProgress;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.set.KuudraTier;

import java.util.ArrayList;
import java.util.List;

public class GUIKuudraTiers extends StatelessView {
    private static final int FIRST_SLOT = 11;

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Select Tier", InventoryType.CHEST_4_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 31);
        for (KuudraTier tier : KuudraTier.values()) {
            layout.slot(FIRST_SLOT + tier.ordinal(), (_, c) -> icon((KuudraPlayer) c.player(), tier), (_, c) -> {
                c.player().closeInventory();
                KuudraQueue.start((KuudraPlayer) c.player(), tier);
            });
        }
    }

    private static ItemStack.Builder icon(KuudraPlayer player, KuudraTier tier) {
        List<String> missing = KuudraProgress.missingRequirements(player, tier);
        List<Text> lore = new ArrayList<>();
        lore.add(Text.of("<7>Completions: <e>{}", CrimsonIsleService.getData(player).getKuudraCompletions(tier)));
        lore.add(Text.literal(" "));
        if (missing.isEmpty()) {
            lore.add(Text.of("<e>Click to enter!"));
        } else {
            lore.add(Text.of("<7>Tier Requirements:"));
            missing.forEach(line -> lore.add(Text.of("<c>✗ {}", line)));
        }
        ItemStack key = new SkyBlockItem(tier.getKey()).getItemStack();
        return key.builder()
                .customName(Text.of("<b>{} Tier", tier.getDisplayName()).asComponent())
                .lore(lore.stream().map(Text::asComponent).toList());
    }
}
