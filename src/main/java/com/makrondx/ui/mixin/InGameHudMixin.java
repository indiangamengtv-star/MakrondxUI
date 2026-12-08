package com.makrondx.ui.mixin;

import com.makrondx.ui.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "renderHotbar", at = @At("HEAD"), cancellable = true)
    private void gamingHotbar(float tickDelta, DrawContext context, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!(client.getCameraEntity() instanceof PlayerEntity player)) return;
        int sw = context.getScaledWindowWidth(), sh = context.getScaledWindowHeight();
        int left = sw / 2 - 91, y = sh - 22;

        context.fill(left - 1, y - 1, left + 183, sh, Style.DARK);
        Style.frame(context, left - 1, y - 1, 184, 23, Style.PURPLE);
        for (int i = 0; i < 9; i++)
            slot(context, player, player.getInventory().main.get(i), left + 1 + i * 20, y,
                    i == player.getInventory().selectedSlot);

        ItemStack off = player.getOffHandStack();
        if (!off.isEmpty()) {
            int x = player.getMainArm() == Arm.RIGHT ? left - 27 : left + 189;
            slot(context, player, off, x, y, false);
        }
        ci.cancel();
    }

    @Unique
    private void slot(DrawContext c, PlayerEntity player, ItemStack stack, int x, int y, boolean selected) {
        c.fill(x, y + 1, x + 19, y + 20, selected ? 0x7000E5FF : 0x50303048);
        if (selected) {
            Style.frame(c, x - 1, y, 21, 21, Style.CYAN);
            c.fill(x + 3, y - 3, x + 16, y - 2, Style.CYAN);
        }
        if (!stack.isEmpty()) {
            var font = MinecraftClient.getInstance().textRenderer;
            c.drawItem(player, stack, x + 2, y + 2, 0);
            c.drawItemInSlot(font, stack, x + 2, y + 2);
        }
    }
}
