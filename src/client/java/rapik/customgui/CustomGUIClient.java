package rapik.customgui;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;
import net.minecraft.client.Minecraft;
import rapik.customgui.gui.CustomGuiScreen;
import rapik.customgui.gui.ModuleListScreen;
import rapik.customgui.gui.ModuleSettingsScreen;
import rapik.customgui.hud.ConfigManager;
import rapik.customgui.hud.HudManager;
import rapik.customgui.hud.HudModule;

public class CustomGUIClient implements ClientModInitializer {
    private static KeyMapping guiKeyBinding;

    @Override
    public void onInitializeClient() {
        ConfigManager.load();

        guiKeyBinding = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.customgui.open",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.customgui.main"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (guiKeyBinding.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new CustomGuiScreen());
                }
            }
        });

        HudRenderCallback.EVENT.register((guiGraphics, tickCounter) -> {
            Minecraft client = Minecraft.getInstance();
            if (client.screen instanceof CustomGuiScreen || 
                client.screen instanceof ModuleListScreen || 
                client.screen instanceof ModuleSettingsScreen) {
                return;
            }

            float tickDelta = 0.0f;

            for (HudModule module : HudManager.INSTANCE.getModules()) {
                if (module.enabled) {
                    module.render(guiGraphics, tickDelta);
                }
            }
        });
    }
}