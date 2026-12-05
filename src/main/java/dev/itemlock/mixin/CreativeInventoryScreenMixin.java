package dev.itemlock.mixin;

import dev.itemlock.Locks;
import dev.itemlock.core.DropRules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Das Kreativ-Inventar muss ganz am Anfang gestoppt werden, sonst verschwindet das Item. */
@Mixin(CreativeInventoryScreen.class)
public abstract class CreativeInventoryScreenMixin {
    @Inject(method = "onMouseClick(Lnet/minecraft/screen/slot/Slot;IILnet/minecraft/screen/slot/SlotActionType;)V",
            at = @At("HEAD"), cancellable = true)
    private void itemlock$blockCreativeDrop(Slot slot, int slotId, int button, SlotActionType actionType,
                                            CallbackInfo ci) {
        var player = MinecraftClient.getInstance().player;
        if (player == null) {
            return;
        }
        boolean slotHasStack = slot != null && slot.hasStack();
        ItemStack affected = switch (DropRules.creativeClick(slotHasStack, slot == null, slotId,
                Locks.action(actionType))) {
            case SLOT -> slot.getStack();
            case CURSOR -> ((CreativeInventoryScreen) (Object) this).getScreenHandler().getCursorStack();
            case NONE -> ItemStack.EMPTY;
        };
        if (Locks.isLocked(affected)) {
            ci.cancel();
        }
    }
}
