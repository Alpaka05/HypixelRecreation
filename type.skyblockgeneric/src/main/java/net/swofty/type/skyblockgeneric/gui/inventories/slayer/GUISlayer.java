package net.swofty.type.skyblockgeneric.gui.inventories.slayer;

import java.util.ArrayList;
import java.util.List;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSlayer;
import net.swofty.type.skyblockgeneric.slayer.SlayerDefinition;
import net.swofty.type.skyblockgeneric.slayer.SlayerFormat;
import net.swofty.type.skyblockgeneric.slayer.SlayerQuest;
import net.swofty.type.skyblockgeneric.slayer.SlayerRNGMeter;
import net.swofty.type.skyblockgeneric.slayer.SlayerRegistry;
import net.swofty.type.skyblockgeneric.slayer.SlayerRewards;
import net.swofty.type.skyblockgeneric.slayer.SlayerService;
import net.swofty.type.skyblockgeneric.slayer.SlayerTier;
import net.swofty.type.skyblockgeneric.slayer.SlayerTierDefinition;
import net.swofty.type.skyblockgeneric.slayer.SlayerType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

/**
 * Maddox's "Slayer" menu, opened from Maddox in the Hub and from the Maddox Batphone.
 *
 * <p>Titled "Slayer" like Hypixel's, with the "Slayer Leaderboards" item whose lore lists lifetime
 * XP per boss ({@code Inferno Demonlord: 1,234 (#1)}); AlpakaAddons reads exactly that.
 */
public class GUISlayer extends StatelessView {
    static final List<SlayerType> ORDER = List.of(
        SlayerType.REVENANT_HORROR, SlayerType.TARANTULA_BROODFATHER, SlayerType.SVEN_PACKMASTER,
        SlayerType.VOIDGLOOM_SERAPH, SlayerType.RIFTSTALKER_BLOODFIEND, SlayerType.INFERNO_DEMONLORD);
    private static final int QUEST_SLOT = 4;
    private static final int FIRST_BOSS_SLOT = 10;

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Slayer", InventoryType.CHEST_4_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 31);

        for (int i = 0; i < ORDER.size(); i++) {
            SlayerType type = ORDER.get(i);
            layout.slot(FIRST_BOSS_SLOT + i, (s, c) -> bossItem((SkyBlockPlayer) c.player(), type), (click, c) -> {
                SkyBlockPlayer player = (SkyBlockPlayer) c.player();
                String locked = locked(player, type);
                if (locked != null) {
                    player.sendMessage("<c>{}", locked);
                    return;
                }
                c.push(new GUISlayerBoss(type));
            });
        }
        layout.slot(16, ItemStacks.item(Material.COAL_BLOCK, Text.of("<c>Not released yet!"),
            List.of(Text.of("<7>This boss is still in"), Text.of("<7>development!"))));

        if (SlayerService.status((SkyBlockPlayer) ctx.player()).active()) {
            layout.slot(QUEST_SLOT, (s, c) -> activeQuestItem((SkyBlockPlayer) c.player()), (click, c) -> {
                SkyBlockPlayer player = (SkyBlockPlayer) c.player();
                SlayerQuest quest = SlayerService.status(player).quest();
                if (quest == null) {
                    return;
                }
                if (quest.slain()) {
                    SlayerService.claim(player);
                } else {
                    SlayerService.cancelQuest(player);
                }
                player.closeInventory();
            });
        }

