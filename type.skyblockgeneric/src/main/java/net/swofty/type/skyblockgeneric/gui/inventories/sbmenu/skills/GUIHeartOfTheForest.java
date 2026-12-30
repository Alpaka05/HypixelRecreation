package net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.skills;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.inventory.click.Click;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.StatefulView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointLoadouts;
import net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.GUITreeSlots;
import net.swofty.type.skyblockgeneric.loadout.LoadoutManager;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.skilltree.HotfService;
import net.swofty.type.skyblockgeneric.skilltree.SkillTreeDefinition;
import net.swofty.type.skyblockgeneric.skilltree.SkillTreeState;
import net.swofty.type.skyblockgeneric.skilltree.SkillTreeType;
import net.swofty.type.skyblockgeneric.skilltree.TreeNodeDefinition;
import net.swofty.type.skyblockgeneric.skilltree.TreeTierDefinition;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;

public class GUIHeartOfTheForest implements StatefulView<GUIHeartOfTheForest.State> {
    private static final String RESET_TEXTURE = "7c8489c03357d6d6abd9f4a3bd8824eb0f2841685ade95ff987ebe15b2e65fad";
    private static final int ROWS = 5;

    private final boolean commandEntry;

    public GUIHeartOfTheForest(boolean commandEntry) {
        this.commandEntry = commandEntry;
    }

    @Override
    public State initialState() {
        return new State(-1);
    }

    @Override
    public ViewConfiguration<State> configuration() {
        return new ViewConfiguration<>("Heart of the Forest", InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<State> layout, State state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 45);

        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        SkillTreeDefinition definition = HotfService.definition();
        int topY = topY(state, player);

        for (int row = 0; row < ROWS && topY + row <= definition.maxY(); row++) {
            int y = topY + row;
            layout.slot(row * 9, tierItem(player, definition.tier(definition.tierForY(y))));
            for (int x = 0; x < 7; x++) {
                TreeNodeDefinition node = definition.nodeAt(x, y);
                if (node == null) continue;
                layout.slot(row * 9 + x + 1,
                        (_, c) -> nodeItem((SkyBlockPlayer) c.player(), node),
                        (click, c) -> handleNodeClick(node, click.click(), c));
            }
        }

        layout.slot(8, (s, c) -> scrollItem(topY(s, (SkyBlockPlayer) c.player()), true), (click, c) -> scroll(c, true, click.click()));
        layout.slot(53, (s, c) -> scrollItem(topY(s, (SkyBlockPlayer) c.player()), false), (click, c) -> scroll(c, false, click.click()));
        layout.slot(47, (_, c) -> treeSlotItem((SkyBlockPlayer) c.player()), (_, c) -> c.push(new GUITreeSlots(SkillTreeType.HOTF)));
        if (commandEntry) {
            layout.slot(48, ItemStacks.item(Material.ARROW, "<a>Go Back\n<7>To Foraging Skill"),
                    (_, c) -> c.replace(new GUISkillCategory(SkillCategories.FORAGING, 0)));
        } else if (!Components.back(layout, 48, ctx)) {
            Components.close(layout, 48);
        }
        layout.slot(49, (_, c) -> informationItem((SkyBlockPlayer) c.player()));
        layout.slot(52, resetItem(), (_, c) -> reset((SkyBlockPlayer) c.player(), c));
    }

    private void handleNodeClick(TreeNodeDefinition node, Click click, ViewContext ctx) {
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        boolean unlockedAbility = node.ability() && HotfService.activeTree(player).level(node.id()) > 0;
        boolean changed = switch (click) {
            case Click.Right _, Click.RightShift _ -> HotfService.toggle(player, node);
            case Click.Left _ -> unlockedAbility ? HotfService.toggle(player, node) : HotfService.upgrade(player, node, 1) > 0;
            case Click.LeftShift _ -> unlockedAbility ? HotfService.toggle(player, node) : HotfService.upgrade(player, node, 10) > 0;
            default -> false;
        };
        if (changed) ctx.session(State.class).refresh();
    }

