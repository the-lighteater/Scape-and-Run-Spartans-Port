package dot.lighteater.srp_spartans;

import com.mojang.logging.LogUtils;

import dot.lighteater.srp_spartans.custom.ModRecipes;
import dot.lighteater.srp_spartans.effect.ModEffects;
import dot.lighteater.srp_spartans.item.ModSpartanWeaponry;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(SRPSpartans.MODID)
public class SRPSpartans
{

    // Define mod id in a common place for everything to reference
    public static final String MODID = "srp_spartans";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();

    public SRPSpartans(FMLJavaModLoadingContext context)
    {
        IEventBus modEventBus = context.getModEventBus();

        ModSpartanWeaponry.register(FMLJavaModLoadingContext.get().getModEventBus());

        ModEffects.EFFECTS.register(modEventBus);

        MinecraftForge.EVENT_BUS.register(this);

        ModRecipes.register(modEventBus);

        MinecraftForge.EVENT_BUS.addListener((AddReloadListenerEvent event) -> {
            event.addListener(new TraitDataLoader());
            event.addListener(new WeaponAttributeLoader());
            event.addListener(new EvolutionConfigLoader());
        });
    }
}
