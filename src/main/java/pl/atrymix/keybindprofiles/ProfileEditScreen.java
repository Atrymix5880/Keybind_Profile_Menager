package pl.atrymix.keybindprofiles;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.text.TextRenderer;
import net.minecraft.client.text.Text;
import net.minecraft.client.option.KeyBinding;

import java.util.*;
import java.util.function.Consumer;

public final class ProfileEditScreen extends Screen {
    private final Screen parent;
    private final ProfileStore.Profile profile;
    private boolean keysFirst = false;
    private int scroll = 0;
    private final List<Hit> hits = new ArrayList<>();

    private record Hit(int x1, int y1, int x2, int y2, Runnable action) {
        boolean contains(double x, double y) { return x >= x1 && x < x2 && y >= y1 && y < y2; }
    }

    public ProfileEditScreen(Screen parent, ProfileStore.Profile profile) {
        super(Text.literal("Profile: " + profile.name));
        this.parent = parent;
        this.profile = profile;
    }

    @Override protected void init() {}

    private void hit(int x, int y, int w, int h, Runnable action) {
        hits.add(new Hit(x, y, x + w, y + h, action));
    }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        hits.clear();
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Profile: " + profile.name), width / 2, 12, 0xFFFFFF);
        context.drawTextWithShadow(textRenderer, "Switch key: " + (profile.getSwitchKey() == null ? "None" : profile.getSwitchKey().display()), width / 2 - 220, 32, 0xFFFFFF);
        hit(width / 2 - 220, 28, 180, 18, () -> client.setScreen(new KeyCaptureScreen(this, key -> { profile.setSwitchKey(key); ProfileStore.save(); })));
        context.drawTextWithShadow(textRenderer, "[Functions → Keys]", width / 2 - 10, 32, keysFirst ? 0xAAAAAA : 0x55FF55);
        hit(width / 2 - 10, 28, 110, 18, () -> { keysFirst = false; scroll = 0; });
        context.drawTextWithShadow(textRenderer, "[Keys → Functions]", width / 2 + 105, 32, keysFirst ? 0x55FF55 : 0xAAAAAA);
        hit(width / 2 + 105, 28, 120, 18, () -> { keysFirst = true; scroll = 0; });
        int top = 58;
        int rowHeight = 38;
        int visible = Math.max(1, (height - 95) / rowHeight);

        if (!keysFirst) {
            List<KeyBinding> list = Arrays.stream(client.options.allKeys)
                    .sorted(Comparator.comparing(k -> KeybindProfileManager.functionName(k.getTranslationKey()), String.CASE_INSENSITIVE_ORDER)).toList();
            for (int i = scroll; i < Math.min(list.size(), scroll + visible); i++) {
                KeyBinding binding = list.get(i);
                int y = top + (i - scroll) * rowHeight;
                String id = binding.getTranslationKey();
                context.fill(width / 2 - 230, y, width / 2 + 230, y + 34, 0x70404040);
                context.drawTextWithShadow(textRenderer, trim(KeybindProfileManager.functionName(id), 29), width / 2 - 222, y + 3, 0xFFFFFF);
                context.drawTextWithShadow(textRenderer, "+", width / 2 + 205, y + 3, 0x55FF55);
                hit(width / 2 + 198, y, 24, 18, () -> client.setScreen(new KeyCaptureScreen(this, key -> profile.add(id, key))));
                int x = width / 2 - 222;
                List<KeySpec> assigned = profile.bindings.getOrDefault(id, List.of());
                for (KeySpec key : new ArrayList<>(assigned)) {
                    String token = "[" + key.display() + " ×]";
                    int w = Math.max(34, textRenderer.getWidth(token) + 8);
                    context.drawTextWithShadow(textRenderer, token, x, y + 19, 0xFFCC66);
                    int tx = x; int tw = w;
                    hit(tx, y + 16, tw, 17, () -> profile.remove(id, key));
                    x += w + 5;
                    if (x > width / 2 + 180) break;
                }
            }
        } else {
            List<Map.Entry<KeySpec, List<String>>> groups = new ArrayList<>(profile.groupedByKey().entrySet());
            groups.sort(Comparator.comparing(e -> e.getKey().display(), String.CASE_INSENSITIVE_ORDER));
            for (int i = scroll; i < Math.min(groups.size(), scroll + visible); i++) {
                Map.Entry<KeySpec, List<String>> entry = groups.get(i);
                int y = top + (i - scroll) * rowHeight;
                KeySpec key = entry.getKey();
                context.fill(width / 2 - 230, y, width / 2 + 230, y + 34, 0x70404040);
                context.drawTextWithShadow(textRenderer, key.display(), width / 2 - 222, y + 3, 0xFFFFFF);
                context.drawTextWithShadow(textRenderer, "+", width / 2 + 205, y + 3, 0x55FF55);
                hit(width / 2 + 198, y, 24, 18, () -> client.setScreen(new FunctionPickerScreen(this, profile, key)));
                int x = width / 2 - 222;
                for (String function : new ArrayList<>(entry.getValue())) {
                    String token = "[" + trim(KeybindProfileManager.functionName(function), 17) + " ×]";
                    int w = Math.max(42, textRenderer.getWidth(token) + 8);
                    context.drawTextWithShadow(textRenderer, token, x, y + 19, 0xFFCC66);
                    int tx = x; int tw = w;
                    hit(tx, y + 16, tw, 17, () -> profile.remove(function, key));
                    x += w + 5;
                    if (x > width / 2 + 180) break;
                }
            }
        }
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Click a [value ×] to remove only that relation • Mouse wheel to scroll"), width / 2, height - 28, 0xAAAAAA);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Done / Back"), width / 2, height - 13, 0x55DDFF);
        super.render(context, mouseX, mouseY, delta);
    }

    private String trim(String value, int max) {
        if (value.length() <= max) return value;
        return value.substring(0, Math.max(1, max - 1)) + "…";
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (Hit hit : new ArrayList<>(hits)) if (hit.contains(mouseX, mouseY)) { hit.action().run(); return true; }
        if (mouseY >= height - 24) { client.setScreen(parent); return true; }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int count = keysFirst ? profile.groupedByKey().size() : client.options.allKeys.length;
        int visible = Math.max(1, (height - 95) / 38);
        scroll = Math.max(0, Math.min(Math.max(0, count - visible), scroll + (verticalAmount < 0 ? 1 : -1)));
        return true;
    }

    @Override public void close() { client.setScreen(parent); }
}
