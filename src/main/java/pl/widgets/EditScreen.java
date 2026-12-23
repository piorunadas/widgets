package pl.widgets;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class EditScreen extends Screen {
    private WidgetsClient.Widget dragged;
    private int offsetX;
    private int offsetY;

    public EditScreen() {
        super(Component.literal("Widgets"));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        for (var entry : WidgetsClient.WIDGETS.entrySet()) {
            var w = entry.getValue();
            int x = (int) event.x();
            int y = (int) event.y();
            if (x < w.x || x > w.x + WidgetsClient.width(entry.getKey()) || y < w.y || y > w.y + 14) continue;
            if (event.button() == 1) {
                w.on = !w.on;
            } else {
                dragged = w;
                offsetX = x - w.x;
                offsetY = y - w.y;
            }
            return true;
        }
        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragged == null) return super.mouseDragged(event, dx, dy);
        dragged.x = Math.max(0, Math.min(width - 20, (int) event.x() - offsetX));
        dragged.y = Math.max(0, Math.min(height - 14, (int) event.y() - offsetY));
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragged = null;
        return super.mouseReleased(event);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, "Lewy: przesuwaj, prawy: wlacz/wylacz, ESC: zapisz",
                width / 2, height / 2, 0xFFFFFFFF);
        WidgetsClient.WIDGETS.forEach((name, w) ->
                WidgetsClient.draw(g, name, w, w.on ? 0xFF55FF55 : 0xFFFF5555));
    }

    @Override
    public void removed() {
        WidgetsClient.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
