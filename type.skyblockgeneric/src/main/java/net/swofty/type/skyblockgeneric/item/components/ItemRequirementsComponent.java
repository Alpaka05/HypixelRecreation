package net.swofty.type.skyblockgeneric.item.components;

import lombok.Getter;
import net.swofty.type.skyblockgeneric.crimson.KuudraProgress;
import net.swofty.type.skyblockgeneric.item.SkyBlockItemComponent;
import net.swofty.type.skyblockgeneric.item.set.KuudraTier;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.skilltree.HotmService;
import net.swofty.type.skyblockgeneric.slayer.SlayerDefinition;
import net.swofty.type.skyblockgeneric.slayer.SlayerRegistry;
import net.swofty.type.skyblockgeneric.slayer.SlayerService;
import net.swofty.type.skyblockgeneric.slayer.SlayerType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Getter
public class ItemRequirementsComponent extends SkyBlockItemComponent {
    private final List<Requirement> requirements;

    public ItemRequirementsComponent(List<Requirement> requirements) {
        this.requirements = List.copyOf(requirements);
    }

    public boolean canUse(SkyBlockPlayer player) {
        return requirements.stream().allMatch(requirement -> requirement.isMet(player));
    }

    public boolean ensureCanUse(SkyBlockPlayer player) {
        Requirement unmet = requirements.stream()
                .filter(requirement -> !requirement.isMet(player))
                .findFirst()
                .orElse(null);
        if (unmet == null) return true;
        player.sendMessage("<c>You do not meet this item's {} requirement!", unmet.display());
        return false;
    }

    public record Requirement(Type type, String category, int level, String description) {
        private static final Pattern KUUDRA = Pattern.compile("kuudra_tier=(\\w+)");
        private static final Pattern SLAYER = Pattern.compile("slayer_boss_type=(\\w+) level=(\\d+)");

        /**
         * Slayer and Kuudra requirements are written as {@code PENDING} entries with a {@code slayer_boss_type=wolf level=3}
         * or {@code kuudra_tier=HOT} description. The item API calls the Basic Tier {@code NONE}.
         */
        public static Requirement parse(Type type, String category, int level, String description) {
            Matcher kuudra = KUUDRA.matcher(description);
            if (type == Type.PENDING && kuudra.matches()) {
                KuudraTier tier = kuudra.group(1).equals("NONE") ? KuudraTier.BASIC : KuudraTier.valueOf(kuudra.group(1));
                return new Requirement(Type.KUUDRA_TIER, tier.name(), tier.number(), description);
            }
            Matcher slayer = SLAYER.matcher(description);
            if (type != Type.PENDING || !slayer.matches()) {
                return new Requirement(type, category, level, description);
            }
            return Arrays.stream(SlayerType.values())
                    .filter(value -> value.categoryName().equalsIgnoreCase(slayer.group(1)))
                    .findFirst()
                    .map(value -> new Requirement(Type.SLAYER, value.name(), Integer.parseInt(slayer.group(2)), description))
                    .orElseGet(() -> new Requirement(type, category, level, description));
        }

        public boolean isMet(SkyBlockPlayer player) {
            if (type == Type.HEART_OF_THE_MOUNTAIN) return HotmService.data(player).getTier() >= level;
            if (type == Type.KUUDRA_TIER) return KuudraProgress.hasCompleted(player, KuudraTier.valueOf(category));
            if (type == Type.SLAYER) {
                SlayerType slayer = SlayerType.valueOf(category);
                SlayerDefinition definition = SlayerRegistry.get(slayer);
                return definition == null || !definition.enabled()
                        || SlayerService.slayerLevel(player, slayer) >= level;
            }
            if (type != Type.SKILL) return true;
            try {
                SkillCategories skill = SkillCategories.valueOf(category);
                return player.getSkills().getCurrentLevel(skill) >= level;
            } catch (IllegalArgumentException ignored) {
                return true;
            }
        }

        public String display() {
            return switch (type) {
                case SKILL -> category.substring(0, 1) + category.substring(1).toLowerCase() + " " + level;
                case DUNGEON_SKILL -> category + " level " + level;
                case DUNGEON_TIER -> category + " floor " + level + " completion";
                case SLAYER -> SlayerType.valueOf(category).categoryName() + " Slayer " + level;
                case KUUDRA_TIER -> "Kuudra " + KuudraTier.valueOf(category).getDisplayName() + " Tier Completion";
                case HEART_OF_THE_MOUNTAIN -> "Heart of the Mountain Tier " + level;
                case PENDING -> description;
            };
        }
    }

    public enum Type {
        SKILL,
        DUNGEON_SKILL,
        DUNGEON_TIER,
        SLAYER,
        KUUDRA_TIER,
        HEART_OF_THE_MOUNTAIN,
        PENDING
    }
}