    private void scroll(ViewContext ctx, boolean up, Click click) {
        SkillTreeDefinition definition = HotfService.definition();
        int current = topY(ctx.session(State.class).state(), (SkyBlockPlayer) ctx.player());
        int next = switch (click) {
            case Click.Right _, Click.RightShift _ -> up ? 0 : definition.maxY();
            case Click.Left _, Click.LeftShift _ -> current + (up ? -1 : 1);
            default -> current;
        };
        ctx.session(State.class).update(_ -> new State(definition.clampScroll(next)));
    }

    private static int topY(State state, SkyBlockPlayer player) {
        SkillTreeDefinition definition = HotfService.definition();
        return definition.clampScroll(state.topY() >= 0 ? state.topY()
                : Math.min(definition.maxY() + 1 - HotfService.tier(player), definition.maxY() + 1 - ROWS));
    }

    private static ItemStack.Builder tierItem(SkyBlockPlayer player, TreeTierDefinition tier) {
        boolean unlocked = HotfService.tier(player) >= tier.tier();
        List<String> lore = new ArrayList<>();
        if (unlocked) {
            lore.addAll(List.of("<7>You have unlocked this tier. All", "<7>perks and abilities on this tier are",
                    "<7>available for unlocking with <a>Token of", "<a>the Forest<7>.", "", "<7>Rewards"));
            for (String reward : tier.rewards()) lore.add("<8>+<f>" + reward.substring(1));
            lore.addAll(List.of("", "<a><l>UNLOCKED"));
        } else {
            lore.addAll(List.of("<7>Reach <2>Heart of the Forest " + tier.tier() + "<7>", "<7>to unlock this tier.", "",
                    "<c><l>LOCKED"));
        }
        return ItemStacks.item(unlocked ? Material.LIME_STAINED_GLASS_PANE : Material.RED_STAINED_GLASS_PANE, 1,
                Text.of((unlocked ? "<a>" : "<c>") + "Tier {}", tier.tier()), text(lore));
    }

    private static ItemStack.Builder nodeItem(SkyBlockPlayer player, TreeNodeDefinition node) {
        SkillTreeState tree = HotfService.activeTree(player);
        int current = tree.level(node.id());
        int displayLevel = Math.max(1, current);
        List<String> missing = HotfService.missingRequirements(player, node);
        boolean selected = HotfService.isSelected(player, node);
        String titleColor = current >= node.maxLevel() || selected ? "<a>" : current > 0 || missing.isEmpty() ? "<e>" : "<c>";

        List<String> lore = new ArrayList<>();
        addLevel(lore, player, node, displayLevel);
        if (current > 0 && current < node.maxLevel()) {
            lore.addAll(List.of("", "<a><l>=====[ UPGRADE ]====="));
            addLevel(lore, player, node, current + 1);
        }
        if (current < node.maxLevel()) {
            lore.addAll(List.of("", "<7>Cost", cost(node, current), ""));
            if (!missing.isEmpty()) {
                missing.forEach(requirement -> lore.add("<c>Requires " + requirement));
            } else if (!HotfService.canAffordNextLevel(player, node)) {
                lore.add(current == 0 ? "<c>You don't have enough Token of the Forest!" : "<c>You don't have enough Forest Whispers!");
            } else if (current == 0) {
                lore.add("<e>Click to unlock!");
            }
        }
        if (current > 0) addState(lore, node, tree.isEnabled(node.id()), selected, current < node.maxLevel());
        return ItemStacks.item(material(node, current), 1, Text.of(titleColor + "{}", node.name()), text(lore));
    }

    private static void addLevel(List<String> lore, SkyBlockPlayer player, TreeNodeDefinition node, int level) {
        if (!node.ability()) lore.addAll(List.of("<7>Level " + level + "<8>/" + node.maxLevel(), ""));
        lore.addAll(node.renderLore(level, HotfService.tier(player), HotfService.activeTree(player).level(HotfService.CENTER)));
    }

    private static String cost(TreeNodeDefinition node, int level) {
        if (level > 0) return "<3>" + StringUtility.commaify(node.cost(level)) + " Forest Whispers";
        return HotfService.isFree(node) ? "<a>FREE" : "<a>1 Token of the Forest";
    }

