package dev.itemlock.mixin;

import dev.itemlock.Locks;
import dev.itemlock.gui.LockIcon;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Wird für Inventar, Hotbar, Zweithand und Mauszeiger verwendet. */
@Mixin(DrawContext.class)
public abstract class DrawContextMixin {
    @Inject(method = "drawStackOverlay(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/item/ItemStack;IILjava/lang/String;)V",
            at = @At("TAIL"))
    private void itemlock$drawLock(TextRenderer textRenderer, ItemStack stack, int x, int y, String countText,
                                   CallbackInfo ci) {
        if (Locks.isLocked(stack)) {
            LockIcon.draw((DrawContext) (Object) this, x, y);
        }
    }
}
