package net.swofty.type.hub.gui.elizabeth.subguis;

import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.HypixelInventoryGUI;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.inventory.RefreshingGUI;
import net.swofty.type.generic.gui.inventory.item.GUIClickableItem;
import net.swofty.type.generic.gui.inventory.item.GUIItem;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.hub.gui.elizabeth.GUICityProjects;
import net.swofty.type.skyblockgeneric.community.project.CityProject;
import net.swofty.type.skyblockgeneric.community.project.CityProjectProgress;
import net.swofty.type.skyblockgeneric.community.project.CityProjects;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class GUICityProject extends HypixelInventoryGUI implements RefreshingGUI {
    private static final int FIRST_COMPONENT_SLOT = 19;

    private final CityProject project;

    public GUICityProject(CityProject project) {
        super("Project - {}", InventoryType.CHEST_6_ROW, project.name());
        this.project = project;
    }

    @Override
    public void onOpen(InventoryGUIOpenEvent e) {
        fill(ItemStacks.filler(Material.BLACK_STAINED_GLASS_PANE));
        set(new GUIItem(4) {
            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                List<Text> lore = new ArrayList<>(List.of(Text.of("<8>City Project"), Text.empty()));
                lore.addAll(progressLore((SkyBlockPlayer) p, project));
                return ItemStacks.of(project.icon(), Text.of("<a>{}", project.name()), lore);
            }
        });
        for (int index = 0; index < project.components().size(); index++) {
            set(component(FIRST_COMPONENT_SLOT + 2 * index, index));
            set(contribution(FIRST_COMPONENT_SLOT + 9 + 2 * index, index));
        }
        set(GUIClickableItem.getGoBackItem(48, new GUICityProjects()));
        set(GUIClickableItem.getCloseItem(49));
        set(new GUIItem(50) {
            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                return ItemStacks.item(Material.CHEST, Text.of("<a>Personal Bonus"), bonusLore((SkyBlockPlayer) p, project));
            }
        });
        updateItemStacks(getInventory(), getPlayer());
    }

    private GUIItem component(int slot, int index) {
        CityProject.Component component = project.components().get(index);
        return new GUIItem(slot) {
            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                Material icon = new SkyBlockItem(component.items().keySet().iterator().next()).getMaterial();
                return ItemStacks.item(icon, """
                        <a>{}
                        <8>Component #{}

                        <7>Global: <e>{:,}""", component.name(), index + 1,
                        CityProjects.getProgress(project).components().getOrDefault(index, 0L));
            }
        };
    }

    private GUIClickableItem contribution(int slot, int index) {
        CityProject.Component component = project.components().get(index);
        return new GUIClickableItem(slot) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                if (!CityProjects.contribute(player, project, index, System.currentTimeMillis())) return;
                player.playSuccessSound();
                updateItemStacks(getInventory(), player);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                long now = System.currentTimeMillis();
                CityProjectProgress.Stage stage = CityProjects.getProgress(project).stage(now);
                long cooldown = CityProjects.getCooldown(player, project, index, now);

                List<Text> lore = new ArrayList<>();
                lore.add(Text.of("<7>Adds <a>+1 <7>global contribution to this"));
                lore.add(Text.of("<7>project and earn <b>{:,} Fame<7>.", component.fame()));
                lore.add(Text.empty());
                addMementoCountdown(lore, player);
                lore.add(Text.of("<7>Cost"));
                component.items().forEach((item, amount) ->
                        lore.add(Text.of("<f>{} <8>x{:,}", item.getDisplayName(), amount)));
                if (component.bits() > 0) lore.add(Text.of("<b>{:,} Bits", component.bits()));
                lore.add(Text.empty());
                if (stage != CityProjectProgress.Stage.CONTRIBUTING) {
                    lore.add(stageText(stage));
                    return ItemStacks.item(Material.LIME_TERRACOTTA, Text.of("<a>Contribute this component!"), lore);
                }
                if (cooldown > 0) {
                    lore.add(Text.of("<7>Contribute again: <e>{}", remaining(cooldown)));
                    return ItemStacks.item(Material.LIME_TERRACOTTA, Text.of("<a>Component contributed!"), lore);
                }
                boolean affordable = CityProjects.canAfford(player, component);
                lore.add(Text.of(affordable ? "<e>Click to contribute!" : "<c>Cannot afford this!"));
                return ItemStacks.item(affordable ? Material.YELLOW_TERRACOTTA : Material.RED_TERRACOTTA,
                        Text.of("<a>Contribute this component!"), lore);
            }
        };
    }

    private void addMementoCountdown(List<Text> lore, SkyBlockPlayer player) {
        int contributions = CityProjects.getContributions(player, project);
        for (CityProject.Bonus bonus : project.bonuses()) {
            int missing = bonus.contributions() - contributions;
            if (bonus.memento() == null || missing <= 0) continue;
            lore.add(Text.of("<7>You will earn a special memento"));
            lore.add(Text.of("<7>after <a>{} <7>more contribution{}!", missing, missing == 1 ? "" : "s"));
            lore.add(Text.empty());
        }
    }

    /** Hypixel shows full minutes only, and the last one as soon. */
    private static String remaining(long millis) {
        long hours = TimeUnit.MILLISECONDS.toHours(millis);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(millis) % 60;
        if (hours == 0 && minutes == 0) return "Soon!";
        return hours == 0 ? minutes + "m" : hours + "h " + minutes + "m";
    }

    private static Text stageText(CityProjectProgress.Stage stage) {
        return Text.of(stage == CityProjectProgress.Stage.RELEASED ? "<a>Project is released!" : "<a>Project is being built!");
    }

    public static List<Text> progressLore(SkyBlockPlayer player, CityProject project) {
        CityProjectProgress progress = CityProjects.getProgress(project);
        List<Text> lore = new ArrayList<>();
        addDescription(lore, project);
        lore.addAll(bonusLore(player, project));
        lore.add(Text.empty());
        CityProjectProgress.Stage stage = progress.stage(System.currentTimeMillis());
        if (stage == CityProjectProgress.Stage.CONTRIBUTING) {
            lore.add(Text.of("<7>Contributions: <e>{:,}<6>/<e>{:,}", progress.contributions(), project.goal()));
        } else {
            lore.add(stageText(stage));
        }
        return lore;
    }

    static void addDescription(List<Text> lore, CityProject project) {
        if (project.description().isEmpty()) return;
        project.description().forEach(line -> lore.add(Text.of("<7>" + line)));
        lore.add(Text.empty());
    }

    static List<Text> bonusLore(SkyBlockPlayer player, CityProject project) {
        List<Text> lore = new ArrayList<>();
        lore.add(Text.of("<7>Your contributions: <b>{}", CityProjects.getContributions(player, project)));
        lore.add(Text.empty());
        lore.add(Text.of("<7>Bonuses:"));
        for (CityProject.Bonus bonus : project.bonuses()) {
            lore.add(Text.of("<7>▶ <b>{}<7>: {}", bonus.contributions(), bonus.display()));
        }
        return lore;
    }

    @Override
    public void refreshItems(HypixelPlayer player) {
    }

    @Override
    public int refreshRate() {
        return 20;
    }

    @Override
    public boolean allowHotkeying() {
        return false;
    }

    @Override
    public void onBottomClick(InventoryPreClickEvent e) {
        e.setCancelled(true);
    }
}
