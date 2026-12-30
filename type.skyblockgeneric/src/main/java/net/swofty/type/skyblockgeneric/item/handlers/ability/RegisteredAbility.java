package net.swofty.type.skyblockgeneric.item.handlers.ability;

import lombok.Getter;
import lombok.NonNull;
import net.minestom.server.coordinate.Point;
import net.minestom.server.instance.block.BlockFace;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.data.datapoints.DatapointInteger;
import net.swofty.type.skyblockgeneric.item.upgrade.EssencePerk;
import net.swofty.type.skyblockgeneric.race.RaceManager;
import net.swofty.type.skyblockgeneric.hunting.AttributeCombat;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.UltimateEnchantments;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentRefrigerate;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentUltimateWise;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability.WebOfLies;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetEffectDispatcher;
import net.swofty.type.skyblockgeneric.item.upgrade.ItemModifier;
import net.swofty.type.skyblockgeneric.user.SkyBlockActionBar;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.function.BiFunction;

import static net.swofty.commons.StringUtility.decimalify;

@Getter
public class RegisteredAbility {
    private static final Set<String> TELEPORTS = Set.of("INSTANT_TRANSMISSION", "ETHER_TRANSMISSION", "ETHER_TRANSMISSION_CONDUIT", "WITHER_IMPACT");

    private final String id;
    private final String name;
    private final BiFunction<SkyBlockPlayer, SkyBlockItem, String> description;
    private final AbilityActivation activation;
    private final int cooldownTicks;
    private final AbilityCost cost;
    private final AbilityAction action;

