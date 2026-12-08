package com.makrondx.ui.mixin;

import com.makrondx.ui.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.gui.RotatingCubeMapRenderer;
import net.minecraft.client.gui.screen.TitleScreen;

@Mixin(TitleScreen.class)
public class TitleScreenMixin {
    @Redirect(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/RotatingCubeMapRenderer;render(FF)V"))
    private void video(RotatingCubeMapRenderer panorama, float delta, float alpha,
                       DrawContext context, int mouseX, int mouseY, float tickDelta) {
        var window = MinecraftClient.getInstance().getWindow();
        if (!VideoBackground.render(context, window.getScaledWidth(), window.getScaledHeight()))
            panorama.render(delta, alpha);
    }
}
