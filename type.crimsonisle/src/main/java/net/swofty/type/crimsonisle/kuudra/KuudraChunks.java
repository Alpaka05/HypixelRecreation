package net.swofty.type.crimsonisle.kuudra;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.metadata.display.BlockDisplayMeta;
import net.minestom.server.entity.metadata.other.InteractionMeta;
import net.minestom.server.instance.block.Block;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;

import java.util.ArrayList;
import java.util.List;

/** Energized Chunks: a punch sends them flying, and they explode on Kuudra. */
@RequiredArgsConstructor
class KuudraChunks {
    private static final int SPAWN_TICKS = 15 * 20;
    private static final int LIMIT = 3;
    private static final double BLOCKS_PER_TICK = 1.2;

    private final KuudraRun run;
    @Getter
    private final List<Chunk> chunks = new ArrayList<>();
    private boolean explained;

    void tick() {
        if (run.getTick() % SPAWN_TICKS != 0 || run.getBody().isSubmerged() || chunks.size() >= LIMIT) return;
        double offset = run.random().nextInt(-20, 21);
        Chunk chunk = new Chunk(KuudraArena.CENTER.add(offset, 0, 24).withY(KuudraArena.platformTop(Math.hypot(offset, 24))));
        chunk.spawn(run);
        chunks.add(chunk);
        if (explained) return;
        explained = true;
        run.elle("Those <c>Energized Chunks<f> really pack a punch when they explode! Try hitting them <c>towards Kuudra<f>!");
    }

    void onPunch(KuudraMember member, Entity target) {
        Chunk chunk = chunks.stream().filter(candidate -> candidate.hitbox == target).findFirst().orElse(null);
        if (chunk == null) return;
        chunks.remove(chunk);
        chunk.remove();
        run.playSound("entity.generic.explode", 1.8F);
        new KuudraProjectile(EntityType.FIREBALL, member.getPlayer().getPosition().direction().mul(BLOCKS_PER_TICK), (position, _) -> {
            if (!run.getBody().covers(position)) return false;
            run.instance().sendGroupedPacket(new ParticlePacket(Particle.EXPLOSION, position, Vec.ZERO, 0, 1));
            run.onChunkExploded(member);
            return true;
        }).setInstance(run.instance(), chunk.position.add(0, 1, 0));
    }

    void remove() {
        chunks.forEach(Chunk::remove);
        chunks.clear();
    }

    static final class Chunk {
        @Getter
        private final Entity hitbox = new Entity(EntityType.INTERACTION);
        private final Entity display = new Entity(EntityType.BLOCK_DISPLAY);
        private final Pos position;

        private Chunk(Pos position) {
            this.position = position;
        }

        private void spawn(KuudraRun run) {
            hitbox.setNoGravity(true);
            hitbox.editEntityMeta(InteractionMeta.class, meta -> {
                meta.setWidth(1.5F);
                meta.setHeight(1.5F);
                meta.setResponse(true);
            });
            display.setNoGravity(true);
            display.editEntityMeta(BlockDisplayMeta.class, meta -> meta.setBlockState(Block.MAGMA_BLOCK));
            hitbox.setInstance(run.instance(), position);
            display.setInstance(run.instance(), position.sub(0.5, 0, 0.5));
        }

        private void remove() {
            hitbox.remove();
            display.remove();
        }
    }
}
