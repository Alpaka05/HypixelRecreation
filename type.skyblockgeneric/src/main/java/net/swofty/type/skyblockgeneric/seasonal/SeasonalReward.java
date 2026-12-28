package net.swofty.type.skyblockgeneric.seasonal;

import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

public sealed interface SeasonalReward {
    /** The skills that random Skill XP is given in. */
    List<SkillCategories> SKILLS = List.of(SkillCategories.COMBAT, SkillCategories.FARMING, SkillCategories.FISHING,
            SkillCategories.MINING, SkillCategories.FORAGING, SkillCategories.ENCHANTING, SkillCategories.ALCHEMY);

    /** Hands the reward out and returns how the chat calls it. */
    Text grant(SkyBlockPlayer player);

    /** Only coins and Skill XP can be increased. */
    default SeasonalReward multiply(double multiplier) {
        return this;
    }

    static SeasonalReward item(ItemType type, int amount) {
        return new Item(() -> new SkyBlockItem(type, amount));
    }

    record Item(Supplier<SkyBlockItem> item) implements SeasonalReward {
        @Override
        public Text grant(SkyBlockPlayer player) {
            SkyBlockItem reward = item.get();
            Text name = Text.of("<color:{}>{}", reward.getAttributeHandler().getRarity().getColor(), reward.getDisplayName());
            int amount = reward.getAmount();
            player.addAndUpdateItem(reward);
            return amount > 1 ? Text.of("<7>{}x {}", amount, name) : name;
        }
    }

    record Coins(double amount) implements SeasonalReward {
        @Override
        public Text grant(SkyBlockPlayer player) {
            player.addCoins(amount);
            return Text.of("<6>+{} Coins", StringUtility.commaify(amount));
        }

        @Override
        public SeasonalReward multiply(double multiplier) {
            return new Coins(amount * multiplier);
        }
    }

    record SkillExperience(double amount) implements SeasonalReward {
        @Override
        public Text grant(SkyBlockPlayer player) {
            SkillCategories skill = SKILLS.get(ThreadLocalRandom.current().nextInt(SKILLS.size()));
            player.getSkills().increase(player, skill, amount);
            return Text.of("<3>+{} {} XP", StringUtility.commaify(amount), skill.toString());
        }

        @Override
        public SeasonalReward multiply(double multiplier) {
            return new SkillExperience(amount * multiplier);
        }
    }
}
