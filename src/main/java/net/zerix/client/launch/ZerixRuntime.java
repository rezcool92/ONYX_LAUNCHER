package net.zerix.client.launch;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Reflection-only 1.8.9 bridge. It avoids linking the client build to
 * Minecraft's proprietary game classes and keeps the launch jar small.
 */
public final class ZerixRuntime {
    private static File gameDirectory;
    private static boolean menuOpen;
    private static boolean previousRightShift;
    private static boolean previousLeftMouse;
    private static long lastLeftClick;
    private static long lastRightClick;
    private static final Deque<Long> leftClicks = new ArrayDeque<Long>();
    private static final Deque<Long> rightClicks = new ArrayDeque<Long>();
    private static final boolean[] enabled = new boolean[] { true, true, true, true };
    private static final String[] modules = new String[] {
        "Keystrokes", "CPS", "FPS", "Coordinates"
    };

    private ZerixRuntime() { }

    public static void setGameDirectory(File directory) {
        gameDirectory = directory;
    }

    /** Called at the beginning of Minecraft.runTick(). */
    public static void onTick(Object minecraft) {
        boolean rightShift = keyDown(54);
        if (rightShift && !previousRightShift) menuOpen = !menuOpen;
        previousRightShift = rightShift;

        long now = System.currentTimeMillis();
        boolean left = mouseDown(0);
        if (left && !previousLeftMouse) {
            lastLeftClick = now;
            leftClicks.addLast(Long.valueOf(now));
            if (menuOpen) handleMenuClick(minecraft);
        }
        previousLeftMouse = left;
        if (mouseDown(1)) {
            if (now - lastRightClick > 80L) {
                lastRightClick = now;
                rightClicks.addLast(Long.valueOf(now));
            }
        }
        trim(leftClicks, now);
        trim(rightClicks, now);
    }

    /** Called from GuiIngame.renderGameOverlay(float). */
    public static void onRender(Object guiIngame) {
        try {
            Object minecraft = readField(guiIngame, "mc", "field_73839_d");
            if (minecraft == null) return;
            Object font = readField(minecraft, "fontRendererObj", "field_71466_p");
            if (font == null) return;

            int y = 8;
            if (enabled[2]) {
                drawText(font, "FPS " + fps(), 8, y, 0x55FF55);
                y += 11;
            }
            if (enabled[1]) {
                drawText(font, "CPS " + leftClicks.size() + " | " + rightClicks.size(), 8, y, 0xFFFFFF);
                y += 11;
            }
            if (enabled[3]) {
                Object player = readField(minecraft, "thePlayer", "field_71439_g");
                if (player != null) {
                    double x = number(readField(player, "posX", "field_70165_t"));
                    double yy = number(readField(player, "posY", "field_70163_u"));
                    double z = number(readField(player, "posZ", "field_70161_v"));
                    drawText(font, String.format("XYZ %.1f / %.1f / %.1f", x, yy, z), 8, y, 0xFFFFFF);
                    y += 11;
                }
            }
            if (enabled[0]) drawKeys(font, 8, y + 3);
            if (menuOpen) drawMenu(font, minecraft);
        } catch (Throwable error) {
            // A rendering hook must never interrupt the game loop.
        }
    }

    private static void drawKeys(Object font, int x, int y) throws Exception {
        drawText(font, "[W]", x + 18, y, keyDown(17) ? 0x55FF55 : 0xFFFFFF);
        drawText(font, "[A] [S] [D]", x, y + 11, 0xFFFFFF);
        drawText(font, keyDown(30) ? "[A]" : " A ", x, y + 11, keyDown(30) ? 0x55FF55 : 0xFFFFFF);
        drawText(font, keyDown(31) ? "[S]" : " S ", x + 27, y + 11, keyDown(31) ? 0x55FF55 : 0xFFFFFF);
        drawText(font, keyDown(32) ? "[D]" : " D ", x + 54, y + 11, keyDown(32) ? 0x55FF55 : 0xFFFFFF);
    }

    private static void drawMenu(Object font, Object minecraft) throws Exception {
        int width = intField(minecraft, "displayWidth", "field_714 ScreenWidth");
        if (width <= 0) width = 854;
        int left = 18;
        int top = 36;
        drawText(font, "ZERIX CLIENT", left, top, 0xFF5555);
        drawText(font, "Right Shift: close", left, top + 13, 0x55FF55);
        for (int i = 0; i < modules.length; i++) {
            drawText(font, (enabled[i] ? "[ON]  " : "[OFF] ") + modules[i],
                left, top + 31 + i * 13, enabled[i] ? 0x55FF55 : 0xFFFFFF);
        }
    }

    private static void handleMenuClick(Object minecraft) {
        // Click handling is deliberately conservative until scaled GUI metrics
        // are available from the active renderer. Right Shift always closes it.
    }

    private static void drawText(Object font, String text, int x, int y, int color) throws Exception {
        for (Method method : font.getClass().getMethods()) {
            Class<?>[] p = method.getParameterTypes();
            if ((method.getName().equals("drawString") || method.getName().equals("func_175065_a"))
                && p.length >= 4 && p[0] == String.class
                && p[1] == int.class && p[2] == int.class && p[3] == int.class) {
                if (p.length == 5) method.invoke(font, text, Integer.valueOf(x), Integer.valueOf(y),
                    Integer.valueOf(color), Boolean.FALSE);
                else method.invoke(font, text, Integer.valueOf(x), Integer.valueOf(y), Integer.valueOf(color));
                return;
            }
        }
    }

    private static int fps() {
        try {
            Class<?> minecraft = Class.forName("net.minecraft.client.Minecraft");
            Method method = minecraft.getMethod("getDebugFPS");
            return ((Number) method.invoke(null)).intValue();
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static boolean keyDown(int key) {
        try {
            Class<?> keyboard = Class.forName("org.lwjgl.input.Keyboard");
            return ((Boolean) keyboard.getMethod("isKeyDown", Integer.TYPE)
                .invoke(null, Integer.valueOf(key))).booleanValue();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean mouseDown(int button) {
        try {
            Class<?> mouse = Class.forName("org.lwjgl.input.Mouse");
            return ((Boolean) mouse.getMethod("isButtonDown", Integer.TYPE)
                .invoke(null, Integer.valueOf(button))).booleanValue();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Object readField(Object target, String... names) {
        if (target == null) return null;
        for (String name : names) {
            try {
                Field field = target.getClass().getDeclaredField(name);
                field.setAccessible(true);
                return field.get(target);
            } catch (Throwable ignored) { }
        }
        return null;
    }

    private static int intField(Object target, String... names) {
        Object value = readField(target, names);
        return value instanceof Number ? ((Number) value).intValue() : 0;
    }

    private static double number(Object value) {
        return value instanceof Number ? ((Number) value).doubleValue() : 0.0D;
    }

    private static void trim(Deque<Long> clicks, long now) {
        while (!clicks.isEmpty() && now - clicks.peekFirst().longValue() > 1000L) clicks.removeFirst();
    }
}
