package br.com.inesqueciveis;

import br.com.inesqueciveis.config.InesqueciveisConfig;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(Inesqueciveis.MOD_ID)
public final class Inesqueciveis {
    public static final String MOD_ID = "inesqueciveis";
    public static final Logger LOGGER = LoggerFactory.getLogger("Inesquecíveis");

    public Inesqueciveis(FMLJavaModLoadingContext context) {
        context.registerConfig(ModConfig.Type.SERVER, InesqueciveisConfig.SERVER_SPEC);
        LOGGER.info("Inesquecíveis carregado. A crônica é salva nos dados do mundo.");
    }
}