    private static void addState(List<String> lore, TreeNodeDefinition node, boolean enabled, boolean selected, boolean upgradable) {
        if (!lore.getLast().isEmpty()) lore.add("");
        if (node.ability()) {
            lore.addAll(selected ? List.of("<a><l>SELECTED", "", "<e>Right-click to <c>disable<e>!") : List.of("<e>Click to select!"));
            return;
        }
        if (!HotfService.isFree(node)) {
            lore.addAll(List.of(enabled ? "<a><l>ENABLED" : "<c><l>DISABLED", "",
                    enabled ? "<e>Right-click to <c>disable<e>!" : "<e>Right-click to <a>enable<e>!"));
        }
        if (upgradable) lore.addAll(List.of("<e>Left-click to upgrade!", "<e>Shift Left-click to upgrade 10 levels!"));
    }

    private static Material material(TreeNodeDefinition node, int level) {
        if (HotfService.isFree(node)) return level >= node.maxLevel() ? Material.MANGROVE_WOOD : Material.MANGROVE_ROOTS;
        if (node.ability()) return level > 0 ? Material.OAK_SAPLING : Material.PALE_OAK_SAPLING;
        if (level == 0) return Material.PALE_OAK_BUTTON;
        return level >= node.maxLevel() ? Material.OAK_LOG : Material.STRIPPED_OAK_LOG;
    }

    private static ItemStack.Builder scrollItem(int topY, boolean up) {
        if (topY == (up ? 0 : HotfService.definition().maxY())) return Components.asFiller(Material.BLACK_STAINED_GLASS_PANE);
        return ItemStacks.item(Material.ARROW, 1, """
                <a>Scroll {}
                <e>Left-click <7>to scroll {}!

                <e>Right-click <7>to go to the {}!""", up ? "Up" : "Down", up ? "up" : "down", up ? "top tier" : "bottom tier");
    }

    private static ItemStack.Builder treeSlotItem(SkyBlockPlayer player) {
        DatapointLoadouts.LoadoutsData data = LoadoutManager.data(player);
        return ItemStacks.item(Material.CHEST, 1, """
                <a>Heart of the Forest Slot
                <7>Quickly swap between saved trees.

                <7>Current: <a>{}

                <c>Swapping trees has a 10m cooldown!

                <e>Click to view!""", data.getHotfNames()[data.getActiveHotfSlot()]);
    }

    private static ItemStack.Builder informationItem(SkyBlockPlayer player) {
        return ItemStacks.head(HotfService.definition().headTexture(), 1, Text.of("<2>Heart of the Forest"), List.of(
                Text.of("<7>Tokens of the Forest: <a>{}", HotfService.availableTokens(player)),
                Text.empty(),
                Text.of("<8>Use <a>Token of the Forest <8>to unlock"),
                Text.of("<8>perks and abilities above!"),
                Text.empty(),
                Text.of("<7>Forest Whispers: <3>{}", StringUtility.commaify(HotfService.whispers(player))),
                Text.empty(),
                Text.of("<7>Obtain <3>Forest Whispers <7>from"),
                Text.of("<2>Tree Gifts <7>on <2>Galatea<7>.")));
    }

    private static ItemStack.Builder resetItem() {
        return ItemStacks.head(RESET_TEXTURE, 1, """
                <c>Reset Heart of the Forest
                <7>Resets the Perks and Abilities of
                <7>your <2>Heart of the Forest<7>, locking
                <7>them and resetting their levels.

                <c>WARNING: This is permanent.
                <c>You can not go back after resetting!""");
    }

    private static void reset(SkyBlockPlayer player, ViewContext ctx) {
        if (!HotfService.resetActiveTree(player)) return;
        player.sendMessage("<a>You have reset your <2>Heart of the Forest<a>! Your Perks and Abilities have been reset.");
        ctx.session(State.class).refresh();
    }

    private static List<Text> text(List<String> markup) {
        return markup.stream().map(Text::of).toList();
    }

    public record State(int topY) {
    }
}
