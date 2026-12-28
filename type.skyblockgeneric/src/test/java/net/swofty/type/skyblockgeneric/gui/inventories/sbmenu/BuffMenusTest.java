package net.swofty.type.skyblockgeneric.gui.inventories.sbmenu;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.minestom.server.component.DataComponents;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.ServerType;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.HypixelTypeLoader;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.View;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.deployable.DeployAbility;
import net.swofty.type.skyblockgeneric.deployable.Deployable;
import net.swofty.type.skyblockgeneric.potion.ActiveEffect;
import net.swofty.type.skyblockgeneric.potion.ActiveEffectService;
import net.swofty.type.skyblockgeneric.potion.Brew;
import net.swofty.type.skyblockgeneric.potion.BuffTestWorld;
import net.swofty.type.skyblockgeneric.potion.Mixin;
import net.swofty.type.skyblockgeneric.potion.PotionEffectType;
import net.swofty.type.skyblockgeneric.community.BoosterCookies;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BuffMenusTest {
    private HypixelTypeLoader originalTypeLoader;
    private BuffTestWorld.TestPlayer player;

    @BeforeAll
    static void initialize() throws Exception {
        BuffTestWorld.initialize();
    }

    @BeforeEach
    void join() {
        originalTypeLoader = BuffTestWorld.enter(ServerType.SKYBLOCK_HUB);
        player = BuffTestWorld.player(BuffTestWorld.instance(), new Pos(0, 40, 0));
    }

    @AfterEach
    void leave() {
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
        HypixelConst.setTypeLoader(originalTypeLoader);
    }

    @Test
    void theEffectsMenuListsGodPotionMixinsAndTheirTime() {
        ActiveEffectService.stored(player).addGodPotion(12 * 3_600_000L);
        ActiveEffectService.stored(player).addMixin(Mixin.SPIDER_EGG, 3_600_000L);
        GUIActiveEffects menu = new GUIActiveEffects(false);
        String text = render(menu, menu.initialState())
                + render(menu, menu.initialState().withFilter(GUIActiveEffects.Filter.MIXINS));
        assertTrue(text.contains("Absorption VIII") && text.contains("Remaining: 12:00:00"), text);
        assertTrue(text.contains("Spider Egg Mixin"), text);
        assertTrue(text.contains("Currently Active: 33"), text);

        String mixins = render(menu, menu.initialState().withFilter(GUIActiveEffects.Filter.MIXINS));
        assertFalse(mixins.contains("Absorption VIII"), mixins);
    }

    @Test
    void theCookieMenuKnowsWhetherTheBuffIsActive() {
        assertTrue(render(new GUIBoosterCookie(), new DefaultState()).contains("Requires Cookie Buff!"));
        BoosterCookies.consume(player, System.currentTimeMillis() + 60_000);
        String text = render(new GUIBoosterCookie(), new DefaultState());
        assertTrue(text.contains("Bits Available: 4,800") && text.contains("Duration: 4d 0h"), text);
        assertTrue(text.contains("Click to check it out!"), text);
    }

    @Test
    void everyEffectAndDeployableDescribesItself() {
        for (PotionEffectType type : PotionEffectType.values()) {
            for (int level = 1; level <= type.getMaxLevel(); level++) {
                assertClean(new ActiveEffect(type, level).description());
            }
        }
        for (Deployable deployable : Deployable.values()) {
            assertClean(new DeployAbility(deployable).getDescription().apply(player, null));
        }
        assertEquals("Increases Strength by 78.8.", Text.parseLenient(new ActiveEffect(PotionEffectType.STRENGTH, 8,
                Brew.KNOCKOFF_COLA).description()).plain());
    }

    private static void assertClean(String markup) {
        String plain = Text.parseLenient(markup).plain();
        assertFalse(plain.isBlank() || plain.contains("<") || plain.contains("%s"), plain);
    }

    private <S> String render(View<S> menu, S state) {
        ViewContext context = new ViewContext(player, null, null);
        ViewLayout<S> layout = new ViewLayout<>(menu.configuration().getInventoryType());
        menu.layout(layout, state, context);
        List<String> lines = new ArrayList<>();
        layout.components().values().forEach(component -> {
            ItemStack item = component.render().apply(state, context).build();
            for (Component line : lore(item)) lines.add(PlainTextComponentSerializer.plainText().serialize(line));
        });
        String text = String.join("\n", lines);
        assertFalse(text.contains("{}") || text.contains("{:"), Arrays.toString(lines.toArray()));
        return text;
    }

    private static List<Component> lore(ItemStack item) {
        List<Component> lines = new ArrayList<>();
        if (item.get(DataComponents.CUSTOM_NAME) != null) lines.add(item.get(DataComponents.CUSTOM_NAME));
        if (item.get(DataComponents.LORE) != null) lines.addAll(item.get(DataComponents.LORE));
        return lines;
    }
}