        layout.slot(28, (s, c) -> autoSlayerItem((SkyBlockPlayer) c.player()), (click, c) -> {
            SkyBlockPlayer player = (SkyBlockPlayer) c.player();
            DatapointSlayer.SlayerData data = player.getSlayerData();
            if (SlayerRewards.bonusLevel(data) < SlayerRewards.AUTO_SLAYER_LEVEL) {
                player.sendMessage("<c>Requires LVL {} on the first 3 bosses!", SlayerRewards.AUTO_SLAYER_LEVEL);
                return;
            }
            SlayerService.setAutoSlayer(player, !data.isAutoSlayer());
            c.session(DefaultState.class).refresh();
        });
        layout.slot(29, (s, c) -> leaderboardItem((SkyBlockPlayer) c.player()));
        layout.slot(32, (s, c) -> combatWisdomItem((SkyBlockPlayer) c.player()));
        layout.slot(33, (s, c) -> bonusRewardsItem((SkyBlockPlayer) c.player()));
        layout.slot(35, (s, c) -> rngMeterItem((SkyBlockPlayer) c.player()),
            (click, c) -> c.push(new GUISlayerRNGMeters()));
    }

    /** Why the boss cannot be opened, or null. */
    private static @Nullable String locked(SkyBlockPlayer player, SlayerType type) {
        if (type == SlayerType.RIFTSTALKER_BLOODFIEND) {
            return "Only inside The Rift!";
        }
        SlayerDefinition definition = SlayerRegistry.get(type);
        if (definition == null || !definition.enabled()) {
            return "This Slayer is not available yet!";
        }
        return SlayerService.missingRequirement(player, definition, SlayerTier.I);
    }

    private static ItemStack.Builder bossItem(SkyBlockPlayer player, SlayerType type) {
        List<Text> lore = new ArrayList<>();
        type.description().forEach(line -> lore.add(Text.of("<7>{}", line)));
        lore.add(Text.empty());
        String locked = locked(player, type);
        if (locked != null) {
            lore.add(Text.of("<c>{}", locked));
            return ItemStacks.item(type.menuMaterial(), Text.of("<c>☠ {}", type.displayName()), lore);
        }
        lore.add(Text.of("<7>{} Slayer: <e>LVL {}", type.categoryName(), SlayerRewards.level(player.getSlayerData(), type)));
        lore.add(Text.empty());
        lore.add(Text.of("<e>Click to view boss!"));
        return ItemStacks.item(type.menuMaterial(), Text.of("<c>☠ <e>{}", type.displayName()), lore);
    }

    private static ItemStack.Builder activeQuestItem(SkyBlockPlayer player) {
        SlayerService.QuestStatus status = SlayerService.status(player);
        SlayerQuest quest = status.quest();
        SlayerTierDefinition tier = status.tier();
        if (quest == null || tier == null) {
            return ItemStacks.item(Material.MAP, Text.of("<a>No Active Quest"), List.of());
        }
        List<Text> lore = new ArrayList<>();
        lore.add(Text.of("<7>Boss: <c>{} {}", quest.type().displayName(), quest.tier().numeral()));
        if (quest.slain()) {
            lore.add(Text.of("<7>Reward: <d>{} {} Slayer XP",
                SlayerFormat.commas(SlayerService.slayerXpReward(tier)), quest.type().categoryName()));
            lore.add(Text.empty());
            lore.add(Text.of("<e>Click to claim!"));
            return ItemStacks.item(Material.EXPERIENCE_BOTTLE, Text.of("<a>Boss slain!"), lore);
        }
        if (quest.bossSpawned()) {
            lore.add(Text.of("<7>Status: <e>Slay the boss!"));
        } else {
            lore.add(Text.of("<7>Progress: <e>{}<7>/<c>{} <7>Combat XP",
                SlayerFormat.commas(quest.combatXp()), SlayerFormat.commas(tier.requiredCombatXp())));
        }
        lore.add(Text.empty());
        lore.add(Text.of("<c>Click to cancel the quest!"));
        return ItemStacks.item(Material.FILLED_MAP, Text.of("<e>Ongoing Quest"), lore);
    }

    private static ItemStack.Builder autoSlayerItem(SkyBlockPlayer player) {
        DatapointSlayer.SlayerData data = player.getSlayerData();
        boolean unlocked = SlayerRewards.bonusLevel(data) >= SlayerRewards.AUTO_SLAYER_LEVEL;
        boolean enabled = unlocked && data.isAutoSlayer();
        return ItemStacks.item(enabled ? Material.LIME_DYE : Material.GRAY_DYE, Text.of("<b>Auto-Slayer"), List.of(
            Text.of("<7>Upon defeating a boss,"),
            Text.of("<a>automatically <7>completes the"),
            Text.of("<7>quest and starts another of the"),
            Text.of("<7>same type if you have enough"),
            Text.of("<6>coins <7>in your purse or bank."),
            Text.empty(),
            !unlocked ? Text.of("<c>Requires LVL {} on the first 3 bosses!", SlayerRewards.AUTO_SLAYER_LEVEL)
                : enabled ? Text.of("<a>ENABLED") : Text.of("<c>DISABLED"),
            unlocked ? Text.of("<e>Click to toggle!") : Text.empty()));
    }

    private static ItemStack.Builder leaderboardItem(SkyBlockPlayer player) {
        DatapointSlayer.SlayerData data = player.getSlayerData();
        List<Text> lore = new ArrayList<>();
        lore.add(Text.of("<8>Ultimate bragging rights"));
        lore.add(Text.empty());
        for (SlayerType type : ORDER) {
            int xp = data.progress(type).getXp();
            lore.add(xp == 0
                ? Text.of("<7>{}: <8>N/A", type.displayName())
                : Text.of("<7>{}: <d>{} <8>(#1)", type.displayName(), SlayerFormat.commas(xp)));
        }
        return ItemStacks.item(Material.EXPERIENCE_BOTTLE, Text.of("<b>Slayer Leaderboards"), lore);
    }

    private static ItemStack.Builder combatWisdomItem(SkyBlockPlayer player) {
        DatapointSlayer.SlayerData data = player.getSlayerData();
        List<Text> lore = new ArrayList<>(List.of(
            Text.of("<8>Slayer Bonus"),
            Text.empty(),
            Text.of("<7>Total Buff: <3>+{} ☯ Combat Wisdom", SlayerRewards.combatWisdom(data)),
            Text.empty(),
            Text.of("<7>Earn extra Combat EXP based on"),
            Text.of("<7>your unique slayer boss kills."),
            Text.empty(),
            Text.of("<8>Highest slain tiers")));
        for (SlayerType type : ORDER) {
            SlayerTier highest = SlayerRewards.highestTier(data, type);
            lore.add(highest == null
                ? Text.of("<7>{}: <8>No kills", type.displayName())
                : Text.of("<7>{}: " + highest.colourTag() + "Tier {}", type.displayName(), highest.numeral()));
        }
        lore.add(Text.empty());
        lore.add(Text.of("<7>Tier I, II, III grant <3>+1 ☯ Combat Wisdom<7>."));
        lore.add(Text.of("<7>Tier IV and V grant <3>+2 ☯ Combat Wisdom<7>."));
        return ItemStacks.item(Material.WHEAT, Text.of("<a>Global Combat Wisdom <7>Buff"), lore);
    }

    private static ItemStack.Builder bonusRewardsItem(SkyBlockPlayer player) {
        int level = SlayerRewards.bonusLevel(player.getSlayerData());
        return ItemStacks.item(Material.POWERED_RAIL, Text.of("<a>Slayer Bonus Rewards"), List.of(
            Text.of("<7>Unlock bonuses by reaching a"),
            Text.of("<7>LVL on the first 3 bosses."),
            Text.empty(),
            bonusLine(level, SlayerRewards.BONUS_TOKENS_LEVEL),
            Text.of("<7>Earn <a>+{} <7>of any boss's main", SlayerRewards.BONUS_TOKENS),
            Text.of("<7>token drop when slaying its"),
            Text.of("<7>mini-bosses."),
            Text.empty(),
            bonusLine(level, SlayerRewards.CHEAPER_SLAYERS_LEVEL),
            Text.of("<7>Slayers are <6>4% cheaper<7>.")));
    }

    private static Text bonusLine(int level, int required) {
        return Text.of(level >= required ? "<a>✔ LVL {}" : "<c>✖ LVL {}", required);
    }

    /** Client mods read the current boss from the first lore line and the drop after "Selected Drop". */
    private static ItemStack.Builder rngMeterItem(SkyBlockPlayer player) {
        SlayerQuest quest = SlayerService.status(player).quest();
        if (quest != null && SlayerRNGMeter.unlocked(player.getSlayerData(), quest.type())) {
            return GUISlayerRNGMeters.meterItem(player, quest.type());
        }
        return ItemStacks.item(Material.PAINTING, Text.of("<d>RNG Meter"), List.of(
            Text.empty(),
            Text.of("<7>Your <d>RNG Meter <7>fills with"),
            Text.of("<d>Slayer XP <7>every time you"),
            Text.of("<7>defeat a <a>Tier III <7>or higher!"),
            Text.empty(),
            Text.of("<7>When your meter is full, your"),
            Text.of("<7>selected drop will be guaranteed"),
            Text.of("<7>to drop the next time you defeat"),
            Text.of("<7>the boss!"),
            Text.empty(),
            Text.of("<e>Click to view!")));
    }
}
