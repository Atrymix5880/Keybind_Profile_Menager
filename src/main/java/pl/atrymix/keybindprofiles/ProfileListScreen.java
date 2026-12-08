package pl.atrymix.keybindprofiles;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class ProfileListScreen extends Screen {
    public ProfileListScreen() { super(Text.literal("Control Profiles")); }

    @Override
    protected void init() {
        int y = this.height / 2 - 10;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Default"), button ->
                this.client.setScreen(new ProfileEditScreen())).dimensions(this.width / 2 - 100, y, 200, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> this.close())
                .dimensions(this.width / 2 - 100, y + 32, 200, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 30, 0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }
}
