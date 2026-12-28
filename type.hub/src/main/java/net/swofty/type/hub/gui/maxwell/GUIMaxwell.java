package net.swofty.type.hub.gui.maxwell;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.StatefulPaginatedView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ClickContext;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.accessory.AccessoryBagService;
import net.swofty.type.skyblockgeneric.accessory.AccessoryPower;
import net.swofty.type.skyblockgeneric.accessory.BagPower;
import net.swofty.type.skyblockgeneric.accessory.BagPowerText;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointAccessoryPowers;
import net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.bags.GUIAccessoryBag;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemUpdater;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class GUIMaxwell extends StatefulPaginatedView<BagPower, GUIMaxwell.State> {
    static final String ACCESSORY_BAG_TEXTURE = "961a918c0c49ba8d053e522cb91abc74689367b4d8aa06bfc1ba9154730985ff";
    private static final List<Rarity> BREAKDOWN = List.of(Rarity.DIVINE, Rarity.MYTHIC, Rarity.LEGENDARY,
            Rarity.EPIC, Rarity.RARE, Rarity.UNCOMMON, Rarity.COMMON, Rarity.VERY_SPECIAL, Rarity.SPECIAL);

    public record State(List<BagPower> items, int page) implements PaginatedState<BagPower> {
        @Override
        public State withPage(int page) {
            return new State(items, page);
        }

        @Override
        public State withItems(List<BagPower> items) {
            return new State(items, page);
        }
    }

    @Override
    public State initialState() {
        return new State(List.of(), 0);
    }

    @Override
    public ViewConfiguration<State> configuration() {
        return ViewConfiguration.withText((state, _) -> {
            int pages = Math.ceilDiv(state.items().size(), DEFAULT_SLOTS.length);
            return pages > 1 ? Text.of("({}/{}) Accessory Bag Thaumaturgy", state.page() + 1, pages)
                    : Text.of("Accessory Bag Thaumaturgy");
        }, InventoryType.CHEST_6_ROW);
    }

    @Override
    public void onOpen(State state, ViewContext ctx) {
        DatapointAccessoryPowers.AccessoryPowers powers = ((SkyBlockPlayer) ctx.player()).getAccessoryPowers();
        ctx.session(State.class).setState(state.withItems(Arrays.stream(BagPower.values())
                .filter(power -> power.getStone() == null || powers.getLearned().contains(power)).toList()));
    }

    @Override
    protected ItemStack.Builder renderItem(BagPower power, int index, HypixelPlayer viewer) {
        SkyBlockPlayer player = (SkyBlockPlayer) viewer;
        boolean selected = player.getAccessoryPowers().getSelected() == power;
        List<Text> lore = new ArrayList<>(List.of(Text.of("<8>{}", power.getTier().getDisplayName()), Text.empty()));
        if (power == BagPower.NO_POWER) {
            lore.addAll(Text.of("""
                    <7>Decline to use any power, as you
                    <7>dread the responsibilities and
                    <7>expectations that come with better
                    <7>stats.""").lines());
        } else {
            int accessoryPower = player.getMagicalPower();
            lore.add(Text.of("<7>Stats:"));
            lore.addAll(BagPowerText.statistics(power.scaledStatistics(accessoryPower)));
            lore.add(Text.empty());
            if (!power.getUniqueBonus().isEmpty()) {
                lore.add(Text.of("<7>Unique Power Bonus:"));
                lore.addAll(BagPowerText.statistics(power.uniqueStatistics()));
                lore.add(Text.empty());
            }
            lore.add(Text.of("<7>You have: <6>{} Accessory Power", StringUtility.commaify(accessoryPower)));
        }
        lore.add(Text.empty());
        if (selected) lore.add(Text.of("<a>Power is selected!"));
        else if (!meetsRequirement(player, power)) lore.add(requirement(power));
        else lore.add(Text.of("<e>Click to select power!"));

        ItemStack.Builder item = ItemStacks.text(icon(player, power), Text.of("<a>{}", power.getDisplayName()), lore);
        return selected ? ItemStacks.enchanted(item) : item;
    }

    @Override
    protected void onItemClick(ClickContext<State> click, ViewContext ctx, BagPower power, int index) {
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        if (player.getAccessoryPowers().getSelected() == power) return;
        if (!meetsRequirement(player, power)) {
            player.sendMessage(requirement(power));
            return;
        }
        player.getAccessoryPowers().setSelected(power);
        AccessoryBagService.savePowers(player);
        player.playSuccessSound();
        player.sendMessage(power == BagPower.NO_POWER
                ? Text.of("<e>You selected <a>No Power <e>for your <a>Accessory Bag<e>!")
                : Text.of("<e>You selected the <a>{} <e>power for your <a>Accessory Bag<e>!", power.getDisplayName()));
        ctx.session(State.class).refresh();
    }

    @Override
    protected void layoutCustom(ViewLayout<State> layout, State state, ViewContext ctx) {
        Components.close(layout, 49);
        layout.slot(47, ItemStacks.head(ACCESSORY_BAG_TEXTURE, """
                <a>Accessory Bag Shortcut
                <7>Quickly access your accessory
                <7>bag from right here!

                <e>Click to open!"""), (_, c) -> c.push(new GUIAccessoryBag()));
        layout.slot(48, (_, c) -> breakdown((SkyBlockPlayer) c.player()));
        layout.slot(50, ItemStacks.item(GUILearnPower.ICON, """
                <a>Learn Power From Stones
                <7>Combine <a>9x <7>identical <9>Power
                <9>Stones <7>that you may find
                <7>across <a>SkyBlock <7>to
                <7>permanently unlock their
                <a>power<7>.

                <e>Click to combine stones!"""), (_, c) -> c.push(new GUILearnPower()));
        layout.slot(51, (_, c) -> ItemStacks.appendLore(BagPowerText.tuningItem((SkyBlockPlayer) c.player()), """

                <e>Click to tune your stats!"""), (_, c) -> c.push(new GUIStatsTuning()));
    }

    private static ItemStack.Builder breakdown(SkyBlockPlayer player) {
        int contacts = player.getAbiphoneContacts();
        boolean dungeon = player.isInsideDungeon();
        List<Text> lore = new ArrayList<>(List.of(Text.of("<8>From your bag"), Text.empty()));
        for (Rarity rarity : BREAKDOWN) {
            List<SkyBlockItem> accessories = player.getAccessoryBag().getUniqueAccessories(rarity);
            boolean uncommonlyFound = rarity.ordinal() > Rarity.MYTHIC.ordinal();
            if (uncommonlyFound && accessories.isEmpty()) continue;
            lore.add(Text.of("<6>{} AP <7>x <color:{}>{} Accs. <7>= <6>{} AP", AccessoryPower.of(rarity),
                    rarity.getColor(), accessories.size(), StringUtility.commaify(accessories.stream()
                            .mapToInt(accessory -> AccessoryPower.of(accessory, contacts, dungeon)).sum())));
        }
        lore.add(Text.empty());
        lore.add(Text.of("<7>Total: <6>{} Accessory Power", StringUtility.commaify(player.getMagicalPower())));
        return ItemStacks.item(Material.FILLED_MAP, 1, Text.of("<a>Accessories Breakdown"), lore);
    }

    static ItemStack.Builder icon(SkyBlockPlayer player, BagPower power) {
        return power.getStone() == null ? ItemStack.builder(power.getIcon())
                : PlayerItemUpdater.playerUpdate(player, new SkyBlockItem(power.getStone()).getItemStack());
    }

    static boolean meetsRequirement(SkyBlockPlayer player, BagPower power) {
        return player.getSkills().getCurrentLevel(SkillCategories.COMBAT) >= power.getCombatLevel();
    }

    static Text requirement(BagPower power) {
        return Text.of("<4>❣ <c>Requires <a>Combat Skill {}<c>.", power.getCombatLevel());
    }

    @Override
    protected int[] getPaginatedSlots() {
        return DEFAULT_SLOTS;
    }

    @Override
    protected int getPreviousPageSlot() {
        return 45;
    }

    @Override
    protected int getNextPageSlot() {
        return 53;
    }

    @Override
    protected boolean shouldFilterFromSearch(State state, BagPower power) {
        return false;
    }
}
