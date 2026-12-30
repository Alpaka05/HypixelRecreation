package net.swofty.type.skyblockgeneric.gui.inventories.essence;

import lombok.Getter;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.upgrade.Essence;
import net.swofty.type.skyblockgeneric.item.upgrade.EssencePerk;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import static net.swofty.type.skyblockgeneric.item.upgrade.EssencePerk.*;

/** What an essence shop sells and where it lies in the menu. */
@Getter
public enum EssenceShop {
    UNDEAD(Essence.UNDEAD, "71d7c816fc8c636d7f50a93a0ba7aaeff06c96a561645e9eb1bef391655c531",
            List.of("<7>perks useful in <c>The Catacombs<7>!"),
            Map.of(11, BOSS_LUCK, 12, LOOTING, 13, HELP_OF_THE_FAIRIES, 14, HEALTH_ESSENCE, 15, DEFENSE_ESSENCE,
                    16, STRENGTH_ESSENCE, 19, INTELLIGENCE_ESSENCE, 20, CRITICAL_ESSENCE), Map.of()),
    WITHER(Essence.WITHER, "c4db4adfa9bf48ff5d41707ae34ea78bd2371659fcd8cd8934749af4cce9b",
            List.of("<7>permanent perks!"),
            Map.of(11, FORBIDDEN_HEALTH, 12, FORBIDDEN_DEFENSE, 13, FORBIDDEN_SPEED, 14, FORBIDDEN_INTELLIGENCE,
                    15, FORBIDDEN_STRENGTH, 16, FORBIDDEN_BLESSING, 19, ECHOS_OF_THE_LOST),
            Map.of(10, new Offer(ItemType.INFINIPOT, 5_000))),
    DRAGON(Essence.DRAGON, "33ff416aa8bec1665b92701fbe68a4effff3d06ed9147454fa77712dd6079b33",
            List.of("<7>perks useful in <d>The End <7>and beyond!"),
            Map.of(19, ONE_PUNCH, 21, RECHARGE, 23, RAGEBORN, 25, ZEALUCK, 29, ENDER_TRAINING, 30, INFUSED_DRAGON,
                    31, TWO_HEADED_STRIKE, 32, DRAGON_PIPER, 33, UNBRIDLED_RAGE),
            Map.of(38, new Offer(ItemType.DRAGON_SCALE, 5), 39, new Offer(ItemType.DRAGON_CLAW, 10),
                    40, new Offer(ItemType.DRAGON_HORN, 20), 41, new Offer(ItemType.PEARLESCENT_DYE, 50),
                    42, new Offer(ItemType.ENDERMAN_CORTEX_REWRITER, 100))),
    SPIDER(Essence.SPIDER, "16617131250e578333a441fdf4a5b8c62163640a9d06cd67db89031d03accf6",
            List.of("<7>perks useful in the <c>Spider's Den", "<7>and beyond!"),
            Map.of(20, EMPOWERED_AGILITY, 21, VERMIN_CONTROL, 22, BANE, 23, SPIDER_TRAINING, 24, TOXOPHILITE), Map.of()),
    ICE(Essence.ICE, "ddba642efffa13ec3730eafc5914ab68115c1f998803f74452e2e0cd26af0b8",
            List.of("<7>perks useful in <c>Jerry's Workshop", "<7>and beyond!"),
            Map.of(21, COLD_EFFICIENCY, 22, COOLED_FORGES, 23, FROZEN_SKIN, 30, SEASON_OF_JOY, 32, DRAKE_PIPER),
            Map.of(31, new Offer(() -> new SkyBlockEnchantment(EnchantmentType.EXPERIENCE, 5).asBook(), 15_000))),
    GOLD(Essence.GOLD, "8816606260779b23ed15f87c56c932240db745f86f683d1f4deb83a4a125fa7b",
            List.of("<7>perks useful in the <2>Dwarven Mines", "<7>and beyond!"),
            Map.of(19, HEART_OF_GOLD, 20, TREASURE_OF_THE_EARTH, 21, DWARVEN_TRAINING, 23, UNBREAKING,
                    24, EAGER_MINER, 25, MIDAS_LURE), Map.of()),
    DIAMOND(Essence.DIAMOND, "964f25cfff754f287a9838d8efe03998073c22df7a9d3025c425e3ed7ff52c20",
            List.of("<7>perks useful on Mining Islands and", "<7>beyond!"),
            Map.of(19, RADIANT_FISHER, 20, DIAMOND_IN_THE_ROUGH, 21, RHINESTONE_INFUSION, 23, UNDER_PRESSURE,
                    24, HIGH_ROLLER, 25, RETURN_TO_SENDER), Map.of()),
    CRIMSON(Essence.CRIMSON, "67c41930f8ff0f2b0430e169ae5f38e984df1244215705c6f173862844543e9d",
            List.of("<7>perks useful in the <c>Crimson Isle<7>,", "<c>Kuudra Boss Fight<7> and beyond!"),
            Map.of(20, STRONGARM, 21, FRESH_TOOLS, 23, FUNGUS_FORTUNA, 24, HARENA_FORTUNA, 29, HEADSTART,
                    30, KUUDRA_MASTER, 32, CRIMSON_TRAINING, 33, WITHER_PIPER), Map.of()),
    FOREST(Essence.FOREST, "e019ece125ec79f95178e1af4da2a8b982de71ed42c31cac4b1d2f665355df5a",
            List.of("<7>perks useful on Foraging Islands and", "<7>beyond!"),
            Map.of(19, TRAPPED, 20, AXED, 21, EXTREME_PRESSURE, 23, LUMBERJACK, 24, TASTY, 25, FOREST_TRAINING),
            Map.of(31, new Offer(ItemType.WOODEN_BAIT, 100))),
    FOSSIL(Essence.FOSSIL, "93a1b830399ab432a5178fdaf3939b24bf25c724a66be947296c503352bc380d",
            List.of("<7>perks useful in the <b>Glacite Tunnels", "<7>and beyond!"),
            Map.of(19, PREHISTORIAN, 20, RESOURCEFUL, 21, CHILLED_TO_THE_BONE, 23, DWARVEN_EXPERTISE,
                    24, SLEIGHT_OF_HAND, 25, CUT_LOOSE), Map.of());

    /** An item that can be bought as often as the player likes. */
    public record Offer(Supplier<SkyBlockItem> item, int cost) {
        Offer(ItemType item, int cost) {
            this(() -> new SkyBlockItem(item), cost);
        }
    }

    private final Essence essence;
    private final String texture;
    private final List<String> purpose;
    private final Map<Integer, EssencePerk> perks;
    private final Map<Integer, Offer> offers;

    EssenceShop(Essence essence, String texture, List<String> purpose, Map<Integer, EssencePerk> perks, Map<Integer, Offer> offers) {
        this.essence = essence;
        this.texture = texture;
        this.purpose = purpose;
        this.perks = perks;
        this.offers = offers;
    }

    public String getTitle() {
        return essence.getDisplayName() + " Shop";
    }
}
