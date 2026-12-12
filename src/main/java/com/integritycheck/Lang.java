package com.integritycheck;

import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

/**
 * Language management through Java {@link ResourceBundle} property files.
 * The English and Chinese bundles ({@code messages_en.properties} and
 * {@code messages_zh.properties}) are loaded eagerly; every user-facing
 * string is looked up by key, so nothing is hardcoded in the check logic.
 */
public final class Lang {
    public enum Mode { ENGLISH, CHINESE }

    private static final ResourceBundle EN =
            ResourceBundle.getBundle("messages", Locale.ENGLISH);
    private static final ResourceBundle ZH =
            ResourceBundle.getBundle("messages", Locale.CHINESE);
    private static ResourceBundle current = EN;

    private Lang() {
    }

    public static void setMode(Mode m) {
        current = (m == Mode.CHINESE) ? ZH : EN;
    }

    public static Mode getMode() {
        return current == ZH ? Mode.CHINESE : Mode.ENGLISH;
    }

    /** Look up a key in the active language; returns "!key!" when missing. */
    public static String t(String key) {
        try {
            return current.getString(key);
        } catch (MissingResourceException e) {
            return "!" + key + "!";
        }
    }

    /** Look up a key, returning {@code fallback} when the key is missing. */
    public static String t(String key, String fallback) {
        try {
            return current.getString(key);
        } catch (MissingResourceException e) {
            return fallback;
        }
    }

    public static boolean has(String key) {
        return current.containsKey(key);
    }

    public static String modeName() {
        return current == ZH ? "chinese" : "english";
    }
}
