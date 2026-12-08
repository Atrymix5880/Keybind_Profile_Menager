package pl.atrymix.keybindprofiles.mixin;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.atrymix.keybindprofiles.KeybindProfileManager;
@Mixin(MinecraftClient.class)
abstract class MinecraftClientMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void keybindProfileManager$tick(CallbackInfo ci) {
        KeybindProfileManager.tickFromMixin((MinecraftClient) (Object) this);
    }
}
