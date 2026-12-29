package net.swofty.type.skyblockgeneric.item.components;

import net.swofty.commons.text.Text;
import lombok.Getter;
import net.swofty.commons.StringUtility;
import net.swofty.dungeons.catacombs.CatacombsFloor;
import net.swofty.dungeons.catacombs.CatacombsMode;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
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

    public static boolean canUse(SkyBlockItem item, SkyBlockPlayer player) {
        return !item.hasComponent(ItemRequirementsComponent.class)
                || item.getComponent(ItemRequirementsComponent.class).canUse(player);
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
        private static final Pattern SLAYER = Pattern.compile("slayer_boss_type=(\\w+) level=(\\d+)");
        private static final Pattern KUUDRA = Pattern.compile("kuudra_tier=(\\w+)");

        /**
         * Slayer and Kuudra requirements are written as {@code PENDING} entries with a {@code slayer_boss_type=wolf level=3}
         * or {@code kuudra_tier=HOT} description. Hypixel calls the basic tier {@code NONE}.
         */
        public static Requirement parse(Type type, String category, int level, String description) {
            Matcher kuudra = KUUDRA.matcher(description);
            if (type == Type.PENDING && kuudra.matches()) {
                String tier = kuudra.group(1).equals("NONE") ? KuudraTier.BASIC.name() : kuudra.group(1);
                return new Requirement(Type.KUUDRA, tier, 0, description);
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
            if (type == Type.SLAYER) {
                SlayerType slayer = SlayerType.valueOf(category);
                SlayerDefinition definition = SlayerRegistry.get(slayer);
                return definition == null || !definition.enabled()
                        || SlayerService.slayerLevel(player, slayer) >= level;
            }
            if (type == Type.KUUDRA) return KuudraTier.valueOf(category).isCompletedBy(player);
            if (type == Type.DUNGEON_SKILL) return player.getDungeonData().catacombsLevel() >= level;
            if (type == Type.DUNGEON_TIER) {
                return player.getDungeonData().completions(CatacombsFloor.byNumber(level), dungeonMode()) > 0;
            }
            if (type != Type.SKILL) return true;
            try {
                SkillCategories skill = SkillCategories.valueOf(category);
                return player.getSkills().getCurrentLevel(skill) >= level;
            } catch (IllegalArgumentException ignored) {
                return true;
            }
        }

        private CatacombsMode dungeonMode() {
            return category.equals("MASTER_CATACOMBS") ? CatacombsMode.MASTER : CatacombsMode.NORMAL;
        }

        /** The line Hypixel shows on the item as long as the requirement is not met. */
        public Text lore() {
            return switch (type) {
                case SKILL -> Text.of("<4>❣ <c>Requires <a>{} Skill {}<c>.",
                        category.substring(0, 1) + category.substring(1).toLowerCase(), level);
                case SLAYER -> Text.of("<4>☠ <c>Requires <5>{} Slayer {}<c>.", SlayerType.valueOf(category).categoryName(), level);
                case HEART_OF_THE_MOUNTAIN -> Text.of("<4>❣ <c>Requires <5>Heart of the Mountain Tier {}<c>.", level);
                case DUNGEON_SKILL, DUNGEON_TIER, KUUDRA, PENDING -> Text.of("<4>❣ <c>Requires {}.", display());
            };
        }

        public String display() {
            return switch (type) {
                case SKILL -> category.substring(0, 1) + category.substring(1).toLowerCase() + " " + level;
                case DUNGEON_SKILL -> "Catacombs Skill " + level;
                case DUNGEON_TIER -> dungeonMode().displayName() + " Floor " + StringUtility.getAsRomanNumeral(level) + " Completion";
                case SLAYER -> SlayerType.valueOf(category).categoryName() + " Slayer " + level;
                case HEART_OF_THE_MOUNTAIN -> "Heart of the Mountain Tier " + level;
                case KUUDRA -> "Kuudra " + StringUtility.toNormalCase(category) + " Tier Completion";
                case PENDING -> description;
            };
        }
    }

    public enum Type {
        SKILL,
        DUNGEON_SKILL,
        DUNGEON_TIER,
        SLAYER,
        HEART_OF_THE_MOUNTAIN,
        KUUDRA,
        PENDING
    }
}
