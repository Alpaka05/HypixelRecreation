package net.swofty.type.crimsonisle.dojo;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.NotNull;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class DojoTestPlayer extends SkyBlockPlayer {
    private final Instance instance;
    private Pos position = Pos.ZERO;

    public DojoTestPlayer(Instance instance) {
        super(new GameProfile(UUID.randomUUID(), "DojoTest"), new PlayerConnection() {
            @Override
            public void sendPacket(@NotNull SendablePacket packet) {
            }

            @Override
            public @NotNull SocketAddress getRemoteAddress() {
                return new InetSocketAddress(0);
            }
        });
        this.instance = instance;
    }

    public void moveTo(Pos position) {
        this.position = position;
    }

    @Override
    public @NotNull Pos getPosition() {
        return position == null ? Pos.ZERO : position;
    }

    @Override
    public Instance getInstance() {
        return instance;
    }

    @Override
    public @NotNull CompletableFuture<Void> teleport(@NotNull Pos position, @NotNull Vec velocity, long[] chunks,
                                                     int flags, boolean shouldConfirm) {
        moveTo(position);
        return CompletableFuture.completedFuture(null);
    }
}
