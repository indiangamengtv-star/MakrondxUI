package com.makrondx.ui.mixin;

import com.makrondx.ui.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.PressableWidget;

@Mixin(PressableWidget.class)
public class PressableWidgetMixin {
    @Inject(method = "renderButton", at = @At("HEAD"), cancellable = true)
    private void gamingButton(DrawContext c, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        ClickableWidget b = (ClickableWidget) (Object) this;
        boolean hot = b.active && (b.isHovered() || b.isFocused());
        int x = b.getX(), y = b.getY(), w = b.getWidth(), h = b.getHeight();
        c.fill(x, y, x + w, y + h, hot ? 0xD0241442 : Style.DARK);
        Style.frame(c, x, y, w, h, hot ? Style.CYAN : 0xFF5A3A80);
        c.fill(x, y, x + (hot ? 4 : 2), y + h, hot ? Style.CYAN : Style.PURPLE);
        c.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, b.getMessage(),
                x + w / 2, y + (h - 8) / 2, b.active ? 0xFFFFFFFF : 0xFF777788);
        ci.cancel();
    }
}
