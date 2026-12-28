package net.swofty.type.dungeon.redis;

import net.swofty.commons.protocol.RedisProtocol;
import net.swofty.commons.protocol.objects.game.InstantiateGamePushProtocol;
import net.swofty.commons.protocol.objects.game.InstantiateGamePushProtocol.Request;
import net.swofty.commons.protocol.objects.game.InstantiateGamePushProtocol.Response;
import net.swofty.commons.redis.RedisMessageContext;
import net.swofty.commons.redis.RedisMessageHandler;
import net.swofty.type.dungeon.run.CatacombsGame;
import net.swofty.type.dungeon.run.CatacombsGames;
import org.tinylog.Logger;

import java.util.concurrent.TimeUnit;

public class InstantiateDungeonHandler implements RedisMessageHandler<Request, Response> {
    private static final InstantiateGamePushProtocol PROTOCOL = new InstantiateGamePushProtocol();

    @Override
    public RedisProtocol<Request, Response> protocol() {
        return PROTOCOL;
    }

    @Override
    public Response handle(Request request, RedisMessageContext context) {
        try {
            CatacombsGame game = CatacombsGames.create(request.gameType());
            game.getReady().get(10, TimeUnit.SECONDS);
            return Response.success(game.getId().toString(), "generated", request.gameType());
        } catch (Exception exception) {
            Logger.error(exception, "Failed to create dungeon {}", request.gameType());
            return Response.failure("Failed to create the dungeon: " + exception.getMessage());
        }
    }
}
