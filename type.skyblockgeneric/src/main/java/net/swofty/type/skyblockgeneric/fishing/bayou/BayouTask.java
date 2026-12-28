package net.swofty.type.skyblockgeneric.fishing.bayou;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum BayouTask {
    LEARN_ABOUT_JUNK("Learn About Junk"),
    APPLY_ROD_PART("Apply a Rod Part"),
    LEARN_ABOUT_HOTSPOTS("Learn About Hotspots"),

    LILY_PAD_COLLECTION_1("Reach Lily Pad Collection I"),
    CATCH_RUSTY_COIN("Catch a Rusty Coin"),
    PURCHASE_TREASURE_BAIT("Purchase Treasure Bait"),
    CATCH_TRASH_GOBBLER("Catch a Trash Gobbler"),
    CATCH_DUMPSTER_DIVER("Catch a Dumpster Diver"),

    LILY_PAD_COLLECTION_3("Reach Lily Pad Collection III"),
    PURCHASE_JUNK_TALISMAN("Purchase a Junk Talisman"),
    PURCHASE_CHALLENGING_ROD("Purchase a Challenging Rod"),
    PURCHASE_BACKWATER_ARMOR("Purchase a Piece of Backwater Armor"),
    PURCHASE_HERMIT_CRAB("Purchase a Hermit Crab Pet"),
    CATCH_HOTSPOT_SEA_CREATURE("Catch a Hotspot Sea Creature"),

    LILY_PAD_COLLECTION_5("Reach Lily Pad Collection V"),
    CATCH_BUSTED_BELT_BUCKLE("Catch a Busted Belt Buckle"),
    CATCH_BANSHEE("Catch a Banshee"),
    UNCOMMON_HERMIT_CRAB("Upgrade Hermit Crab Pet to UNCOMMON at Kat"),
    APPLY_STINGY_SINKER("Apply a Stingy Sinker to Your Rod"),
    PURCHASE_JUNK_RING("Purchase a Junk Ring"),

    LILY_PAD_COLLECTION_7("Reach Lily Pad Collection VII"),
    CATCH_BAYOU_SLUDGE("Catch a Bayou Sludge"),
    APPLY_BRONZE_SHIP_HELM("Apply a Bronze Ship Helm"),
    APPLY_BRONZE_SHIP_ENGINE("Apply a Bronze Ship Engine"),
    RARE_HERMIT_CRAB("Upgrade Hermit Crab Pet to RARE at Kat"),
    APPLY_SPEEDY_LINE("Apply a Speedy Line to Your Rod"),

    LILY_PAD_COLLECTION_8("Reach Lily Pad Collection VIII"),
    CATCH_ALLIGATOR("Catch an Alligator"),
    CATCH_OLD_LEATHER_BOOT("Catch an Old Leather Boot"),
    APPLY_BRONZE_SHIP_HULL("Apply a Bronze Ship Hull"),
    EPIC_HERMIT_CRAB("Upgrade Hermit Crab Pet to EPIC at Kat"),
    PURCHASE_JUNK_ARTIFACT("Purchase a Junk Artifact"),

    LILY_PAD_COLLECTION_9("Reach Lily Pad Collection IX"),
    CATCH_TITANOBOA("Catch a Titanoboa"),
    CRAFT_BAYOU_WATER_ORB("Craft a Bayou Water Orb"),
    APPLY_TREASURE_HOOK("Apply a Treasure Hook to Your Rod"),
    PURCHASE_GOLD_BOTTLE_CAP("Purchase a Gold Bottle Cap"),
    LEGENDARY_HERMIT_CRAB("Upgrade Hermit Crab Pet to LEGENDARY at Kat");

    private final String displayName;
}
