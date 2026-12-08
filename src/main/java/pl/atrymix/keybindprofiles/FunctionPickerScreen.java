package pl.atrymix.keybindprofiles;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.text.TextRenderer;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public final class FunctionPickerScreen extends Screen {
    private final Screen parent;
    private final ProfileStore.Profile profile;
    private final KeySpec key;
    private int scroll;
    private List<KeyBinding> functions;

    public FunctionPickerScreen(Screen parent, ProfileStore.Profile profile, KeySpec key) {
        super(Text.literal("Choose function"));
        this.parent = parent;
        this.profile = profile;
        this.key = key;
    }

    @Override protected void init() {
        functions = Arrays.stream(client.options.allKeys)
                .sorted(Comparator.comparing(k -> KeybindProfileManager.functionName(k.getTranslationKey()), String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Choose a function for " + key.display()), width / 2, 18, 0xFFFFFF);
        int rowHeight = 22;
        int visible = Math.max(1, (height - 70) / rowHeight);
        for (int i = scroll; i < Math.min(functions.size(), scroll + visible); i++) {
            int y = 45 + (i - scroll) * rowHeight;
            context.fill(width / 2 - 190, y - 2, width / 2 + 190, y + 18, 0x80404040);
            context.drawTextWithShadow(textRenderer, KeybindProfileManager.functionName(functions.get(i).getTranslationKey()), width / 2 - 180, y + 3, 0xFFFFFF);
        }
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Click a function • Mouse wheel to scroll • ESC to cancel"), width / 2, height - 18, 0xAAAAAA);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (mouseY >= 45 && mouseY < height - 25) {
            int index = scroll + (int) ((mouseY - 45) / 22);
            if (index >= 0 && index < functions.size()) {
                profile.add(functions.get(index).getTranslationKey(), key);
                client.setScreen(parent);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int visible = Math.max(1, (height - 70) / 22);
        scroll = Math.max(0, Math.min(Math.max(0, functions.size() - visible), scroll + (verticalAmount < 0 ? 1 : -1)));
        return true;
    }

    @Override public void close() { client.setScreen(parent); }
}
