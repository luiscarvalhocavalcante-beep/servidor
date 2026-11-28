package br.com.inesqueciveis.data;

import java.util.UUID;

public record MemoryEntry(UUID playerId, String playerName, long worldDay, String dimension,
                          int x, int y, int z, String type, String title, String detail) {
    public MemoryEntry {
        playerName = limit(playerName, 32);
        dimension = limit(dimension, 128);
        type = limit(type, 32);
        title = limit(title, 120);
        detail = limit(detail, 240);
    }

    private static String limit(String value, int maximum) {
        if (value == null) return "";
        String normalized = value.replace('\n', ' ').replace('\r', ' ').trim();
        return normalized.length() <= maximum ? normalized : normalized.substring(0, maximum - 1) + "…";
    }
}
