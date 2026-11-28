package br.com.inesqueciveis.data;

import br.com.inesqueciveis.config.InesqueciveisConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** World-persistent, bounded memory ledger stored in the Overworld. */
public final class ChronicleSavedData extends SavedData {
    private static final String DATA_ID = "inesqueciveis_chronicle";
    private final Map<UUID, List<MemoryEntry>> entriesByPlayer = new HashMap<>();
    private final Set<UUID> firstVisits = new HashSet<>();

    public static ChronicleSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                ChronicleSavedData::load, ChronicleSavedData::new, DATA_ID);
    }

    public static ChronicleSavedData load(CompoundTag root) {
        ChronicleSavedData data = new ChronicleSavedData();
        ListTag visitTags = root.getList("first_visits", Tag.TAG_COMPOUND);
        for (int i = 0; i < visitTags.size(); i++) {
            CompoundTag visit = visitTags.getCompound(i);
            if (visit.hasUUID("player")) data.firstVisits.add(visit.getUUID("player"));
        }

        ListTag playerTags = root.getList("players", Tag.TAG_COMPOUND);
        for (int i = 0; i < playerTags.size(); i++) {
            CompoundTag playerTag = playerTags.getCompound(i);
            if (!playerTag.hasUUID("player")) continue;
            UUID playerId = playerTag.getUUID("player");
            ListTag memoryTags = playerTag.getList("memories", Tag.TAG_COMPOUND);
            List<MemoryEntry> memories = new ArrayList<>();
            for (int j = 0; j < memoryTags.size(); j++) {
                CompoundTag memory = memoryTags.getCompound(j);
                memories.add(new MemoryEntry(playerId, memory.getString("player_name"), memory.getLong("day"),
                        memory.getString("dimension"), memory.getInt("x"), memory.getInt("y"), memory.getInt("z"),
                        memory.getString("type"), memory.getString("title"), memory.getString("detail")));
            }
            data.entriesByPlayer.put(playerId, memories);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag root) {
        ListTag visitTags = new ListTag();
        for (UUID playerId : firstVisits) {
            CompoundTag visit = new CompoundTag();
            visit.putUUID("player", playerId);
            visitTags.add(visit);
        }
        root.put("first_visits", visitTags);

        ListTag playerTags = new ListTag();
        for (Map.Entry<UUID, List<MemoryEntry>> playerEntry : entriesByPlayer.entrySet()) {
            CompoundTag playerTag = new CompoundTag();
            playerTag.putUUID("player", playerEntry.getKey());
            ListTag memoryTags = new ListTag();
            for (MemoryEntry entry : playerEntry.getValue()) {
                CompoundTag memory = new CompoundTag();
                memory.putString("player_name", entry.playerName());
                memory.putLong("day", entry.worldDay());
                memory.putString("dimension", entry.dimension());
                memory.putInt("x", entry.x());
                memory.putInt("y", entry.y());
                memory.putInt("z", entry.z());
                memory.putString("type", entry.type());
                memory.putString("title", entry.title());
                memory.putString("detail", entry.detail());
                memoryTags.add(memory);
            }
            playerTag.put("memories", memoryTags);
            playerTags.add(playerTag);
        }
        root.put("players", playerTags);
        root.putInt("schema", 1);
        return root;
    }

    public void recordFirstVisit(ServerPlayer player) {
        if (!InesqueciveisConfig.ENABLED.get() || !InesqueciveisConfig.RECORD_FIRST_VISIT.get()) return;
        if (!firstVisits.add(player.getUUID())) return;
        record(player, "first_visit", "A primeira página", "Sua jornada neste mundo começou.");
    }

    public void record(ServerPlayer player, String type, String title, String detail) {
        if (!InesqueciveisConfig.ENABLED.get()) return;
        long day = Math.max(0L, player.getServer().overworld().getDayTime() / 24000L);
        MemoryEntry entry = new MemoryEntry(player.getUUID(), player.getGameProfile().getName(), day,
                player.serverLevel().dimension().location().toString(), player.getBlockX(), player.getBlockY(),
                player.getBlockZ(), type, title, detail);
        List<MemoryEntry> memories = entriesByPlayer.computeIfAbsent(player.getUUID(), ignored -> new ArrayList<>());
        memories.add(entry);
        int maximum = InesqueciveisConfig.MAX_ENTRIES_PER_PLAYER.get();
        while (memories.size() > maximum) memories.remove(0);
        setDirty();
    }

    public List<MemoryEntry> getNewestFirst(UUID playerId) {
        List<MemoryEntry> copy = new ArrayList<>(entriesByPlayer.getOrDefault(playerId, List.of()));
        Collections.reverse(copy);
        return copy;
    }
}
