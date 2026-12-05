package dev.itemlock;

import dev.itemlock.core.LockStore;
import dev.itemlock.gui.ItemLockScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public final class ItemLockClient implements ClientModInitializer {
    public static final String MOD_ID = "itemlock";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static final LockStore STORE =
            new LockStore(FabricLoader.getInstance().getConfigDir().resolve("itemlock.json"));

    @Override
    public void onInitializeClient() {
        try {
            STORE.load();
        } catch (IOException e) {
            LOGGER.error("Gesperrte Items konnten nicht geladen werden", e);
        }

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));
        KeyBinding openMenu = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.itemlock.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.wasPressed()) {
                if (client.player != null && client.currentScreen == null) {
                    client.setScreen(new ItemLockScreen());
                }
            }
        });
    }

    public static LockStore store() {
        return STORE;
    }

    /** @return false, wenn das Speichern fehlgeschlagen ist (die Sperren gelten trotzdem sofort) */
    public static boolean save() {
        try {
            STORE.save();
            return true;
        } catch (IOException e) {
            LOGGER.error("Gesperrte Items konnten nicht gespeichert werden", e);
            return false;
        }
    }
}
