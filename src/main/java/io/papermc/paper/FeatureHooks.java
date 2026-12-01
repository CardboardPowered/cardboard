
package io.papermc.paper;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.Strategy;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.cardboardpowered.bridge.server.level.ServerLevelBridge;
import org.cardboardpowered.bridge.world.level.LevelBridge;

public class FeatureHooks {


    public static void setPlayerChunkUnloadDelay(final long ticks) {
    }

    public static LevelChunkSection createSection(final PalettedContainerFactory palettedContainerFactory, final Level level, final ChunkPos chunkPos, final int chunkSection) {
        return new LevelChunkSection(palettedContainerFactory);
    }

    public static void sendChunkRefreshPackets(final List<ServerPlayer> playersInRange, final LevelChunk chunk) {
        final ClientboundLevelChunkWithLightPacket refreshPacket = new ClientboundLevelChunkWithLightPacket(chunk, chunk.getLevel().getLightEngine(), null, null);
        for (final ServerPlayer player : playersInRange) {
            if (player.connection == null) continue;

            player.connection.send(refreshPacket);
        }
    }

    public static PalettedContainer<BlockState> emptyPalettedBlockContainer() {
        return new PalettedContainer<>(Blocks.AIR.defaultBlockState(), Strategy.createForBlockStates(Block.BLOCK_STATE_REGISTRY));
    }

    public static Set<Long> getSentChunkKeys(final ServerPlayer player) {
        final LongSet keys = new LongOpenHashSet();
        player.getChunkTrackingView().forEach(pos -> keys.add(pos.pack()));
        return LongSets.unmodifiable(keys);
    }

    public static Set<Chunk> getSentChunks(final ServerPlayer player) {
        final ObjectSet<Chunk> chunks = new ObjectOpenHashSet<>();
        final World world = ((LevelBridge) player.level()).cardboard$getWorld();
        player.getChunkTrackingView().forEach(pos -> {
            final org.bukkit.Chunk chunk = world.getChunkAt(pos.pack());
            chunks.add(chunk);
        });
        return ObjectSets.unmodifiable(chunks);
    }

    public static boolean isChunkSent(final ServerPlayer player, final long chunkKey) {
        return player.getChunkTrackingView().contains(ChunkPos.unpack(chunkKey));
    }


    public static void dumpAllChunkLoadInfo(net.minecraft.server.MinecraftServer server, boolean isLongTimeout) {
    }

    private static void dumpEntity(final Entity entity) {
    }

    public static void setSendViewDistance(net.minecraft.server.level.ServerLevel level, int distance) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public static void tickEntityManager(net.minecraft.server.level.ServerLevel level) {
        level.entityManager.tick();
    }


    public static java.util.concurrent.Executor getWorldgenExecutor() {
        return net.minecraft.util.Util.backgroundExecutor();
    }

    public static void setViewDistance(ServerPlayer player, int distance) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public static void setSimulationDistance(ServerPlayer player, int distance) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public static void setSendViewDistance(ServerPlayer player, int distance) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public static io.papermc.paper.world.chunk.ChunkGenerationState getChunkGenerationState(final net.minecraft.server.level.ServerLevel level, final int chunkX, final int chunkZ) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public static java.util.concurrent.CompletableFuture<io.papermc.paper.world.chunk.ChunkGenerationState> getChunkGenerationStateAsync(final net.minecraft.server.level.ServerLevel level, final int chunkX, final int chunkZ) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public static void flushAsyncAppenders() {
    }

}
