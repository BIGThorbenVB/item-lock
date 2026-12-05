package dev.itemlock;

import dev.itemlock.core.DropRules;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.BundleContentsComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.screen.slot.SlotActionType;

/** Verbindung zwischen Minecraft-Typen und der gespeicherten Sperrliste. */
public final class Locks {
    private Locks() {
    }

    public static String id(Item item) {
        return Registries.ITEM.getId(item).toString();
    }

    public static boolean isLocked(ItemStack stack) {
        return !stack.isEmpty() && ItemLockClient.store().isLocked(id(stack.getItem()));
    }

    /** Wahr, wenn der Stapel ein Bündel ist, in dem (auch verschachtelt) ein gesperrtes Item steckt. */
    public static boolean bundleHoldsLocked(ItemStack stack) {
        BundleContentsComponent contents = stack.get(DataComponentTypes.BUNDLE_CONTENTS);
        if (contents == null) {
            return false;
        }
        for (ItemStack inner : contents.iterate()) {
            if (isLocked(inner) || bundleHoldsLocked(inner)) {
                return true;
            }
        }
        return false;
    }

    public static DropRules.Action action(SlotActionType type) {
        return switch (type) {
            case PICKUP -> DropRules.Action.PICKUP;
            case THROW -> DropRules.Action.THROW;
            case QUICK_CRAFT -> DropRules.Action.QUICK_CRAFT;
            default -> DropRules.Action.OTHER;
        };
    }
}
