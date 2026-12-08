package pl.atrymix.keybindprofiles;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class KeybindProfileManager implements ClientModInitializer {
    public static final String MOD_ID = "keybind_profile_manager";
    private static KeyBinding openProfiles;

    @Override
    public void onInitializeClient() {
        openProfiles = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.keybind_profile_manager.open",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                "category.keybind_profile_manager"
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openProfiles.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new ProfileListScreen());
            }
        });
    }
}
