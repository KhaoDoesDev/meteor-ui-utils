package moe.crosby.meteoruiutils.utils;

import it.unimi.dsi.fastutil.Pair;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.GuiThemes;
import meteordevelopment.meteorclient.gui.widgets.containers.WWindow;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;

import java.util.List;
import java.util.Map;

@Environment(EnvType.CLIENT)
public class OverlayContainer<T extends Screen> extends ScreenContainer {
    private static final Map<Class<? extends Screen>, List<InitWidgets>> OVERLAYS =
        new Object2ObjectOpenHashMap<>();

    private final T parentScreen;

    public OverlayContainer(T parentScreen) {
        super(GuiThemes.get());
        this.parentScreen = parentScreen;
    }

    @Override
    public void initWidgets() {
        for (var entry : OVERLAYS.entrySet()) {
            if (entry.getKey().isAssignableFrom(parentScreen.getClass())) {
                for (var init : entry.getValue()) {
                    init.accept(this, theme, parentScreen);
                }
            }
        }
    }

    public static void hookWindow(Class<? extends Screen> screenClass, InitWidgets init) {
        OVERLAYS.computeIfAbsent(screenClass, k -> new ObjectArrayList<>()).add(init);
    }

    public static void hookWindows(List<Class<? extends Screen>> screens, InitWidgets init) {
        for (var screen : screens) {
            hookWindow(screen, init);
        }
    }

    @FunctionalInterface
    public interface InitWidgets {
        void accept(OverlayContainer<?> container, GuiTheme theme, Screen screen);
    }

    public WWindow addWindow(WWindow window) {
        return add(window).widget();
    }
}
