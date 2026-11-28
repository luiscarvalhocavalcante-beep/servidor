package br.com.inesqueciveis.command;

import br.com.inesqueciveis.Inesqueciveis;
import br.com.inesqueciveis.data.ChronicleSavedData;
import br.com.inesqueciveis.data.MemoryEntry;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = Inesqueciveis.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ChronicleCommands {
    private static final int PAGE_SIZE = 6;
    private ChronicleCommands() { }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("inesqueciveis")
                .then(Commands.literal("diario")
                        .executes(context -> showDiary(context.getSource(), 1))
                        .then(Commands.argument("pagina", IntegerArgumentType.integer(1))
                                .executes(context -> showDiary(context.getSource(), IntegerArgumentType.getInteger(context, "pagina")))))
                .then(Commands.literal("ultimo").executes(context -> showLatest(context.getSource())))
                .then(Commands.literal("marcar")
                        .then(Commands.argument("texto", StringArgumentType.greedyString())
                                .executes(context -> addPersonalMemory(context.getSource(), StringArgumentType.getString(context, "texto")))))
                .then(Commands.literal("ajuda").executes(context -> showHelp(context.getSource()))));
    }

    private static int showDiary(CommandSourceStack source, int page) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        List<MemoryEntry> entries = ChronicleSavedData.get(source.getServer()).getNewestFirst(player.getUUID());
        if (entries.isEmpty()) {
            source.sendSuccess(() -> Component.literal("Ainda não há lembranças registradas. Use /inesqueciveis marcar <texto> para guardar uma."), false);
            return 0;
        }
        int pageCount = Math.max(1, (entries.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        if (page > pageCount) {
            source.sendFailure(Component.literal("Essa página não existe. O diário tem " + pageCount + " página(s)."));
            return 0;
        }
        source.sendSuccess(() -> Component.literal("✦ Diário de " + player.getGameProfile().getName() + " — página " + page + "/" + pageCount)
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), false);
        int start = (page - 1) * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, entries.size());
        for (int i = start; i < end; i++) {
            MemoryEntry entry = entries.get(i);
            String header = "Dia " + (entry.worldDay() + 1) + " · " + entry.title();
            String context = entry.dimension() + " · " + entry.x() + ", " + entry.y() + ", " + entry.z();
            source.sendSuccess(() -> Component.literal("• " + header).withStyle(ChatFormatting.AQUA), false);
            if (!entry.detail().isBlank()) source.sendSuccess(() -> Component.literal("  " + entry.detail()).withStyle(ChatFormatting.GRAY), false);
            source.sendSuccess(() -> Component.literal("  " + context).withStyle(ChatFormatting.DARK_GRAY), false);
        }
        source.sendSuccess(() -> Component.literal("Use /inesqueciveis diario " + (page < pageCount ? page + 1 : 1)
                + " para " + (page < pageCount ? "avançar" : "voltar ao início") + ".").withStyle(ChatFormatting.YELLOW), false);
        return end - start;
    }

    private static int showLatest(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        List<MemoryEntry> entries = ChronicleSavedData.get(source.getServer()).getNewestFirst(player.getUUID());
        if (entries.isEmpty()) {
            source.sendSuccess(() -> Component.literal("Você ainda não tem lembranças registradas."), false);
            return 0;
        }
        MemoryEntry latest = entries.get(0);
        source.sendSuccess(() -> Component.literal("Sua lembrança mais recente: " + latest.title()).withStyle(ChatFormatting.GOLD), false);
        source.sendSuccess(() -> Component.literal(latest.detail()).withStyle(ChatFormatting.GRAY), false);
        return 1;
    }

    private static int addPersonalMemory(CommandSourceStack source, String text) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        String memory = text == null ? "" : text.trim();
        if (memory.isBlank()) {
            source.sendFailure(Component.literal("Escreva algo depois do comando."));
            return 0;
        }
        if (memory.length() > 160) {
            source.sendFailure(Component.literal("A lembrança deve ter até 160 caracteres."));
            return 0;
        }
        ChronicleSavedData.get(source.getServer()).record(player, "personal", "Lembrança pessoal", memory);
        source.sendSuccess(() -> Component.literal("Lembrança guardada no diário deste mundo.").withStyle(ChatFormatting.GREEN), false);
        return 1;
    }

    private static int showHelp(CommandSourceStack source) {
        source.sendSuccess(() -> Component.literal("Inesquecíveis — comandos").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), false);
        source.sendSuccess(() -> Component.literal("/inesqueciveis diario [pagina] — abre suas lembranças."), false);
        source.sendSuccess(() -> Component.literal("/inesqueciveis ultimo — mostra a lembrança mais recente."), false);
        source.sendSuccess(() -> Component.literal("/inesqueciveis marcar <texto> — registra uma lembrança sua."), false);
        return 1;
    }
}
