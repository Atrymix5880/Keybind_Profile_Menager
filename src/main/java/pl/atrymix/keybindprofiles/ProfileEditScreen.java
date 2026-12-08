package pl.atrymix.keybindprofiles;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class ProfileEditScreen extends Screen {
    public ProfileEditScreen() { super(Text.literal("Default Profile")); }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 30, 0xFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Profile editor implementation is in progress"), this.width / 2, 55, 0xAAAAAA);
        super.render(context, mouseX, mouseY, delta);
    }
}
