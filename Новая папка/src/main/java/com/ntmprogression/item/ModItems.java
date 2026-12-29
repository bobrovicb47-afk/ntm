package com.ntmprogression.item;

import com.ntmprogression.NTMProgression;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@Mod.EventBusSubscriber(modid = NTMProgression.MODID)
public class ModItems {
    public static Item PROGRESSION_CODEX;

    public static void init() {
        PROGRESSION_CODEX = new ItemProgressionCodex();
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().register(PROGRESSION_CODEX);
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        ModelLoader.setCustomModelResourceLocation(
                PROGRESSION_CODEX, 0,
                new ModelResourceLocation(PROGRESSION_CODEX.getRegistryName(), "inventory")
        );
    }
}
