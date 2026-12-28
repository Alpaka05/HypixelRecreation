package net.swofty.type.skyblockgeneric.potion;

import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.StringUtility;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkills;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.ItemRequirementsComponent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

/** Items that are used up with a right click for a temporary effect. */
public final class Consumables {
    private static final List<String> GULPS = List.of("SIP", "GULP", "SLURP", "CHUGALUG");
    private static final int MIXIN_POTIONS = 3;
    private static final long GUMMY_BEAR_MS = 3_600_000L;

    private Consumables() {
    }

    public static void drinkGodPotion(SkyBlockPlayer player, SkyBlockItem item) {
        long duration = godPotionDuration(player);
        ActiveEffects effects = ActiveEffectService.stored(player);
        if (effects.getGodPotionMs() + duration > GodPotion.MAX_DURATION_MS) {
            player.sendMessage("<c>You can't handle that much Godly power at once!");
            return;
        }
        List<Mixin> mixins = mixins(item);
        for (Mixin mixin : mixins) {
            if (!requirementsMet(player, new SkyBlockItem(mixin.getItem()))) return;
        }
        effects.addGodPotion(duration);
        mixins.forEach(mixin -> effects.addMixin(mixin, duration));
        ActiveEffectService.refresh(player);
        useUp(player);
        player.sendMessage("<a><l>{}! </l><e>The <c>God Potion <e>grants you powers for <9>{}<e>!",
                GULPS.get((int) (Math.random() * GULPS.size())), formatHours(duration));
    }

    /** A mixin on its own lasts as long as in the three God Potions it could have been brewed into. */
    public static void drinkMixin(SkyBlockPlayer player, SkyBlockItem item) {
        Mixin mixin = Mixin.of(item.getAttributeHandler().getPotentialType());
        if (mixin == null || !requirementsMet(player, item)) return;
        if (!player.isBoosterCookieActive()) {
            player.sendMessage("<c>You need an active Booster Cookie to consume Mixins!");
            return;
        }
        ActiveEffects effects = ActiveEffectService.stored(player);
        if (effects.getGodPotionMs() <= 0) {
            player.sendMessage("<c>You need an active God Potion to consume Mixins!");
            return;
        }
        long duration = MIXIN_POTIONS * godPotionDuration(player);
        effects.addMixin(mixin, duration);
        ActiveEffectService.refresh(player);
        useUp(player);
        player.sendMessage("<a><l>SCHLURP! </l><e>The effects of the <9>{} <e>have been extended by <9>{}<e>!",
                mixin.itemName(), formatHours(duration));
    }

    public static void eatGummyBear(SkyBlockPlayer player) {
        ActiveEffectService.apply(player, new ActiveEffect(PotionEffectType.SMOLDERING_POLARIZATION, 1)
                .withRemaining(GUMMY_BEAR_MS));
        useUp(player);
        player.sendMessage("<a>You ate a Re-heated Gummy Polar Bear!");
    }

    public static long godPotionDuration(SkyBlockPlayer player) {
        DatapointSkills.PlayerSkills skills = player.getSkills();
        return player.getPetData().dispatch(new PetEvent.GodPotionDuration(player, null,
                GodPotion.durationMs(skills.getCurrentLevel(SkillCategories.ALCHEMY)))).durationMs();
    }

    public static List<Mixin> mixins(SkyBlockItem godPotion) {
        List<Mixin> mixins = new ArrayList<>();
        for (String name : godPotion.getAttributeHandler().getMixins()) {
            Mixin mixin = Mixin.fromName(name);
            if (mixin != null) mixins.add(mixin);
        }
        return mixins;
    }

    public static List<String> godPotionLore(SkyBlockItem item, @Nullable SkyBlockPlayer player) {
        List<String> lore = new ArrayList<>(List.of(
                "<7>Consume this potion to receive an",
                "<7>assortment of positive <d>potion effects<7>!",
                ""));
        int alchemy = player == null ? 0 : player.getSkills().getCurrentLevel(SkillCategories.ALCHEMY);
        lore.add("<7>Duration: <a>" + formatHours(player == null ? GodPotion.durationMs(0) : godPotionDuration(player)));
        lore.add("  <a>+12h <7>Default");
        if (alchemy > 0) {
            lore.add("  <a>+" + StringUtility.decimalify(0.24 * Math.min(alchemy, 50), 1) + "h <b>Alchemy Level");
        }
        List<Mixin> mixins = mixins(item);
        if (!mixins.isEmpty()) {
            lore.add("");
            lore.add("<7>Mixins:");
            mixins.forEach(mixin -> lore.add("<9>" + mixin.getDisplayName()));
        }
        lore.addAll(List.of("", "<7>The duration of God Potions can be stacked!", "", "<e>Right-click to consume!"));
        return lore;
    }

    public static String formatHours(long milliseconds) {
        long minutes = milliseconds / 60_000;
        return minutes / 60 + "h " + minutes % 60 + "m";
    }

    private static boolean requirementsMet(SkyBlockPlayer player, SkyBlockItem item) {
        return !item.hasComponent(ItemRequirementsComponent.class)
                || item.getComponent(ItemRequirementsComponent.class).ensureCanUse(player);
    }

    private static void useUp(SkyBlockPlayer player) {
        ItemStack held = player.getItemInMainHand();
        player.setItemInMainHand(held.amount() > 1 ? held.withAmount(held.amount() - 1) : ItemStack.AIR);
        player.playSound(Sound.sound(Key.key("entity.generic.drink"), Sound.Source.PLAYER, 1f, 1f));
    }
}
