package net.swofty.type.skyblockgeneric.slayer;

import java.util.List;
import net.minestom.server.entity.EntityType;
import net.minestom.server.item.Material;
import net.swofty.commons.text.Text;

public enum SlayerType {
    REVENANT_HORROR("Zombie", "Zombies", "Revenant Horror", "<c>", EntityType.ZOMBIE, Material.ROTTEN_FLESH,
        "Abhorrent Zombie stuck", "between life and death for", "an eternity."),
    TARANTULA_BROODFATHER("Spider", "Spiders", "Tarantula Broodfather", "<5>", EntityType.SPIDER, Material.COBWEB,
        "Monstrous Spider who poisons", "and devours its victims."),
    SVEN_PACKMASTER("Wolf", "Wolves", "Sven Packmaster", "<f>", EntityType.WOLF, Material.MUTTON,
        "Rabid Wolf genetically", "modified by a famous mad", "scientist. Eats bones and", "flesh."),
    VOIDGLOOM_SERAPH("Enderman", "Endermen", "Voidgloom Seraph", "<5>", EntityType.ENDERMAN, Material.ENDER_PEARL,
        "If Necron is the right-hand", "of the Wither King, this", "dark demigod is the", "left-hand."),
    RIFTSTALKER_BLOODFIEND("Vampire", "Vampires", "Riftstalker Bloodfiend", "<4>", EntityType.ZOMBIE, Material.REDSTONE,
        "A half-vampire, half-thrall,", "immortal golem creation", "representing the multiverse", "coven in combat."),
    INFERNO_DEMONLORD("Blaze", "Blazes", "Inferno Demonlord", "<6>", EntityType.BLAZE, Material.BLAZE_POWDER,
        "Even demons fear this", "incarnation of pure evil,", "constantly feeding on its", "burning desire for", "destruction.");

    private final String categoryName;
    private final String pluralMobName;
    private final String displayName;
    private final String colourTag;
    private final EntityType entityType;
    private final Material menuMaterial;
    private final List<String> description;

    SlayerType(String categoryName, String pluralMobName, String displayName, String colourTag, EntityType entityType, Material menuMaterial, String... description) {
        this.categoryName = categoryName;
        this.pluralMobName = pluralMobName;
        this.displayName = displayName;
        this.colourTag = colourTag;
        this.entityType = entityType;
        this.menuMaterial = menuMaterial;
        this.description = List.of(description);
    }

    public String categoryName() {
        return categoryName;
    }

    /** The mobs a quest asks for, as Hypixel writes them: "Slay 2,400 Combat XP worth of Blazes." */
    public String pluralMobName() {
        return pluralMobName;
    }

    public String displayName() {
        return displayName;
    }

    public Text coloredName() {
        return Text.of(colourTag + "{}", displayName);
    }

    public EntityType entityType() {
        return entityType;
    }

    /** Maddox's words about the boss, line by line. */
    public List<String> description() {
        return description;
    }

    public Material menuMaterial() {
        return menuMaterial;
    }
}
