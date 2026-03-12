package com.clubvideo.util;

import javafx.scene.Scene;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestionnaire de thème global — bascule dark/light sur toutes les scènes.
 */
public class ThemeManager {

    public enum Theme { DARK, LIGHT }

    private static Theme current = Theme.DARK;
    private static final List<Scene> scenes = new ArrayList<>();

    public static final String DARK_CSS  = "/com/clubvideo/css/style.css";
    public static final String LIGHT_CSS = "/com/clubvideo/css/style-light.css";

    public static void register(Scene scene) {
        scenes.add(scene);
        apply(scene);
    }

    public static void toggle() {
        current = (current == Theme.DARK) ? Theme.LIGHT : Theme.DARK;
        scenes.forEach(ThemeManager::apply);
    }

    public static void apply(Scene scene) {
        scene.getStylesheets().clear();
        String css = (current == Theme.DARK) ? DARK_CSS : LIGHT_CSS;
        String url = ThemeManager.class.getResource(css).toExternalForm();
        scene.getStylesheets().add(url);
    }

    public static Theme getCurrent() { return current; }
    public static boolean isDark()   { return current == Theme.DARK; }
}
