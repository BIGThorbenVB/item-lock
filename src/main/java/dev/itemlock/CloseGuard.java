package dev.itemlock;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.BeaconScreenHandler;
import net.minecraft.screen.CartographyTableScreenHandler;
import net.minecraft.screen.CraftingScreenHandler;
import net.minecraft.screen.EnchantmentScreenHandler;
import net.minecraft.screen.GrindstoneScreenHandler;
import net.minecraft.screen.LoomScreenHandler;
import net.minecraft.screen.MerchantScreenHandler;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.SmithingScreenHandler;
import net.minecraft.screen.StonecutterScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;

/**
 * Beim Schließen eines Inventars wirft der Server Items vom Mauszeiger oder aus Eingabefeldern
 * (Werkbank, Amboss ...) auf den Boden, wenn kein Platz ist. Deshalb werden gesperrte Items
 * vorher ins Inventar gelegt. Geht das nicht, bleibt das Fenster offen.
 */
public final class CloseGuard {
    private static final int MAIN_INVENTORY_SIZE = 36;

    private CloseGuard() {
    }

    public static boolean mayClose(ScreenHandler handler, boolean creativeScreen) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (player == null || client.interactionManager == null || !player.isAlive()) {
            return true;
        }

        boolean safe;
        if (creativeScreen) {
            // Das Kreativ-Inventar nutzt andere Slot-Nummern, deshalb wird hier nichts verschoben.
            safe = !Locks.isLocked(handler.getCursorStack());
        } else {
            stowCursor(client, player, handler);
            safe = !Locks.isLocked(handler.getCursorStack());

            int[] inputs = inputSlots(handler);
            for (int i = inputs[0]; i < inputs[1]; i++) {
                if (Locks.isLocked(handler.getSlot(i).getStack())) {
                    client.interactionManager.clickSlot(handler.syncId, i, 0, SlotActionType.QUICK_MOVE, player);
                    safe &= !Locks.isLocked(handler.getSlot(i).getStack());
                }
            }
        }

        if (!safe) {
            player.sendMessage(Text.translatable("itemlock.close_blocked"), true);
        }
        return safe;
    }

    /** Legt ein gesperrtes Item vom Mauszeiger ab: zuerst auf passende Stapel, dann in leere Slots. */
    private static void stowCursor(MinecraftClient client, ClientPlayerEntity player, ScreenHandler handler) {
        for (boolean useEmpty : new boolean[] {false, true}) {
            for (Slot slot : handler.slots) {
                ItemStack cursor = handler.getCursorStack();
                if (!Locks.isLocked(cursor)) {
                    return;
                }
                if (!(slot.inventory instanceof PlayerInventory) || slot.getIndex() >= MAIN_INVENTORY_SIZE
                        || !slot.canInsert(cursor)) {
                    continue;
                }
                ItemStack present = slot.getStack();
                boolean fits = useEmpty
                        ? present.isEmpty()
                        : !present.isEmpty()
                                && ItemStack.areItemsAndComponentsEqual(present, cursor)
                                && present.getCount() < present.getMaxCount();
                if (fits) {
                    client.interactionManager.clickSlot(handler.syncId, slot.id, 0, SlotActionType.PICKUP, player);
                }
            }
        }
    }

    /** Eingabefelder, deren Inhalt beim Schließen zurückgegeben wird: {von, bis (exklusiv)}. */
    private static int[] inputSlots(ScreenHandler handler) {
        if (handler instanceof PlayerScreenHandler) return new int[] {1, 5};
        if (handler instanceof CraftingScreenHandler) return new int[] {1, 10};
        if (handler instanceof SmithingScreenHandler) return new int[] {0, 3};
        if (handler instanceof LoomScreenHandler) return new int[] {0, 3};
        if (handler instanceof AnvilScreenHandler) return new int[] {0, 2};
        if (handler instanceof EnchantmentScreenHandler) return new int[] {0, 2};
        if (handler instanceof GrindstoneScreenHandler) return new int[] {0, 2};
        if (handler instanceof CartographyTableScreenHandler) return new int[] {0, 2};
        if (handler instanceof MerchantScreenHandler) return new int[] {0, 2};
        if (handler instanceof StonecutterScreenHandler) return new int[] {0, 1};
        if (handler instanceof BeaconScreenHandler) return new int[] {0, 1};
        return new int[] {0, 0};
    }
}
