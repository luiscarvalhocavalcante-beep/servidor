package br.com.inesqueciveis.event;

import br.com.inesqueciveis.Inesqueciveis;
import br.com.inesqueciveis.config.InesqueciveisConfig;
import br.com.inesqueciveis.data.ChronicleSavedData;
import net.minecraft.advancements.Advancement;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.AdvancementEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Inesqueciveis.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ChronicleEvents {
    private ChronicleEvents() { }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ChronicleSavedData.get(player.getServer()).recordFirstVisit(player);
        }
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!InesqueciveisConfig.RECORD_DIMENSION_CHANGES.get()) return;
        if (event.getEntity() instanceof ServerPlayer player) {
            String from = event.getFrom().location().toString();
            String to = event.getTo().location().toString();
            ChronicleSavedData.get(player.getServer()).record(player, "dimension",
                    "Uma viagem para outro mundo", "De " + from + " para " + to);
        }
    }

    @SubscribeEvent
    public static void onAdvancement(AdvancementEvent.AdvancementEarnEvent event) {
        if (!InesqueciveisConfig.RECORD_ADVANCEMENTS.get()) return;
        Player playerEntity = event.getEntity();
        if (!(playerEntity instanceof ServerPlayer player)) return;
        Advancement advancement = event.getAdvancement();
        if (advancement.getDisplay() == null) return;
        String title = advancement.getDisplay().getTitle().getString();
        String description = advancement.getDisplay().getDescription().getString();
        ChronicleSavedData.get(player.getServer()).record(player, "advancement",
                "Conquista: " + title, advancement.getId() + " — " + description);
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            if (InesqueciveisConfig.RECORD_PLAYER_DEATHS.get()) {
                String deathMessage = event.getSource().getLocalizedDeathMessage(player).getString();
                ChronicleSavedData.get(player.getServer()).record(player, "death", "Uma página difícil", deathMessage);
            }
            return;
        }
        if (!InesqueciveisConfig.RECORD_BOSS_DEFEATS.get()) return;
        if (!(event.getSource().getEntity() instanceof ServerPlayer killer)) return;
        EntityType<?> type = event.getEntity().getType();
        if (type != EntityType.ENDER_DRAGON && type != EntityType.WITHER
                && type != EntityType.WARDEN && type != EntityType.ELDER_GUARDIAN) return;
        String bossName = event.getEntity().getDisplayName().getString();
        ChronicleSavedData.get(killer.getServer()).record(killer, "boss",
                "Um grande inimigo caiu: " + bossName,
                "Vitória registrada em " + killer.serverLevel().dimension().location());
    }
}
