package net.swofty.type.hub.gui.kat;

import lombok.RequiredArgsConstructor;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.ViewSession;
import net.swofty.type.generic.gui.v2.context.ClickContext;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.hub.npcs.NPCKat;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.PetComponent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.KatService;
import net.swofty.type.skyblockgeneric.item.handlers.pet.KatUpgrade;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class GUIKat extends StatelessView {
    private static final int PET_SLOT = 13;

    private final NPCKat kat;

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Pet Sitter", InventoryType.CHEST_5_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 40);
        layout.editable(PET_SLOT);
        layout.slot(22, (_, viewCtx) -> hireButton((SkyBlockPlayer) viewCtx.player(), placedPet(viewCtx)),
                (_, viewCtx) -> hire((SkyBlockPlayer) viewCtx.player(), viewCtx));
    }

    private void hire(SkyBlockPlayer player, ViewContext ctx) {
        SkyBlockItem pet = placedPet(ctx);
        if (pet.isAir()) {
            player.sendMessage("<c>Place a pet in the empty slot for Kat to take care of!");
            return;
        }
        if (missing(player, pet) != null) return;
        ctx.inventory().setItemStack(PET_SLOT, ItemStack.AIR);
        ctx.replace(new GUIConfirmKat(kat, pet));
    }

    private static Text missing(SkyBlockPlayer player, SkyBlockItem pet) {
        if (pet.getAmount() > 1 || !pet.hasComponent(PetComponent.class)) return Text.of("<c>Kat only takes care of pets!");
        KatUpgrade upgrade = KatService.upgradeOf(pet);
        if (upgrade == null) return Text.of("<c>Kat can't upgrade this pet!");
        if (!KatService.hasTaming(player, pet)) return Text.of("<c>Requires Taming Skill {}!",
                KatService.requiredTaming(pet.getAttributeHandler().getRarity().upgrade()));
        if (player.getCoins() < KatService.coins(pet, upgrade)) return Text.of("<c>You don't have enough Coins!");
        if (!KatService.hasItems(player, upgrade)) return Text.of("<c>You don't have the required items!");
        return null;
    }

    private static ItemStack.Builder hireButton(SkyBlockPlayer player, SkyBlockItem pet) {
        if (pet.isAir()) {
            return ItemStacks.item(Material.RED_TERRACOTTA, """
                    <e>Pet Sitter
                    <7>Place a pet above for Kat to take
                    <7>care of!

                    <7>After some time, your pet <9>Rarity <7>will
                    <7>be upgraded!""");
        }
        Text missing = missing(player, pet);
        KatUpgrade upgrade = pet.hasComponent(PetComponent.class) ? KatService.upgradeOf(pet) : null;
        if (upgrade == null || pet.getAmount() > 1) {
            return ItemStacks.item(Material.BARRIER, 1, Text.of("<c>Error!"), List.of(missing));
        }

        List<Text> lore = new ArrayList<>();
        lore.add(Text.of("<7>Kat will take care of your {}", pet.getDisplayNameText()));
        lore.add(Text.of("<7>for <9>{} <7>then its <9>rarity<7> will be",
                StringUtility.formatTimeLeftWrittenOut(KatService.duration(player, upgrade))));
        lore.add(Text.of("<7>upgraded!"));
        lore.add(Text.empty());
        lore.add(Text.of("<7>Cost"));
        upgrade.items().forEach((item, amount) ->
                lore.add(Text.of("{} <8>x{}", new SkyBlockItem(item).getDisplayNameText(), amount)));
        int coins = KatService.coins(pet, upgrade);
        if (coins != 0) lore.add(Text.of("<6>{:,} Coins", coins));
        lore.add(Text.empty());
        lore.add(missing == null ? Text.of("<e>Click to hire Kat!") : missing);
        return ItemStacks.item(missing == null ? Material.GREEN_TERRACOTTA : Material.RED_TERRACOTTA, 1,
                Text.of("<a>Hire Kat"), lore);
    }

    private static SkyBlockItem placedPet(ViewContext ctx) {
        return new SkyBlockItem(ctx.inventory().getItemStack(PET_SLOT));
    }

    @Override
    public boolean onBottomClick(ClickContext<DefaultState> click, ViewContext ctx) {
        return true;
    }

    @Override
    public void onClose(DefaultState state, ViewContext ctx, ViewSession.CloseReason reason) {
        ItemStack stack = ctx.inventory().getItemStack(PET_SLOT);
        if (stack.isAir()) return;
        ctx.inventory().setItemStack(PET_SLOT, ItemStack.AIR);
        ((SkyBlockPlayer) ctx.player()).addAndUpdateItem(new SkyBlockItem(stack));
    }
}
