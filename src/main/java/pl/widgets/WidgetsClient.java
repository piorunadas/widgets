package pl.widgets;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

public class WidgetsClient implements ClientModInitializer {
    public static final class Widget {
        public int x = 4;
        public int y = 4;
        public boolean on = true;

        Widget() {}

        Widget(int y) {
            this.y = y;
        }
    }

    public static final Map<String, Widget> WIDGETS = new LinkedHashMap<>();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("widgets.json");

    @Override
    public void onInitializeClient() {
        int y = 4;
        for (String name : new String[]{"fps", "xyz", "kierunek", "ping", "godzina"}) {
            WIDGETS.put(name, new Widget(y));
            y += 16;
        }
        load();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("widgets", "main"));
        KeyMapping edit = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.widgets.edit", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, category));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (edit.consumeClick()) {
                if (mc.screen == null) mc.setScreen(new EditScreen());
            }
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("widgets", "hud"), (graphics, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.options.hideGui || mc.screen instanceof EditScreen) return;
            WIDGETS.forEach((name, w) -> {
                if (w.on) draw(graphics, name, w, 0xFFFFFFFF);
            });
        });
    }

    static String text(String name) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return name;
        return switch (name) {
            case "fps" -> "FPS: " + mc.getFps();
            case "xyz" -> "XYZ: " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ();
            case "kierunek" -> "Kierunek: " + mc.player.getDirection().getName();
            case "ping" -> {
                var info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(mc.player.getUUID());
                yield "Ping: " + (info == null ? 0 : info.getLatency()) + " ms";
            }
            default -> LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        };
    }

    static int width(String name) {
        return Minecraft.getInstance().font.width(text(name)) + 8;
    }

    static void draw(GuiGraphics g, String name, Widget w, int color) {
        g.fill(w.x, w.y, w.x + width(name), w.y + 14, 0x90000000);
        g.drawString(Minecraft.getInstance().font, text(name), w.x + 4, w.y + 3, color);
    }

    private static void load() {
        try {
            if (!Files.exists(FILE)) return;
            Map<String, Widget> saved = new Gson().fromJson(Files.readString(FILE),
                    new TypeToken<Map<String, Widget>>() {}.getType());
            saved.forEach((name, w) -> {
                if (w != null && WIDGETS.containsKey(name)) WIDGETS.put(name, w);
            });
        } catch (Exception ignored) {
            // uszkodzony plik = ustawienia domyslne
        }
    }

    static void save() {
        try {
            Files.writeString(FILE, new Gson().toJson(WIDGETS));
        } catch (Exception ignored) {
            // ustawienia zostana do zamkniecia gry
        }
    }
}
