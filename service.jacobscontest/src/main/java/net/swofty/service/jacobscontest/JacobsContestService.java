package net.swofty.service.jacobscontest;

import net.swofty.commons.ServiceType;
import net.swofty.commons.config.ConfigProvider;
import net.swofty.commons.redis.RedisMessageHandler;
import net.swofty.service.generic.SkyBlockService;

import java.util.List;

public class JacobsContestService implements SkyBlockService {
    static void main(String[] args) {
        ContestScoreDatabase.connect(ConfigProvider.settings().getMongodb());
        SkyBlockService.init(new JacobsContestService());
    }

    @Override
    public ServiceType getType() {
        return ServiceType.JACOBS_CONTEST;
    }

    @Override
    public List<RedisMessageHandler> getEndpoints() {
        return loopThroughPackage("net.swofty.service.jacobscontest.endpoints", RedisMessageHandler.class).toList();
    }
}
