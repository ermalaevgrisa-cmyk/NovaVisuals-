package dev.nova.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class NovaVisuals implements ClientModInitializer {
    public static final String MOD_ID = "nova_visuals";
    private static KeyBinding openMenu;

    @Override
    public void onInitializeClient() {
        NovaConfig.load();
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.nova_visuals.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.nova_visuals"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new NovaScreen());
                }
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden || !NovaConfig.get().hudEnabled) return;
            NovaConfig config = NovaConfig.get();
            String label = config.showFps
                    ? "NOVA  |  " + client.getCurrentFps() + " FPS"
                    : "NOVA";
            float scale = (float) Math.max(0.5, Math.min(2.0, config.hudScale));
            drawContext.getMatrices().push();
            drawContext.getMatrices().scale(scale, scale, 1.0F);
            drawContext.drawTextWithShadow(client.textRenderer, Text.literal(label),
                    8, 8, 0xFFC9A7FF);
            drawContext.getMatrices().pop();
        });
    }
}
