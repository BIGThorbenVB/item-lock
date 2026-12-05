package dev.itemlock.mixin;

import dev.itemlock.CloseGuard;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.ScreenHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandledScreen.class)
public abstract class HandledScreenMixin {
    @Shadow
    @Final
    protected ScreenHandler handler;

    @Inject(method = "close", at = @At("HEAD"), cancellable = true)
    private void itemlock$guardClose(CallbackInfo ci) {
        boolean creative = (Object) this instanceof CreativeInventoryScreen;
        if (!CloseGuard.mayClose(handler, creative)) {
            ci.cancel();
        }
    }
}
