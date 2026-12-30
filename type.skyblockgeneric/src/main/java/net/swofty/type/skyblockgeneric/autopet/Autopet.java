package net.swofty.type.skyblockgeneric.autopet;

import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributePetData;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointAutopet;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.PetComponent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

/** Equips pets by the rules a player set up. */
@UtilityClass
public class Autopet {
    public static final int MAX_RULES = 28;
    public static final int RULES_PER_PACK = 2;
    private static final int MAX_ACTIVATIONS = 2;
    private static final long COOLDOWN_MS = 2 * 50L;

    public static DatapointAutopet.AutopetData data(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.AUTOPET, DatapointAutopet.class).getValue();
    }

    public static void save(SkyBlockPlayer player) {
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.AUTOPET, DatapointAutopet.class).setValue(data(player));
    }

    public static boolean consumePack(SkyBlockPlayer player) {
        DatapointAutopet.AutopetData data = data(player);
        if (data.getUnlockedRules() >= MAX_RULES) {
            player.sendMessage("<c>You already unlocked all Autopet rules!");
            return false;
        }
        data.setUnlockedRules(Math.min(MAX_RULES, data.getUnlockedRules() + RULES_PER_PACK));
        save(player);
        player.sendMessage("<a>You added <b>+{} <a>rules to your <c>Autopet<a>!", RULES_PER_PACK);
        player.sendMessage("<e>You may now setup up to <b>{} <e>rules!", data.getUnlockedRules());
        player.playSuccessSound();
        return true;
    }

    public static void onJoin(SkyBlockPlayer player) {
        ServerType origin = player.getOriginServer();
        if (origin == null || !origin.isSkyBlock()) fire(player, AutopetTrigger.LOGIN);
        fire(player, AutopetTrigger.ENTER_ISLAND, HypixelConst.getTypeLoader().getType().name());
    }

    /** Called from hot paths: players without rules leave at once, and nothing is evaluated before a trigger matches. */
    public static void fire(SkyBlockPlayer player, AutopetTrigger trigger, String... options) {
        SkyBlockDataHandler handler = SkyBlockDataHandler.getUser(player);
        if (handler == null) return;
        DatapointAutopet.AutopetData data = handler.get(SkyBlockDataHandler.Data.AUTOPET, DatapointAutopet.class).getValue();
        List<AutopetRule> rules = data.getRules();
        if (rules.isEmpty()) return;

        int activations = 0;
        for (int index = 0; index < rules.size() && activations < MAX_ACTIVATIONS; index++) {
            AutopetRule rule = rules.get(index);
            if (!rule.isTriggeredBy(trigger, options)) continue;
            if (activations == 0 && System.currentTimeMillis() - data.getLastActivation() < COOLDOWN_MS) return;
            if (!equip(player, rule, index)) continue;
            data.setLastActivation(System.currentTimeMillis());
            activations++;
        }
    }

    private static boolean equip(SkyBlockPlayer player, AutopetRule rule, int index) {
        ItemType type = rule.pet();
        SkyBlockItem pet = player.getPetData().getPet(type);
        if (pet == null || pet == player.getPetData().getEnabledPet() || rule.isExcepted(player)) return false;

        player.getPetData().setEnabled(type, true);
        player.getPetData().updatePetEntityImpl(player);
        player.sendMessage(message(player, rule, pet, index));
        return true;
    }

    private static Component message(SkyBlockPlayer player, AutopetRule rule, SkyBlockItem pet, int index) {
        ItemAttributePetData.PetData petData = pet.getAttributeHandler().getPetData();
        Rarity rarity = pet.getAttributeHandler().getRarity();
        Text skin = petData.getSkinId() == null ? Text.empty() : Text.of("<color:{}> ✦",
                new SkyBlockItem(petData.getSkinId()).getAttributeHandler().getRarity().getColor());
        return Text.of("<c>Autopet <e>equipped your <7>[Lvl {}] <color:{}>{}{}<e>! <a><l>VIEW RULE",
                        petData.getAsLevel(rarity), rarity.getColor(),
                        pet.getComponent(PetComponent.class).getPetName(), skin).asComponent()
                .hoverEvent(HoverEvent.showText(Component.join(JoinConfiguration.newlines(), rule.describe(player))))
                .clickEvent(ClickEvent.runCommand("/viewautopetrule " + (index + 1)));
    }
}
