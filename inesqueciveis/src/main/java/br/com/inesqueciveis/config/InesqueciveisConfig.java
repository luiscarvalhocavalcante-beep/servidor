package br.com.inesqueciveis.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class InesqueciveisConfig {
    public static final ForgeConfigSpec SERVER_SPEC;
    public static final ForgeConfigSpec.BooleanValue ENABLED;
    public static final ForgeConfigSpec.BooleanValue RECORD_FIRST_VISIT;
    public static final ForgeConfigSpec.BooleanValue RECORD_DIMENSION_CHANGES;
    public static final ForgeConfigSpec.BooleanValue RECORD_PLAYER_DEATHS;
    public static final ForgeConfigSpec.BooleanValue RECORD_BOSS_DEFEATS;
    public static final ForgeConfigSpec.BooleanValue RECORD_ADVANCEMENTS;
    public static final ForgeConfigSpec.IntValue MAX_ENTRIES_PER_PLAYER;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("cronica");
        ENABLED = builder.comment("Ativa ou desativa todo o sistema de crônica.").define("enabled", true);
        RECORD_FIRST_VISIT = builder.comment("Registra a primeira entrada de cada jogador no mundo.").define("record_first_visit", true);
        RECORD_DIMENSION_CHANGES = builder.comment("Registra viagens entre dimensões.").define("record_dimension_changes", true);
        RECORD_PLAYER_DEATHS = builder.comment("Registra mortes de jogadores.").define("record_player_deaths", true);
        RECORD_BOSS_DEFEATS = builder.comment("Registra derrotas de chefes vanilla atribuídas diretamente a um jogador.").define("record_boss_defeats", true);
        RECORD_ADVANCEMENTS = builder.comment("Registra avanços visíveis, inclusive de outros mods.").define("record_advancements", true);
        MAX_ENTRIES_PER_PLAYER = builder.comment("Número máximo de lembranças por jogador.").defineInRange("max_entries_per_player", 128, 32, 512);
        builder.pop();
        SERVER_SPEC = builder.build();
    }

    private InesqueciveisConfig() { }
}
