package pl.atrymix.keybindprofiles;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.*;
public final class KeybindProfileManager implements ClientModInitializer {
    public static final String MOD_ID = "keybind_profile_manager";
    private static final Set<KeySpec> previousDown = new HashSet<>();
    private static final Set<String> previousFunctions = new HashSet<>();
    private static Field pressCountField;
    private static boolean previousOpenDown;
    private static boolean profilesInitialized;
    @Override public void onInitializeClient() {
        // MinecraftClient.options is not ready during the Fabric client entrypoint.
        // Profile loading is deferred until the first client tick.
        findPressCountField();
    }
    private static void findPressCountField() {
        for (Field field : KeyBinding.class.getDeclaredFields()) {
            if (field.getType() == int.class && !Modifier.isStatic(field.getModifiers())) {
                field.setAccessible(true); pressCountField = field; break;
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
    /** Called by the MinecraftClient tick mixin; does not use Fabric API events. */
    public static void tickFromMixin(MinecraftClient client) {
        if (client == null || client.getWindow() == null || client.options == null) return;
        if (!profilesInitialized) {
            ProfileStore.load(client);
            profilesInitialized = true;
        }
        long window = client.getWindow().getHandle();
        boolean openDown = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_F8) == GLFW.GLFW_PRESS;
        if (openDown && !previousOpenDown && client.currentScreen == null) client.setScreen(new ProfileListScreen(null));
        previousOpenDown = openDown;
        if (client.currentScreen != null) {
            for (KeyBinding binding : client.options.allKeys) { binding.setPressed(false); clearPressCount(binding); }
            previousDown.clear(); previousFunctions.clear(); return;
        }
        Set<KeySpec> down = new HashSet<>();
        ProfileStore.Profile active = ProfileStore.active();
        collectDownKeys(window, active, down);
        for (ProfileStore.Profile profile : ProfileStore.PROFILES) {
            KeySpec switchKey = profile.getSwitchKey();
            if (switchKey != null && down.contains(switchKey) && !previousDown.contains(switchKey)) {
                ProfileStore.cycle(switchKey); active = ProfileStore.active();
                down.clear(); collectDownKeys(window, active, down); break;
            }
        }
        for (KeyBinding binding : client.options.allKeys) { binding.setPressed(false); clearPressCount(binding); }
        Set<String> activeFunctions = new HashSet<>();
        for (KeyBinding binding : client.options.allKeys) {
            List<KeySpec> keys = active.bindings.get(binding.getTranslationKey());
            if (keys == null) continue;
            for (KeySpec key : keys) if (down.contains(key)) {
                binding.setPressed(true); activeFunctions.add(binding.getTranslationKey()); break;
            }
        }
        for (String function : activeFunctions) if (!previousFunctions.contains(function)) {
            for (KeyBinding binding : client.options.allKeys)
                if (function.equals(binding.getTranslationKey())) { addPressCount(binding); break; }
        }
        previousFunctions.clear(); previousFunctions.addAll(activeFunctions);
        previousDown.clear(); previousDown.addAll(down);
    }
    private static void collectDownKeys(long window, ProfileStore.Profile active, Set<KeySpec> down) {
        for (ProfileStore.Profile profile : ProfileStore.PROFILES) {
            KeySpec switchKey = profile.getSwitchKey();
            if (switchKey != null && isDown(window, switchKey)) down.add(switchKey);
        }
        for (List<KeySpec> keys : active.bindings.values()) for (KeySpec key : keys)
            if (isDown(window, key)) down.add(key);
    }
    private static boolean isDown(long window, KeySpec key) {
        return "MOUSE".equals(key.type)
                ? GLFW.glfwGetMouseButton(window, key.code) == GLFW.GLFW_PRESS
                : GLFW.glfwGetKey(window, key.code) == GLFW.GLFW_PRESS;
    }
    public static String functionName(String translationKey) { return Text.translatable(translationKey).getString(); }
}
