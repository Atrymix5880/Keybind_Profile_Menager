package pl.atrymix.keybindprofiles;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public final class ProfileStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("keybind-profile-manager.json");
    public static final List<Profile> PROFILES = new ArrayList<>();
    public static String activeProfileId = "default";

    private ProfileStore() {}

    public static final class Profile {
        public String id;
        public String name;
        public String switchType = "KEY";
        public int switchCode = GLFW.GLFW_KEY_UNKNOWN;
        public LinkedHashMap<String, List<KeySpec>> bindings = new LinkedHashMap<>();

        public Profile() {}
        public Profile(String id, String name) { this.id = id; this.name = name; }

        public KeySpec getSwitchKey() {
            return switchCode < 0 ? null : new KeySpec(switchType, switchCode);
        }
        public void setSwitchKey(KeySpec key) {
            switchType = key == null ? "KEY" : key.type;
            switchCode = key == null ? GLFW.GLFW_KEY_UNKNOWN : key.code;
        }
        public void add(String function, KeySpec key) {
            if (key == null) return;
            List<KeySpec> list = bindings.computeIfAbsent(function, k -> new ArrayList<>());
            if (!list.contains(key)) list.add(key);
            save();
        }
        public void remove(String function, KeySpec key) {
            List<KeySpec> list = bindings.get(function);
            if (list != null) {
                list.remove(key);
                if (list.isEmpty()) bindings.remove(function);
                save();
            }
        }
        public Map<KeySpec, List<String>> groupedByKey() {
            LinkedHashMap<KeySpec, List<String>> result = new LinkedHashMap<>();
            for (Map.Entry<String, List<KeySpec>> entry : bindings.entrySet()) {
                for (KeySpec key : entry.getValue()) result.computeIfAbsent(key, k -> new ArrayList<>()).add(entry.getKey());
            }
            return result;
        }
    }

    private static final class Config {
        String activeProfileId = "default";
        List<Profile> profiles = new ArrayList<>();
    }

    public static void load(MinecraftClient client) {
        PROFILES.clear();
        try {
            if (Files.exists(FILE)) {
                Config config = GSON.fromJson(Files.readString(FILE), Config.class);
                if (config != null && config.profiles != null) PROFILES.addAll(config.profiles);
                if (config != null && config.activeProfileId != null) activeProfileId = config.activeProfileId;
            }
        } catch (Exception exception) {
            System.err.println("[Keybind Profile Manager] Could not read config: " + exception.getMessage());
        }
        if (PROFILES.stream().noneMatch(p -> "default".equals(p.id))) {
            Profile base = new Profile("default", "Default");
            seedDefaults(base, client);
            PROFILES.add(0, base);
        }
        for (Profile profile : PROFILES) {
            if (profile.bindings == null) profile.bindings = new LinkedHashMap<>();
            if (profile.switchType == null) profile.switchType = "KEY";
        }
        if (find(activeProfileId) == null) activeProfileId = "default";
        save();
    }

    private static void seedDefaults(Profile profile, MinecraftClient client) {
        for (KeyBinding binding : client.options.allKeys) {
            KeySpec key = KeySpec.fromInputKey(getCurrentBoundKey(binding));
            if (key != null) profile.bindings.computeIfAbsent(binding.getTranslationKey(), k -> new ArrayList<>()).add(key);
        }
        profile.setSwitchKey(new KeySpec("KEY", GLFW.GLFW_KEY_Y));
    }

    private static InputUtil.Key getCurrentBoundKey(KeyBinding binding) {
        for (Field field : KeyBinding.class.getDeclaredFields()) {
            if (field.getType() == InputUtil.Key.class && !Modifier.isStatic(field.getModifiers()) && !Modifier.isFinal(field.getModifiers())) {
                try {
                    field.setAccessible(true);
                    return (InputUtil.Key) field.get(binding);
                } catch (ReflectiveOperationException ignored) {
                    break;
                }
            }
        }
        return binding.getDefaultKey();
    }

    public static void save() {
        try {
            Config config = new Config();
            config.activeProfileId = activeProfileId;
            config.profiles = new ArrayList<>(PROFILES);
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(config));
        } catch (IOException exception) {
            System.err.println("[Keybind Profile Manager] Could not save config: " + exception.getMessage());
        }
    }

    public static Profile find(String id) {
        for (Profile profile : PROFILES) if (Objects.equals(profile.id, id)) return profile;
        return null;
    }
    public static Profile active() {
        Profile profile = find(activeProfileId);
        return profile == null ? PROFILES.get(0) : profile;
    }
    public static void activate(Profile profile) {
        activeProfileId = profile.id;
        save();
    }
    public static Profile addProfile(String name) {
        String clean = name == null ? "" : name.trim();
        if (clean.isEmpty()) clean = "Profile " + (PROFILES.size());
        String id = UUID.randomUUID().toString();
        Profile profile = new Profile(id, clean);
        Profile source = active();
        for (Map.Entry<String, List<KeySpec>> e : source.bindings.entrySet()) profile.bindings.put(e.getKey(), new ArrayList<>(e.getValue()));
        PROFILES.add(profile);
        save();
        return profile;
    }
    public static void delete(Profile profile) {
        if (profile == null || "default".equals(profile.id)) return;
        PROFILES.remove(profile);
        if (Objects.equals(activeProfileId, profile.id)) activeProfileId = "default";
        save();
    }
    public static void move(Profile profile, int delta) {
        int index = PROFILES.indexOf(profile);
        int target = index + delta;
        if (index < 0 || target < 0 || target >= PROFILES.size()) return;
        Collections.swap(PROFILES, index, target);
        save();
    }
    public static void cycle(KeySpec pressedKey) {
        if (pressedKey == null) return;
        List<Profile> matches = new ArrayList<>();
        for (Profile profile : PROFILES) if (pressedKey.equals(profile.getSwitchKey())) matches.add(profile);
        if (matches.isEmpty()) return;
        Profile current = active();
        int index = matches.indexOf(current);
        activate(matches.get(index < 0 ? 0 : (index + 1) % matches.size()));
    }
}
