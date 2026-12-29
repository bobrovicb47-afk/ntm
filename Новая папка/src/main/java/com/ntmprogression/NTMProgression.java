package com.ntmprogression;

import com.ntmprogression.capability.CapabilityHandler;
import com.ntmprogression.capability.IPlayerProgress;
import com.ntmprogression.capability.PlayerProgress;
import com.ntmprogression.capability.PlayerProgressStorage;
import com.ntmprogression.command.CommandProgression;
import com.ntmprogression.data.ProgressionRegistry;
import com.ntmprogression.handler.GameplayEventHandler;
import com.ntmprogression.item.ModItems;
import com.ntmprogression.network.NetworkHandler;
import com.ntmprogression.proxy.CommonProxy;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import org.apache.logging.log4j.Logger;

import java.io.File;

@Mod(
        modid = NTMProgression.MODID,
        name = NTMProgression.NAME,
        version = NTMProgression.VERSION,
        acceptedMinecraftVersions = "[1.12.2]"
)
public class NTMProgression {
    public static final String MODID = "ntmprogression";
    public static final String NAME = "NTM Progression";
    public static final String VERSION = "1.0.0";

    @Mod.Instance(MODID)
    public static NTMProgression instance;

    @SidedProxy(
            clientSide = "com.ntmprogression.proxy.ClientProxy",
            serverSide = "com.ntmprogression.proxy.CommonProxy"
    )
    public static CommonProxy proxy;

    public static Logger logger;
    public static File configDir;
    public static boolean ntmLoaded = false;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        logger = event.getModLog();
        configDir = new File(event.getModConfigurationDirectory(), MODID);
        ntmLoaded = Loader.isModLoaded("hbm");
        logger.info("Initializing {} v{} (Hbm/NTM detected: {})", NAME, VERSION, ntmLoaded);

        CapabilityManager.INSTANCE.register(
                IPlayerProgress.class,
                new PlayerProgressStorage(),
                PlayerProgress::new
        );

        NetworkHandler.init();
        ModItems.init();
        ProgressionRegistry.loadAll(configDir);

        MinecraftForge.EVENT_BUS.register(new CapabilityHandler());
        MinecraftForge.EVENT_BUS.register(new GameplayEventHandler());

        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new CommandProgression());
    }
}
