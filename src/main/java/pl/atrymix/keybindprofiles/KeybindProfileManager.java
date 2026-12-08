package pl.atrymix.keybindprofiles;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.*;

public final class KeybindProfileManager implements ClientModInitializer {
    public static final String MOD_ID = "keybind_profile_manager";
    private static KeyBinding openProfiles;
    private static final Set<KeySpec> previousDown = new HashSet<>();
    private static final Set<String> previousFunctions = new HashSet<>();
    private static Field pressCountField;

    @Override
    public void onInitializeClient() {
        openProfiles = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.keybind_profile_manager.open", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN, "category.keybind_profile_manager"));
        findPressCountField();
        ProfileStore.load(MinecraftClient.getInstance());
        ClientTickEvents.START_CLIENT_TICK.register(KeybindProfileManager::tick);
    }

    private static void findPressCountField() {
        for (Field field : KeyBinding.class.getDeclaredFields()) {
            if (field.getType() == int.class && !Modifier.isStatic(field.getModifiers())) {
                field.setAccessible(true);
                pressCountField = field;
                break;
            }
        }
    }

    private static void clearPressCount(KeyBinding binding) {
        if (pressCountField == null) return;
        try { pressCountField.setInt(binding, 0); } catch (IllegalAccessException ignored) {}
    }

    private static void addPressCount(KeyBinding binding) {
        if (pressCountField == null) return;
        try { pressCountField.setInt(binding, pressCountField.getInt(binding) + 1); }
        catch (IllegalAccessException ignored) {}
    }

    private static void tick(MinecraftClient client) {
        if (client == null || client.getWindow() == null) return;

        while (openProfiles.wasPressed()) {
            if (client.currentScreen == null) client.setScreen(new ProfileListScreen(null));
        }

        if (client.currentScreen != null) {
            for (KeyBinding binding : client.options.allKeys) {
                binding.setPressed(false);
                clearPressCount(binding);
            }
            previousDown.clear();
            previousFunctions.clear();
            return;
        }

        long window = client.getWindow().getHandle();
        Set<KeySpec> down = new HashSet<>();
        ProfileStore.Profile active = ProfileStore.active();
        collectDownKeys(window, active, down);

        boolean switched = false;
        for (ProfileStore.Profile profile : ProfileStore.PROFILES) {
            KeySpec switchKey = profile.getSwitchKey();
            if (switchKey != null && down.contains(switchKey) && !previousDown.contains(switchKey)) {
                ProfileStore.cycle(switchKey);
                active = ProfileStore.active();
                down.clear();
                collectDownKeys(window, active, down);
                switched = true;
                break;
            }
        }

        for (KeyBinding binding : client.options.allKeys) {
            binding.setPressed(false);
            clearPressCount(binding);
        }

        Set<String> activeFunctions = new HashSet<>();
        for (KeyBinding binding : client.options.allKeys) {
            List<KeySpec> keys = active.bindings.get(binding.getTranslationKey());
            if (keys == null) continue;
            for (KeySpec key : keys) {
                if (down.contains(key)) {
                    binding.setPressed(true);
                    activeFunctions.add(binding.getTranslationKey());
                    break;
                }
            }
        }
        for (String function : activeFunctions) {
            if (!previousFunctions.contains(function)) {
                for (KeyBinding binding : client.options.allKeys) {
                    if (function.equals(binding.getTranslationKey())) { addPressCount(binding); break; }
                }
            }
        }
        previousFunctions.clear();
        previousFunctions.addAll(activeFunctions);
        previousDown.clear();
        previousDown.addAll(down);
    }

    private static void collectDownKeys(long window, ProfileStore.Profile active, Set<KeySpec> down) {
        for (ProfileStore.Profile profile : ProfileStore.PROFILES) {
            KeySpec switchKey = profile.getSwitchKey();
            if (switchKey != null && isDown(window, switchKey)) down.add(switchKey);
        }
        for (List<KeySpec> keys : active.bindings.values()) {
            for (KeySpec key : keys) if (isDown(window, key)) down.add(key);
        }
    }

    private static boolean isDown(long window, KeySpec key) {
        return "MOUSE".equals(key.type)
                ? GLFW.glfwGetMouseButton(window, key.code) == GLFW.GLFW_PRESS
                : GLFW.glfwGetKey(window, key.code) == GLFW.GLFW_PRESS;
    }

    public static String functionName(String translationKey) {
        return Text.translatable(translationKey).getString();
    }
}
