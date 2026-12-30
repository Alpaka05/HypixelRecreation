package net.swofty.type.skyblockgeneric.building;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.type.skyblockgeneric.garden.SkyBlockEditableWorldHandle;
import net.swofty.type.skyblockgeneric.garden.WorldBuildLimits;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.UUID;

final class BuildingTestPlayer extends SkyBlockPlayer {
    Instance world;
    boolean guest;
    boolean publicIsland;
    WorldBuildLimits limits = new WorldBuildLimits(-30, 30, -30, 30);

    BuildingTestPlayer(Instance world) {
        super(new GameProfile(UUID.randomUUID(), "Builder"), new PlayerConnection() {
            @Override
            public void sendPacket(SendablePacket packet) {
            }

            @Override
            public SocketAddress getRemoteAddress() {
                return new InetSocketAddress(0);
            }
        });
        this.world = world;
    }

    @Override
    public Instance getInstance() {
        return world;
    }

    @Override
    public Pos getPosition() {
        return new Pos(0, 40, 0);
    }

    @Override
    public boolean isGuest() {
        return guest;
    }

    @Override
    public SkyBlockEditableWorldHandle getEditableWorldHandle() {
        return publicIsland ? null : () -> limits;
    }

    @Override
    public void addAndUpdateItem(SkyBlockItem item) {
        getInventory().addItemStack(item.getItemStack());
    }
}
