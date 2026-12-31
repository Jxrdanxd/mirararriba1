package cl.nomirarcielo;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class NoMirarCieloClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.get();

        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.nomirarcielo.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "category.nomirarcielo"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new PantallaConfig(null));
            }
            ControladorCamara.tick(client);
        });
    }
}
