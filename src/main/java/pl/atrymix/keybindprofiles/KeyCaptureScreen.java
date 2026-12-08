package pl.atrymix.keybindprofiles;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.function.Consumer;

public final class KeyCaptureScreen extends Screen {
    private final Screen parent;
    private final Consumer<KeySpec> onDone;
    private KeySpec selected;

    public KeyCaptureScreen(Screen parent, Consumer<KeySpec> onDone) {
        super(Text.literal("PRESS KEY"));
        this.parent = parent;
        this.onDone = onDone;
    }

    @Override protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal("Restart"), b -> selected = null)
                .dimensions(width / 2 - 105, height / 2 + 30, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Gotowe"), b -> {
            if (selected != null) {
                onDone.accept(selected);
                client.setScreen(parent);
            }
        }).dimensions(width / 2 + 5, height / 2 + 30, 100, 20).build());
    }

    @Override public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (selected == null) selected = new KeySpec("KEY", keyCode);
        return true;
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (mouseY < height / 2 + 20 && selected == null) {
            selected = new KeySpec("MOUSE", button);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("PRESS KEY"), width / 2, height / 2 - 35, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(selected == null ? "Waiting for input..." : selected.display()), width / 2, height / 2 - 5, 0x55FF55);
        super.render(context, mouseX, mouseY, delta);
    }
}
