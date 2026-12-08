package com.makrondx.ui.mixin;

import com.makrondx.ui.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;

@Mixin(DownloadingTerrainScreen.class)
public class DownloadingTerrainScreenMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void custom(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        var window = MinecraftClient.getInstance().getWindow();
        int w = window.getScaledWidth(), h = window.getScaledHeight();
        if (!VideoBackground.render(context, w, h)) context.fill(0, 0, w, h, 0xFF0B0B14);
        Style.progress(context, w, h, -1, "ENTERING WORLD");
        ci.cancel();
    }
}
