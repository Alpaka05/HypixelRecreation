package net.swofty.type.skyblockgeneric.fishing.catches;

import net.swofty.commons.skyblock.PackSprite;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.StringUtility;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.crimson.CrimsonIsleService;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointTrophyFish;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureSpawner;
import net.swofty.type.skyblockgeneric.fishing.FishingService;
import net.swofty.type.skyblockgeneric.fishing.registry.TrophyFishDefinition;
import net.swofty.type.skyblockgeneric.item.handlers.reforge.ReforgeBonuses;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelCause;
import net.swofty.type.skyblockgeneric.levels.abstr.SkyBlockLevelCauseAbstr;
import net.swofty.type.skyblockgeneric.levels.causes.TrophyFishLevelCause;
import net.swofty.type.skyblockgeneric.user.BoosterCookie;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * Sealed view of what the rod can pull out of the water. Each variant
 * carries exactly its own fields — no bag of nullable @Nullable strings —
 * and owns its own {@link #apply(CatchAwardContext)} so the FishingService
 * dispatches by polymorphism rather than switch-on-kind.
 */
public sealed interface CatchPayload {

    /** Fishing skill XP to award; sea creatures intentionally return 0 (their kill awards XP separately). */
    double skillXp();

    /** Short human label for telemetry / chat — variants pick the format. */
    String summary();

    /** Run the catch's side-effects on the player. */
    void apply(CatchAwardContext ctx);

    /* ------------------------------------------------------------------ */
    /*  Variants                                                          */
    /* ------------------------------------------------------------------ */

    record Multi(List<CatchPayload> payloads) implements CatchPayload {
        @Override public double skillXp() { return payloads.stream().mapToDouble(CatchPayload::skillXp).sum(); }
        @Override public String summary() { return payloads.stream().map(CatchPayload::summary).toList().toString(); }
        @Override public void apply(CatchAwardContext ctx) { payloads.forEach(payload -> payload.apply(ctx)); }
    }

    record Item(String itemId, int amount, double skillXp, @Nullable TreasureTier tier) implements CatchPayload {
        public Item(String itemId, int amount, double skillXp, boolean fromTreasure) {
            this(itemId, amount, skillXp, fromTreasure ? TreasureTier.GOOD : null);
        }

        public boolean fromTreasure() {
            return tier != null;
        }

        @Override public String summary() { return (fromTreasure() ? "treasure " : "") + amount + "x " + itemId; }

        @Override
        public void apply(CatchAwardContext ctx) {
            ItemType type = ItemType.valueOf(itemId);
            int amount = fromTreasure() && type == ItemType.ICE_ESSENCE && ReforgeBonuses.has(ctx.rod(), "Treacherous")
                    ? (int) Math.round(this.amount * 1.2) : this.amount;
            ctx.give(type, amount);
            if (tier == null) return;

            SkyBlockItem item = new SkyBlockItem(type);
            String displayName = StringUtility.stripColor(item.getDisplayName());
            String article = "AEIOU".indexOf(displayName.charAt(0)) >= 0 ? "an" : "a";
            Text name = Text.of("<color:{0}>{1}", item.getAttributeHandler().getRarity().getColor(), displayName);
            tier.announce(ctx.player(), amount == 1 ? Text.of("{} {}<f>", article, name) : Text.of("{} <f>x{}", name, amount));
        }
    }

    record Coins(int amount, double skillXp, TreasureTier tier) implements CatchPayload {
        @Override public String summary() { return "treasure " + amount + " coins"; }

        @Override
        public void apply(CatchAwardContext ctx) {
            ctx.player().addCoins(amount);
            tier.announce(ctx.player(), Text.of("<6>{} Coins<f>", StringUtility.commaify(amount)));
        }
    }

    record SeaCreature(String seaCreatureId, double skillXp, int spawnCount) implements CatchPayload {
        public SeaCreature(String seaCreatureId, double skillXp) {
            this(seaCreatureId, skillXp, 1);
        }

        public SeaCreature withDoubleHook() {
            return new SeaCreature(seaCreatureId, skillXp, 2);
        }

        @Override public String summary() {
            return spawnCount > 1 ? "double-hook " + seaCreatureId : "sea creature " + seaCreatureId;
        }

        @Override
        public void apply(CatchAwardContext ctx) {
            if (spawnCount > 1) {
                ctx.player().sendMessage("<a>It's a Double Hook! Woot woot!");
            }
            SeaCreatureSpawner.spawnCatch(ctx.player(), seaCreatureId, ctx.hookPosition(), spawnCount);
        }
    }

    record TrophyFish(TrophyFishDefinition fish, TrophyTier tier) implements CatchPayload {
        private static final int GOLD_BITS = 15;
        private static final int DIAMOND_BITS = 30;

        @Override public double skillXp() { return 300; }
        @Override public String summary() { return "trophy " + tier.name() + " " + fish.id(); }

        @Override
        public void apply(CatchAwardContext ctx) {
            SkyBlockPlayer player = ctx.player();
            ItemType type = fish.itemType(tier);
            if (player.canInsertItemIntoSacks(type, 1)) {
                player.getSackItems().increase(type, 1);
            } else {
                player.addAndUpdateItem(type);
            }

            DatapointTrophyFish.TrophyFishData data = player.getTrophyFishData();
            data.getProgress(fish.id()).increment(tier.name());
            player.getSkyblockDataHandler()
                    .get(SkyBlockDataHandler.Data.TROPHY_FISH, DatapointTrophyFish.class)
                    .setValue(data);
            CrimsonIsleService.onTrophyFishCaught(player, fish.id());

            for (TrophyTier reached : TrophyTier.values()) {
                if (reached.compareTo(tier) > 0) break;
                SkyBlockLevelCauseAbstr cause = SkyBlockLevelCause.getCause(TrophyFishLevelCause.key(fish.id(), reached));
                if (cause != null) player.getSkyBlockExperience().addExperience(cause);
            }
            if (tier == TrophyTier.GOLD) BoosterCookie.earnBits(player, GOLD_BITS);
            if (tier == TrophyTier.DIAMOND) BoosterCookie.earnBits(player, DIAMOND_BITS);

            player.sendMessage("<6>{} <l>TROPHY FISH! </l><f>You caught {} <color:{}><l>{}</l><f>!",
                    PackSprite.STAT_TROPHY_CHANCE.getSprite(), fish.coloredName(), tier.colour(), tier.name());
        }
    }

    record Quest(String itemId, int amount, double skillXp, String message) implements CatchPayload {
        @Override public String summary() { return "quest " + itemId; }

        @Override
        public void apply(CatchAwardContext ctx) {
            ctx.player().addAndUpdateItem(ItemType.valueOf(itemId), amount);
            ctx.player().sendMessage("<d><l>QUEST CATCH! </l><7>{}", message);
        }
    }

    record Special(String itemId, int amount, double skillXp, boolean corrupted) implements CatchPayload {
        @Override public String summary() { return "special " + itemId; }

        @Override
        public void apply(CatchAwardContext ctx) {
            ItemType type = ItemType.valueOf(itemId);
            ctx.give(type, amount);
            Text prefix = corrupted ? Text.of("<5><l>CORRUPTED! ") : Text.of("<d><l>WONDROUS CATCH! ");
            ctx.player().sendMessage(prefix.append("<7>You found <a>{}<7>!", itemId));
        }
    }
}