    public RegisteredAbility(String id, String name, BiFunction<SkyBlockPlayer, SkyBlockItem, String> description,
                             AbilityActivation activation, int cooldownTicks,
                             AbilityCost cost, AbilityAction action) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.activation = activation;
        this.cooldownTicks = cooldownTicks;
        this.cost = cost;
        this.action = action;
    }

    public boolean execute(SkyBlockPlayer player, SkyBlockItem item) {
        return execute(player, item, null, null);
    }

    public boolean execute(SkyBlockPlayer player, SkyBlockItem item, Point targetedBlock, BlockFace blockFace) {
        if (TELEPORTS.contains(id) && WebOfLies.blocksTeleport(player)) return false;
        if (player.getAbilityHandler().areAbilitiesDisabled() || RaceManager.forbidsAbility(player, id)) return false;
        if (!cost.canUse(player)) {
            cost.onFail(player);
            return false;
        }
        if (!action.execute(player, item, targetedBlock, blockFace)){
            return false;
        }
        cost.onUse(player, this);
        player.getPetData().dispatch(new PetEvent.AbilityCast(player, player.getPetData().getEnabledPet(), this));
        return true;
    }

    /** Called before cost and cooldown are checked; true if this click finished an earlier cast instead of starting one. */
    public boolean recast(SkyBlockPlayer player) {
        return false;
    }

    @FunctionalInterface
    public interface Description {
        void execute(SkyBlockPlayer player, SkyBlockItem item, Point targetedBlock, BlockFace blockFace);
    }

    @FunctionalInterface
    public interface AbilityAction {
        boolean execute(SkyBlockPlayer player, SkyBlockItem item, Point targetedBlock, BlockFace blockFace);
    }

    @Getter
    public enum AbilityActivation {
        RIGHT_CLICK("RIGHT CLICK"),
        LEFT_CLICK("LEFT CLICK"),
        LEFT_CLICK_BLOCK("LEFT CLICK"),
        RIGHT_CLICK_BLOCK("RIGHT CLICK"),
        SNEAK_RIGHT_CLICK("SNEAK RIGHT CLICK"),
        SNEAK_LEFT_CLICK("SNEAK LEFT CLICK"),
        ON_SHOOT("ON SHOOT"),
        NEVER("")
        ;

        private final @NonNull String display;

        AbilityActivation(@NotNull String display) {
            this.display = display;
        }
    }

    public static abstract class AbilityCost {
        public abstract boolean canUse(@NonNull SkyBlockPlayer player);
        public abstract void onUse(@NonNull SkyBlockPlayer player, @NonNull RegisteredAbility ability);
        public abstract void onFail(@NonNull SkyBlockPlayer player);
        public abstract @Nullable String getLoreDisplay();

        public @Nullable String getLoreDisplay(SkyBlockItem item) {
            return getLoreDisplay();
        }

        /** The mana cost after the upgrades of the item that is being cast and the worn armor. */
        protected static int effectiveManaCost(SkyBlockPlayer player, int cost) {
            SkyBlockItem castItem = player.getAbilityHandler().getCastItem();
            return ArmorSetEffectDispatcher.modifyManaCost(player, castItem == null ? cost : manaCostWith(castItem, cost));
        }

        /** Mana Disintegrators and Ultimate Wise lower the mana cost of the item they are on. */
        protected static int manaCostWith(SkyBlockItem item, int cost) {
            return EnchantmentUltimateWise.reduceManaCost(item, ItemModifier.reducedManaCost(item, cost));
        }
    }

    public static class AbilityManaCost extends AbilityCost {
        private final int cost;

        public AbilityManaCost(int cost) {
            this.cost = cost;
        }

        @Override
        public boolean canUse(@NotNull SkyBlockPlayer player) {
            return player.getMana() >= effectiveCost(player);
        }

        @Override
        public void onUse(@NonNull SkyBlockPlayer player, @NonNull RegisteredAbility ability) {
            SkyBlockItem pet = player.getPetData().getEnabledPet();
            PetEvent.ManaCost manaCost = player.getPetData()
                    .dispatch(new PetEvent.ManaCost(player, pet, ability, effectiveCost(player)));
            if (manaCost.free()) return;
            showUse(player, ability, manaCost.cost());
            player.setMana(player.getMana() - (float) manaCost.cost());
            EnchantmentRefrigerate.onManaUsed(player, manaCost.cost());
        }

        @Override
        public void onFail(@NonNull SkyBlockPlayer player) {
            SkyBlockActionBar.getFor(player).addReplacement(
                    SkyBlockActionBar.BarSection.MANA,
                    Text.of("<c><l>NOT ENOUGH MANA"),
                    20 * 2,
                    2
            );
        }

        @Override
        public String getLoreDisplay() {
            return "<8>Mana Cost: <3>" + cost;
        }

        @Override
        public String getLoreDisplay(SkyBlockItem item) {
            int reduced = manaCostWith(item, cost);
            return reduced == cost ? getLoreDisplay() : "<8>Mana Cost: <3>" + reduced;
        }

        protected int baseCost(SkyBlockPlayer player) {
            return cost;
        }

        protected static void showUse(SkyBlockPlayer player, RegisteredAbility ability, double mana) {
            SkyBlockActionBar.getFor(player).addReplacement(
                    SkyBlockActionBar.BarSection.MANA,
                    Text.of("<b>-{} Mana (<6>{}</6>)", decimalify(mana, 2), ability.getName()),
                    20,
                    2
            );
        }

        private int effectiveCost(SkyBlockPlayer player) {
            return effectiveManaCost(player, AttributeCombat.modifyManaCost(player, baseCost(player)));
        }
    }


    /** The mana cost of an ability that moves the player, which Empowered Agility lowers. */
    public static class AbilityMovementManaCost extends AbilityManaCost {
        public AbilityMovementManaCost(int cost) {
            super(cost);
        }

        @Override
        protected int baseCost(SkyBlockPlayer player) {
            return movementManaCost(player, super.baseCost(player));
        }
    }

    protected static int movementManaCost(SkyBlockPlayer player, int cost) {
        return (int) Math.ceil(cost * (1 - EssencePerk.EMPOWERED_AGILITY.getValue(player) / 100));
    }

    public static class AbilityManaSoulflowCost extends AbilityCost {
        private final int cost;
        private final int soulflow;

        public AbilityManaSoulflowCost(int cost, int soulflow) {
            this.cost = cost;
            this.soulflow = soulflow;
        }

        @Override
        public boolean canUse(@NotNull SkyBlockPlayer player) {
            return (player.getMana() >= effectiveCost(player)) && (player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.SOULFLOW, DatapointInteger.class).getValue() >= soulflow);
        }

        @Override
        public void onUse(@NonNull SkyBlockPlayer player, @NonNull RegisteredAbility ability) {
            SkyBlockItem pet = player.getPetData().getEnabledPet();
            PetEvent.ManaCost manaCost = player.getPetData()
                    .dispatch(new PetEvent.ManaCost(player, pet, ability, effectiveCost(player)));
            if (manaCost.free()) return;
            double finalCost = manaCost.cost();
            SkyBlockActionBar.getFor(player).addReplacement(
                    SkyBlockActionBar.BarSection.MANA,
                    Text.of("<b>-{} Mana (<6>{}</6>)", decimalify(finalCost, 2), ability.getName()),
                    20,
                    2
            );
            player.setMana(player.getMana() - (float) finalCost);
            EnchantmentRefrigerate.onManaUsed(player, finalCost);
            player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.SOULFLOW, DatapointInteger.class).setValue(
                    player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.SOULFLOW, DatapointInteger.class).getValue() - soulflow
            );
        }

        @Override
        public void onFail(@NonNull SkyBlockPlayer player) {
            if (player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.SOULFLOW, DatapointInteger.class).getValue() < soulflow) {
                SkyBlockActionBar.getFor(player).addReplacement(
                        SkyBlockActionBar.BarSection.MANA,
                        Text.of("<c><l>NOT ENOUGH SOULFLOW"),
                        20 * 2,
                        2
                );
                return;
            }
            SkyBlockActionBar.getFor(player).addReplacement(
                    SkyBlockActionBar.BarSection.MANA,
                    Text.of("<c><l>NOT ENOUGH MANA"),
                    20 * 2,
                    2
            );
        }

        @Override
        public String getLoreDisplay() {
            return "<8>Soulflow Cost: <3>" + soulflow + "\n<8>Mana Cost: <3>" + cost;
        }

        protected int baseCost(SkyBlockPlayer player) {
            return cost;
        }

        private int effectiveCost(SkyBlockPlayer player) {
            return effectiveManaCost(player, AttributeCombat.modifyManaCost(player, baseCost(player)));
        }
    }

    public static class AbilityVitalityCost extends AbilityCost {
        private final int cost;

        public AbilityVitalityCost(int cost) {
            this.cost = cost;
        }

        @Override
        public boolean canUse(@NotNull SkyBlockPlayer player) {
            return player.getVitality() >= cost;
        }

        @Override
        public void onUse(@NonNull SkyBlockPlayer player, @NonNull RegisteredAbility ability) {
            player.spendVitality(cost);
        }

        @Override
        public void onFail(@NonNull SkyBlockPlayer player) {
            SkyBlockActionBar.getFor(player).addReplacement(
                    SkyBlockActionBar.BarSection.MANA,
                    Text.of("<c><l>NOT ENOUGH VITALITY"),
                    20 * 2,
                    2
            );
        }

        @Override
        public String getLoreDisplay() {
            return "<8>Vitality Cost: <4>" + cost;
        }
    }

    public static class NoAbilityCost extends AbilityCost {
        @Override
        public boolean canUse(@NotNull SkyBlockPlayer player) {
            return true;
        }

        @Override
        public void onUse(@NonNull SkyBlockPlayer player, @NonNull RegisteredAbility ability) {}

        @Override
        public void onFail(@NonNull SkyBlockPlayer player) {}

        @Override
        public String getLoreDisplay() {
            return null;
        }
    }
}
