package pl.atrymix.keybindprofiles;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public final class ProfileListScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget nameField;
    private int scroll;

    public ProfileListScreen(Screen parent) {
        super(Text.literal("Control Profiles"));
        this.parent = parent;
    }

    @Override protected void init() {
        nameField = new TextFieldWidget(textRenderer, width / 2 - 150, height - 58, 210, 20, Text.literal("Profile name"));
        nameField.setMaxLength(32);
        addDrawableChild(nameField);
        addDrawableChild(ButtonWidget.builder(Text.literal("Add"), b -> {
            ProfileStore.addProfile(nameField.getText());
            nameField.setText("");
        }).dimensions(width / 2 + 66, height - 58, 64, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> goBack()).dimensions(width / 2 - 40, height - 30, 80, 20).build());
    }

    private void goBack() { if (client != null) client.setScreen(parent); }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 18, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Click a profile name to edit. Other columns: active, up, down, delete."), width / 2, 36, 0xAAAAAA);
        int rowY = 62;
        int rowHeight = 24;
        int visible = Math.max(1, (height - 135) / rowHeight);
        for (int i = scroll; i < Math.min(ProfileStore.PROFILES.size(), scroll + visible); i++) {
            ProfileStore.Profile profile = ProfileStore.PROFILES.get(i);
            int y = rowY + (i - scroll) * rowHeight;
            boolean selected = profile.id.equals(ProfileStore.activeProfileId);
            context.fill(width / 2 - 245, y - 2, width / 2 + 245, y + 20, selected ? 0x80507030 : 0x80404040);
            context.drawTextWithShadow(textRenderer, (selected ? "▶ " : "  ") + profile.name, width / 2 - 238, y + 4, 0xFFFFFF);
            context.drawTextWithShadow(textRenderer, "Edit", width / 2 + 5, y + 4, 0x55DDFF);
            context.drawTextWithShadow(textRenderer, "Use", width / 2 + 65, y + 4, 0x55FF55);
            context.drawTextWithShadow(textRenderer, "↑", width / 2 + 115, y + 4, 0xFFFFFF);
            context.drawTextWithShadow(textRenderer, "↓", width / 2 + 150, y + 4, 0xFFFFFF);
            context.drawTextWithShadow(textRenderer, "Delete", width / 2 + 185, y + 4, "default".equals(profile.id) ? 0x777777 : 0xFF7777);
            KeySpec switchKey = profile.getSwitchKey();
            context.drawTextWithShadow(textRenderer, "Switch: " + (switchKey == null ? "None" : switchKey.display()), width / 2 - 100, y + 4, 0xBBBBBB);
        }
        if (ProfileStore.PROFILES.size() > visible) context.drawCenteredTextWithShadow(textRenderer, Text.literal("Mouse wheel: scroll profiles"), width / 2, height - 82, 0xAAAAAA);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int rowY = 62;
        int rowHeight = 24;
        int visible = Math.max(1, (height - 135) / rowHeight);
        int row = (int) ((mouseY - rowY) / rowHeight) + scroll;
        if (mouseY >= rowY && row >= scroll && row < Math.min(ProfileStore.PROFILES.size(), scroll + visible)) {
            ProfileStore.Profile profile = ProfileStore.PROFILES.get(row);
            int x = (int) mouseX;
            if (x < width / 2 + 60) { client.setScreen(new ProfileEditScreen(this, profile)); return true; }
            if (x < width / 2 + 110) { ProfileStore.activate(profile); return true; }
            if (x < width / 2 + 145) { ProfileStore.move(profile, -1); return true; }
            if (x < width / 2 + 180) { ProfileStore.move(profile, 1); return true; }
            if (x < width / 2 + 245) { ProfileStore.delete(profile); return true; }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int visible = Math.max(1, (height - 135) / 24);
        scroll = Math.max(0, Math.min(Math.max(0, ProfileStore.PROFILES.size() - visible), scroll + (verticalAmount < 0 ? 1 : -1)));
        return true;
    }

    @Override public void close() { goBack(); }
}
