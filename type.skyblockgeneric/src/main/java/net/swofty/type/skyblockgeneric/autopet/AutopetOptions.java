package net.swofty.type.skyblockgeneric.autopet;

import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.ServerType;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.dungeons.catacombs.CatacombsFloor;
import net.swofty.dungeons.catacombs.classes.DungeonClassType;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.inventory.item.GUIMaterial;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryFamily;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryRegistry;
import net.swofty.type.skyblockgeneric.calendar.CalendarEvent;
import net.swofty.type.skyblockgeneric.calendar.SkyBlockCalendar;
import net.swofty.type.skyblockgeneric.collection.CollectionCategories;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.PetComponent;
import net.swofty.type.skyblockgeneric.item.updater.NonPlayerItemUpdater;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.slayer.SlayerType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.wardrobe.WardrobeService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

/** What the triggers and exceptions of a rule can be narrowed down to. */
public enum AutopetOptions {
    SKILL("Choose a skill") {
        @Override
        public List<Option> list(SkyBlockPlayer player) {
            return Arrays.stream(SkillCategories.values()).map(skill -> new Option(skill.name(), skill.toString(),
                    new GUIMaterial(skill.asCategory().getDisplayIcon()))).toList();
        }
    },
    ISLAND("Choose an island") {
        @Override
        public List<Option> list(SkyBlockPlayer player) {
            return Arrays.stream(ServerType.values()).filter(ServerType::isSkyBlock).map(island -> new Option(island.name(),
                    StringUtility.toNormalCase(island.skyblockName()), new GUIMaterial(Material.GRASS_BLOCK))).toList();
        }
    },
    COLLECTION("Choose a collection") {
        @Override
        public List<Option> list(SkyBlockPlayer player) {
            return CollectionCategories.getCategories().stream()
                    .flatMap(category -> Arrays.stream(category.getCollections()))
                    .map(collection -> Option.item(collection.type(), collection.type().getDisplayName())).toList();
        }
    },
    MOB("Choose a mob") {
        @Override
        public List<Option> list(SkyBlockPlayer player) {
            List<Option> mobs = new ArrayList<>();
            mobs.add(new Option(SEA_CREATURE, "Sea Creature", new GUIMaterial(Material.FISHING_ROD)));
            mobs.add(new Option(MYTHOLOGICAL_MOB, "Mythological Mob", new GUIMaterial(Material.GOLDEN_SHOVEL)));
            for (BestiaryFamily family : BestiaryRegistry.families()) {
                mobs.add(new Option(family.id(), family.name(), family.icon()));
            }
            return mobs;
        }
    },
    DUNGEON_CLASS("Choose a class") {
        @Override
        public List<Option> list(SkyBlockPlayer player) {
            return Arrays.stream(DungeonClassType.values()).map(type -> new Option(type.name(), type.displayName(),
                    new GUIMaterial(Material.IRON_SWORD))).toList();
        }
    },
    CATACOMBS_FLOOR("Choose a floor") {
        @Override
        public List<Option> list(SkyBlockPlayer player) {
            return Arrays.stream(CatacombsFloor.values()).map(floor -> new Option(floor.name(), floor.displayName(),
                    new GUIMaterial(Material.WITHER_SKELETON_SKULL))).toList();
        }
    },
    EVENT("Choose an event") {
        @Override
        public List<Option> list(SkyBlockPlayer player) {
            return CalendarEvent.getAllEvents().stream().map(event -> new Option(event.id(),
                    event.getDisplayName(SkyBlockCalendar.getYear()).plain(),
                    new GUIMaterial(event.representation().material()))).toList();
        }
    },
    WARDROBE_SLOT("Choose a wardrobe slot") {
        @Override
        public List<Option> list(SkyBlockPlayer player) {
            return IntStream.rangeClosed(1, WardrobeService.SLOTS).mapToObj(slot -> new Option(String.valueOf(slot),
                    String.valueOf(slot), new GUIMaterial(Material.LEATHER_CHESTPLATE))).toList();
        }
    },
    BOSS("Choose a boss") {
        @Override
        public List<Option> list(SkyBlockPlayer player) {
            List<Option> bosses = new ArrayList<>();
            bosses.add(new Option(ANY_BOSS, "Any Boss", new GUIMaterial(Material.NETHER_STAR)));
            bosses.add(new Option(ANY_DRAGON, "Any Dragon", new GUIMaterial(Material.DRAGON_HEAD)));
            bosses.add(new Option(ANY_SLAYER_BOSS, "Any Slayer Boss", new GUIMaterial(Material.ROTTEN_FLESH)));
            bosses.add(new Option(ANY_DUNGEON_BOSS, "Any Dungeon Boss", new GUIMaterial(Material.WITHER_SKELETON_SKULL)));
            for (String dragon : List.of("PROTECTOR", "OLD", "WISE", "UNSTABLE", "YOUNG", "STRONG", "SUPERIOR")) {
                bosses.add(new Option(dragon(dragon), StringUtility.toNormalCase(dragon) + " Dragon",
                        new GUIMaterial(Material.DRAGON_HEAD)));
            }
            bosses.add(new Option(ARACHNE, "Arachne", new GUIMaterial(Material.SPIDER_EYE)));
            for (SlayerType slayer : SlayerType.values()) {
                bosses.add(new Option(slayer.name(), slayer.displayName(), new GUIMaterial(slayer.menuMaterial())));
            }
            for (CatacombsFloor floor : List.of(CatacombsFloor.FLOOR_ONE, CatacombsFloor.FLOOR_TWO)) {
                bosses.add(new Option(dungeonBoss(floor), floor.bossName(), new GUIMaterial(Material.WITHER_SKELETON_SKULL)));
            }
            return bosses;
        }
    },
    PET("Choose a pet") {
        @Override
        public List<Option> list(SkyBlockPlayer player) {
            return player.getPetData().getPetsMap().keySet().stream()
                    .map(pet -> new Option(pet.getAttributeHandler().getPotentialType().name(),
                            pet.getComponent(PetComponent.class).getPetName(), () -> new NonPlayerItemUpdater(pet).getUpdatedItem()))
                    .sorted((first, second) -> first.name().compareTo(second.name())).toList();
        }

        @Override
        public String nameOf(SkyBlockPlayer player, String id) {
            return new SkyBlockItem(ItemType.valueOf(id)).getComponent(PetComponent.class).getPetName();
        }
    };

