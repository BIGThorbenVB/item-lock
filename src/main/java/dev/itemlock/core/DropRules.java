package dev.itemlock.core;

/** Entscheidet, welcher Stapel durch einen Inventar-Klick gedroppt würde. */
public final class DropRules {
    /** Slot-Nummer, die Minecraft für Klicks außerhalb des Inventarfensters verwendet. */
    public static final int OUTSIDE = -999;

    public enum Action { PICKUP, THROW, QUICK_CRAFT, OTHER }

    public enum Target { NONE, SLOT, CURSOR }

    private DropRules() {
    }

    /** Normale Inventare, Kisten, Werkbänke usw. */
    public static Target inventoryClick(int slotId, Action action) {
        if (slotId == OUTSIDE) {
            return action == Action.PICKUP || action == Action.THROW ? Target.CURSOR : Target.NONE;
        }
        return action == Action.THROW && slotId >= 0 ? Target.SLOT : Target.NONE;
    }

    /** Das Kreativ-Inventar droppt über einen eigenen Weg und braucht eigene Regeln. */
    public static Target creativeClick(boolean slotHasStack, boolean noSlot, int slotId, Action action) {
        if (action == Action.THROW) {
            return slotHasStack ? Target.SLOT : Target.CURSOR;
        }
        if (action == Action.QUICK_CRAFT) {
            return Target.NONE;
        }
        if (noSlot || (slotId == OUTSIDE && action == Action.PICKUP)) {
            return Target.CURSOR;
        }
        return Target.NONE;
    }
}
