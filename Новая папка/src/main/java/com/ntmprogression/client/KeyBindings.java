package com.ntmprogression.client;

import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import org.lwjgl.input.Keyboard;

public class KeyBindings {
    public static KeyBinding OPEN_PROGRESSION;

    public static void init() {
        OPEN_PROGRESSION = new KeyBinding(
                "key.ntmprogression.open_gui",
                Keyboard.KEY_G,
                "key.categories.ntmprogression"
        );
        ClientRegistry.registerKeyBinding(OPEN_PROGRESSION);
    }
}
