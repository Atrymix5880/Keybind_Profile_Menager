package pl.atrymix.keybindprofiles;

import net.minecraft.client.util.InputUtil;

import java.util.Objects;

public final class KeySpec {
    public String type = "KEY";
    public int code = -1;

    public KeySpec() {}
    public KeySpec(String type, int code) { this.type = type; this.code = code; }

    public static KeySpec fromInputKey(InputUtil.Key key) {
        if (key == null || key.getCode() < 0) return null;
        return new KeySpec(key.getCategory() == InputUtil.Type.MOUSE ? "MOUSE" : "KEY", key.getCode());
    }

    public InputUtil.Key toInputKey() {
        return "MOUSE".equals(type) ? InputUtil.Type.MOUSE.createFromCode(code) : InputUtil.Type.KEYSYM.createFromCode(code);
    }

    public String display() {
        if (code < 0) return "Unassigned";
        return toInputKey().getLocalizedText().getString();
    }

    @Override public boolean equals(Object other) {
        return other instanceof KeySpec k && code == k.code && Objects.equals(type, k.type);
    }
    @Override public int hashCode() { return Objects.hash(type, code); }
    @Override public String toString() { return type + ":" + code; }
}
