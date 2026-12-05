package dev.itemlock.mixin;

import dev.itemlock.Locks;
import dev.itemlock.core.DropRules;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerInteractionManager.class)
public abstract class ClientPlayerInteractionManagerMixin {
    /** Q im Inventar und Ziehen nach draußen. Abgebrochen wird, bevor etwas an den Server geht. */
    @Inject(method = "clickSlot", at = @At("HEAD"), cancellable = true)
    private void itemlock$blockInventoryDrop(int syncId, int slotId, int button, SlotActionType actionType,
                                             PlayerEntity player, CallbackInfo ci) {
        ScreenHandler handler = player.currentScreenHandler;
        if (handler.syncId != syncId) {
            return;
        }
        ItemStack affected = switch (DropRules.inventoryClick(slotId, Locks.action(actionType))) {
            case CURSOR -> handler.getCursorStack();
            case SLOT -> slotId < handler.slots.size() ? handler.getSlot(slotId).getStack() : ItemStack.EMPTY;
            case NONE -> ItemStack.EMPTY;
        };
        if (Locks.isLocked(affected)) {
            ci.cancel();
        }
    }

    /** Ein Bündel per Rechtsklick auszuleeren würde seinen Inhalt auf den Boden werfen. */
    @Inject(method = "interactItem", at = @At("HEAD"), cancellable = true)
    private void itemlock$blockBundleEmptying(PlayerEntity player, Hand hand,
                                              CallbackInfoReturnable<ActionResult> cir) {
        if (Locks.bundleHoldsLocked(player.getStackInHand(hand))) {
            cir.setReturnValue(ActionResult.FAIL);
        }
    }
}
