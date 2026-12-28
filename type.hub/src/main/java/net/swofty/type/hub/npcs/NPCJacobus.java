package net.swofty.type.hub.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.generic.entity.npc.configuration.HumanConfiguration;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.hub.gui.GUIJacobus;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class NPCJacobus extends HypixelNPC {
    private static final List<String> QUOTES = List.of(
            "Empty pockets never held anyone back. Only empty heads and empty hearts can do that.",
            "Wealth consists not in having great possessions, but in having few wants.",
            "Coins isn't everything, but everything needs coins.",
            "An investment in knowledge pays the best interest.",
            "The real measure of your wealth is how much you'd be worth if you lost all your coins.",
            "It's not the Steve who has too little, but the Steve who craves more, who is poor.",
            "You must gain control over your coins or the lack of it will forever control you.",
            "If you live for having it all, what you have is never enough.",
            "Coins don't buy happiness, but it helps.");

    public NPCJacobus() {
        super(new HumanConfiguration() {
            @Override
            public String[] holograms(HypixelPlayer player) {
                return new String[]{"Jacobus", "<e><l>CLICK"};
            }

            @Override
            public String signature(HypixelPlayer player) {
                return "UyawAzr+K7HV66yViJLuJXuCAUBBnoxEtlfszgLIe1waFxfCL/YBnQsdXSKIaM7W5QTu+nD9H6Mp0C3bCWsC4zDcWXEq+UW38AT15llzr8Y9e48DJ+LtNXGWdkgK3k2FsbCMziz6+KH/3JmA2Ux3UcqLXCNdD47/T+SORJSW8cQIvxTvUrH1dOoVcJVPB2H30i8GC22xdYgffX2X79hlUIermyCg+y02asJWW1iwt2aTmBYQecyS1yyLvLpS1IUmGWOR+4E8gqm8Q7C/gUAk+H174mTkCobVvZYmu1OnJql4hvm0FaTgUKlR/yIyTWitF6hjl94s8//ETmtTqy4gig8SeHBrNWmZ/4CLyg/2Qmqyy24JtJpCmi4bVacZFkIMVaF06kUbLQZy+Y0Ybnc4iqFklf4nBW7BFCJc0BrA2e4pmK5bOO6DScw8PWzLh0bYbibbhezk4G+SwVNHK9hEtpXsHz4LCSSaRF8HVX3uKJS5kBki0MQYoWASPWY24GgPUikVXd/hYOhArEQfWcGt7C9m6irrDRjzJq6GPco1AOWDpT1uj4kHYhF5enA49Dilqs9hVfsFuh3XvyC0U73FAjm1pTI6iSagd+lnGbzISofgXn4YTtl9EHDtX8JTZuFMGL/tfd2UAqHOxFxY+godkXii+MlramNilHXCGr+zyx0=";
            }

            @Override
            public String texture(HypixelPlayer player) {
                return "ewogICJ0aW1lc3RhbXAiIDogMTYyNTg2MjUzNTA5OSwKICAicHJvZmlsZUlkIiA6ICIyYzEwNjRmY2Q5MTc0MjgyODRlM2JmN2ZhYTdlM2UxYSIsCiAgInByb2ZpbGVOYW1lIiA6ICJOYWVtZSIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS81YjFhNjg0ZTI3NGY2MWJkMjUwZDhkZGNlNTcxYzgxNjY2YzMwNTZjY2YyZjNkZjVkMGEzZDYwMjc0YmQzZThjIgogICAgfQogIH0KfQ==";
            }

            @Override
            public Pos position(HypixelPlayer player) {
                return new Pos(-49.5, 70, -60.5, 90, 0);
            }

            @Override
            public boolean looking(HypixelPlayer player) {
                return true;
            }
        });
    }

    @Override
    public void onClick(NPCInteractEvent e) {
        sendNPCMessage(e.player(), QUOTES.get(ThreadLocalRandom.current().nextInt(QUOTES.size())));
        e.player().openView(new GUIJacobus());
    }
}
