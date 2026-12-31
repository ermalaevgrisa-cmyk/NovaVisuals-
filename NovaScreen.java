package dev.nova.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class NovaScreen extends Screen {
    private static final int PURPLE = 0xFF9B6BFF;
    private static final int PANEL = 0xF0181924;
    private static final int PANEL_2 = 0xFF222331;
    private static final int MUTED = 0xFF9A9BAD;

    private final List<Module> modules = new ArrayList<>();
    private TextFieldWidget search;
    private String category = "All";
    private int scroll = 0;
    private int panelX, panelY, panelW = 430, panelH = 286;

    public NovaScreen() {
        super(Text.literal("Nova Visuals"));
        modules.add(new Module("HUD", "Visuals", "Show the Nova HUD overlay", () -> NovaConfig.get().hudEnabled, v -> NovaConfig.get().hudEnabled = v));
        modules.add(new Module("FPS Display", "Visuals", "FPS counter in the HUD", () -> NovaConfig.get().showFps, v -> NovaConfig.get().showFps = v));
        modules.add(new Module("Hit Particles", "Combat", "Particle effect setting (visual module)", () -> NovaConfig.get().hitParticles, v -> NovaConfig.get().hitParticles = v));
        modules.add(new Module("Target HUD", "Combat", "Target information panel toggle", () -> NovaConfig.get().targetHud, v -> NovaConfig.get().targetHud = v));
        modules.add(new Module("Player Trails", "Visuals", "Trail effect setting", () -> NovaConfig.get().playerTrails, v -> NovaConfig.get().playerTrails = v));
        modules.add(new Module("Jump Circles", "Visuals", "Circle effect setting", () -> NovaConfig.get().jumpCircles, v -> NovaConfig.get().jumpCircles = v));
        modules.add(new Module("Low Fire", "Visuals", "Lower first-person fire overlay setting", () -> NovaConfig.get().lowFire, v -> NovaConfig.get().lowFire = v));
        modules.add(new Module("Keystrokes", "HUD", "Keystrokes widget setting", () -> NovaConfig.get().keystrokes, v -> NovaConfig.get().keystrokes = v));
        modules.add(new Module("Armor HUD", "HUD", "Armor display setting", () -> NovaConfig.get().armorHud, v -> NovaConfig.get().armorHud = v));
        modules.add(new Module("Totem Counter", "HUD", "Totem counter setting", () -> NovaConfig.get().totemCounter, v -> NovaConfig.get().totemCounter = v));
    }

    @Override
    protected void init() {
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;
        search = new TextFieldWidget(textRenderer, panelX + 145, panelY + 43, 265, 20, Text.literal("Search"));
        search.setPlaceholder(Text.literal("Search modules..."));
        addDrawableChild(search);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        ctx.fill(panelX, panelY, panelX + panelW, panelY + panelH, PANEL);
        ctx.fill(panelX, panelY, panelX + 112, panelY + panelH, 0xFF151620);
        ctx.fill(panelX, panelY, panelX + panelW, panelY + 2, PURPLE);
        ctx.drawTextWithShadow(textRenderer, "NOVA VISUALS", panelX + 14, panelY + 14, 0xFFE6D9FF);
        ctx.drawTextWithShadow(textRenderer, "1.21.4  •  CLIENT", panelX + 14, panelY + 29, MUTED);

        String[] cats = {"All", "Combat", "Visuals", "HUD"};
        for (int i = 0; i < cats.length; i++) {
            int y = panelY + 68 + i * 27;
            boolean selected = category.equals(cats[i]);
            if (selected) ctx.fill(panelX + 8, y - 5, panelX + 104, y + 17, 0xFF382852);
            ctx.drawTextWithShadow(textRenderer, cats[i], panelX + 18, y, selected ? 0xFFDCC5FF : MUTED);
        }

        ctx.drawTextWithShadow(textRenderer, "MODULES", panelX + 126, panelY + 18, 0xFFD8C5FF);
        int y = panelY + 76 - scroll;
        String q = search == null ? "" : search.getText().toLowerCase(Locale.ROOT);
        for (Module m : modules) {
            if (!category.equals("All") && !m.category.equals(category)) continue;
            if (!q.isBlank() && !m.name.toLowerCase(Locale.ROOT).contains(q)) continue;
            if (y < panelY + 67 || y > panelY + panelH - 34) { y += 39; continue; }
            ctx.fill(panelX + 124, y - 7, panelX + panelW - 14, y + 27, PANEL_2);
            ctx.drawTextWithShadow(textRenderer, m.name, panelX + 135, y, 0xFFF2F0FA);
            ctx.drawTextWithShadow(textRenderer, m.description, panelX + 135, y + 12, MUTED);
            int sx = panelX + panelW - 55;
            int sy = y + 3;
            ctx.fill(sx, sy, sx + 27, sy + 13, m.enabled.get() ? PURPLE : 0xFF4A4B59);
            ctx.fill(m.enabled.get() ? sx + 15 : sx + 2, sy + 2, m.enabled.get() ? sx + 25 : sx + 12, sy + 11, 0xFFFFFFFF);
            y += 39;
        }
        ctx.drawTextWithShadow(textRenderer, "RIGHT SHIFT  •  CLOSE", panelX + 126, panelY + panelH - 18, MUTED);
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            String[] cats = {"All", "Combat", "Visuals", "HUD"};
            for (int i = 0; i < cats.length; i++) {
                int y = panelY + 63 + i * 27;
                if (mouseX >= panelX + 8 && mouseX <= panelX + 108 && mouseY >= y && mouseY <= y + 22) {
                    category = cats[i]; scroll = 0; return true;
                }
            }
            int y = panelY + 76 - scroll;
            String q = search == null ? "" : search.getText().toLowerCase(Locale.ROOT);
            for (Module m : modules) {
                if (!category.equals("All") && !m.category.equals(category)) continue;
                if (!q.isBlank() && !m.name.toLowerCase(Locale.ROOT).contains(q)) continue;
                if (mouseY >= y - 7 && mouseY <= y + 27 && mouseX >= panelX + 124 && mouseX <= panelX + panelW - 14) {
                    m.enabled.set(!m.enabled.get());
                    NovaConfig.save();
                    return true;
                }
                y += 39;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scroll = Math.max(0, Math.min(220, scroll - (int)(verticalAmount * 24)));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            NovaConfig.save();
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        NovaConfig.save();
        super.close();
    }

    @Override
    public boolean shouldPause() { return false; }

    private record Module(String name, String category, String description, java.util.function.BooleanSupplier enabled, java.util.function.Consumer<Boolean> setter) {
        void set(boolean value) { setter.accept(value); }
    }
}