    public static final String SEA_CREATURE = "SEA_CREATURE";
    public static final String MYTHOLOGICAL_MOB = "MYTHOLOGICAL_MOB";
    public static final String ANY_BOSS = "ANY_BOSS";
    public static final String ANY_DRAGON = "ANY_DRAGON";
    public static final String ANY_SLAYER_BOSS = "ANY_SLAYER_BOSS";
    public static final String ANY_DUNGEON_BOSS = "ANY_DUNGEON_BOSS";
    public static final String ARACHNE = "ARACHNE";

    private final String title;

    AutopetOptions(String title) {
        this.title = title;
    }

    public abstract List<Option> list(SkyBlockPlayer player);

    public String nameOf(SkyBlockPlayer player, String id) {
        return list(player).stream().filter(option -> option.id().equals(id)).map(Option::name).findFirst()
                .orElseGet(() -> StringUtility.toNormalCase(id));
    }

    public String title() {
        return title;
    }

    public static String dragon(String variant) {
        return variant + "_DRAGON";
    }

    public static String dungeonBoss(CatacombsFloor floor) {
        return "BOSS_OF_" + floor.name();
    }

    public record Option(String id, String name, Icon icon) {
        Option(String id, String name, GUIMaterial material) {
            this(id, name, () -> ItemStacks.of(material, Text.of("<a>{}", name), List.of()));
        }

        static Option item(ItemType type, String name) {
            return new Option(type.name(), name, () -> ItemStacks.text(
                    new NonPlayerItemUpdater(new SkyBlockItem(type)).getUpdatedItem(), Text.of("<a>{}", name), List.of()));
        }
    }

    @FunctionalInterface
    public interface Icon {
        ItemStack.Builder render();
    }
}
