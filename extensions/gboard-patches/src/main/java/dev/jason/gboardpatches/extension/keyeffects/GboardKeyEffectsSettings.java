package dev.jason.gboardpatches.extension.keyeffects;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

public final class GboardKeyEffectsSettings {
    private static final String TAG = "GboardPatches";
    public static final String PREF_EFFECTS_MASTER_ENABLED = "pref_key_effects_master_enabled";
    public static final String PREF_EFFECT_MODE = "pref_key_effects_mode";
    public static final String PREF_KEY_COLOR_MODE = "pref_key_effects_key_color_mode";
    public static final String PREF_EFFECT_PALETTE = "pref_key_effects_palette";
    public static final String PREF_KEY_COLOR_PALETTE = "pref_key_effects_key_color_palette";
    public static final String PREF_EFFECT_INTENSITY = "pref_key_effects_intensity";
    public static final String PREF_CUSTOM_COLORS = "pref_key_effects_custom_colors";

    public static final int EFFECT_OFF = 0;
    public static final int EFFECT_SPLASH = 1;
    public static final int EFFECT_BUBBLES = 2;
    public static final int EFFECT_WATERCOLOR = 3;
    public static final int EFFECT_SOFT_HALO = 4;
    public static final int EFFECT_WATERCOLOR_WAVE = 5;
    public static final int EFFECT_COLOR_WAVE = 6;
    public static final int EFFECT_COLOR_SWEEP = 7;
    public static final int EFFECT_BLOSSOM = 8;

    public static final int KEY_COLOR_OFF = 0;
    public static final int KEY_COLOR_PAW = 1;
    public static final int KEY_COLOR_SOLID = 2;
    public static final int KEY_COLOR_WATERCOLOR = 3;
    public static final int KEY_COLOR_INK_DROP = 4;
    public static final int KEY_COLOR_GRADIENT = 5;
    public static final int KEY_COLOR_BORDER = 6;

    public static final int PALETTE_RAINBOW = 0;
    public static final int PALETTE_MINT_SKY = 1;
    public static final int PALETTE_PASTEL_POP = 2;
    public static final int PALETTE_OCEAN_TEAL = 3;
    public static final int PALETTE_PEACH_SKY = 4;
    public static final int PALETTE_SPRING = 5;
    public static final int PALETTE_SUNSET_BERRY = 6;
    public static final int PALETTE_NEON_VIOLET = 7;
    public static final int PALETTE_EMERALD_ICE = 8;
    public static final int PALETTE_CUSTOM = 9;

    public static final boolean DEFAULT_EFFECTS_MASTER_ENABLED = false;
    public static final int DEFAULT_EFFECT_MODE = EFFECT_WATERCOLOR;
    public static final int DEFAULT_KEY_COLOR_MODE = KEY_COLOR_SOLID;
    public static final int DEFAULT_EFFECT_PALETTE = PALETTE_RAINBOW;
    public static final int DEFAULT_EFFECT_INTENSITY = 85;
    private static final String DEFAULT_CUSTOM_COLORS =
            "#FFFF5252,#FFFFB74D,#FF40C4FF,#FFE040FB";

    private static final int[][] PALETTES = {
            {0xFFFF5252, 0xFFFFD740, 0xFF69F0AE, 0xFF40C4FF},
            {0xFF7BC8F6, 0xFF8BE0E0, 0xFFA2E6C1, 0xFFCDECA8},
            {0xFFA4D8EC, 0xFFF3A6C8, 0xFF8FD6B4, 0xFFFFCA4B},
            {0xFF3E63DD, 0xFF4E80EE, 0xFF00C2D1, 0xFF3CE0B0},
            {0xFF82C4F8, 0xFFFCD09E, 0xFFF9B596, 0xFFF48C82},
            {0xFF9EE4B5, 0xFFC9ECAD, 0xFFF5E6A3, 0xFFF5B7B8},
            {0xFF1F9A95, 0xFFFFD54F, 0xFFFF6D3B, 0xFFB81D6F},
            {0xFF8E24AA, 0xFFE040FB, 0xFFFFB74D, 0xFFFFE0B2},
            {0xFF3CA38B, 0xFF34C4A8, 0xFF66C9DF, 0xFFC5F0FF},
    };

    private GboardKeyEffectsSettings() {
    }

    public static boolean isEffectsMasterEnabled(Context context) {
        return readBoolean(context, PREF_EFFECTS_MASTER_ENABLED, DEFAULT_EFFECTS_MASTER_ENABLED);
    }

    public static boolean writeEffectsMasterEnabled(Context context, boolean enabled) {
        return writeBoolean(context, PREF_EFFECTS_MASTER_ENABLED, enabled);
    }

    public static int getEffectMode(Context context) {
        return clamp(readInt(context, PREF_EFFECT_MODE, DEFAULT_EFFECT_MODE),
                EFFECT_OFF, EFFECT_BLOSSOM);
    }

    public static boolean writeEffectMode(Context context, int mode) {
        return writeInt(context, PREF_EFFECT_MODE, clamp(mode, EFFECT_OFF, EFFECT_BLOSSOM));
    }

    public static int getKeyColorMode(Context context) {
        return clamp(readInt(context, PREF_KEY_COLOR_MODE, DEFAULT_KEY_COLOR_MODE),
                KEY_COLOR_OFF, KEY_COLOR_BORDER);
    }

    public static boolean writeKeyColorMode(Context context, int mode) {
        return writeInt(context, PREF_KEY_COLOR_MODE,
                clamp(mode, KEY_COLOR_OFF, KEY_COLOR_BORDER));
    }

    public static int getEffectPalette(Context context) {
        return clamp(readInt(context, PREF_EFFECT_PALETTE, DEFAULT_EFFECT_PALETTE),
                PALETTE_RAINBOW, PALETTE_CUSTOM);
    }

    public static boolean writeEffectPalette(Context context, int palette) {
        return writeInt(context, PREF_EFFECT_PALETTE,
                clamp(palette, PALETTE_RAINBOW, PALETTE_CUSTOM));
    }

    public static int getKeyColorPalette(Context context) {
        return clamp(readInt(context, PREF_KEY_COLOR_PALETTE, DEFAULT_EFFECT_PALETTE),
                PALETTE_RAINBOW, PALETTE_CUSTOM);
    }

    public static boolean writeKeyColorPalette(Context context, int palette) {
        return writeInt(context, PREF_KEY_COLOR_PALETTE,
                clamp(palette, PALETTE_RAINBOW, PALETTE_CUSTOM));
    }

    public static int getEffectIntensity(Context context) {
        return clamp(readInt(context, PREF_EFFECT_INTENSITY, DEFAULT_EFFECT_INTENSITY), 20, 100);
    }

    public static boolean writeEffectIntensity(Context context, int intensity) {
        return writeInt(context, PREF_EFFECT_INTENSITY, clamp(intensity, 20, 100));
    }

    public static int[] resolvePaletteColors(Context context, int palette) {
        return paletteColors(context, palette);
    }

    public static int[] resolveKeyColorPaletteColors(Context context, int palette) {
        return paletteColors(context, palette);
    }

    private static int[] paletteColors(Context context, int palette) {
        if (palette == PALETTE_CUSTOM) {
            return parseColors(readString(context, PREF_CUSTOM_COLORS, DEFAULT_CUSTOM_COLORS));
        }
        return PALETTES[clamp(palette, 0, PALETTES.length - 1)];
    }

    private static int[] parseColors(String raw) {
        String[] parts = raw.split("[,;\\s]+");
        int[] colors = PALETTES[PALETTE_RAINBOW].clone();
        for (int i = 0; i < Math.min(parts.length, colors.length); i++) {
            String value = parts[i].trim();
            if (value.startsWith("#")) value = value.substring(1);
            try {
                long parsed = Long.parseLong(value, 16);
                colors[i] = value.length() == 6
                        ? 0xFF000000 | (int) parsed : (int) parsed;
            } catch (NumberFormatException invalid) {
                Log.w(TAG, "Invalid Key Press Visual Effects custom palette", invalid);
                return PALETTES[PALETTE_RAINBOW].clone();
            }
        }
        return colors;
    }

    private static int readInt(Context context, String key, int fallback) {
        return GboardPatchesSettings.readRuntimeSetting(context, preferences -> {
            Object value = preferences.getAll().get(key);
            if (value instanceof Number number) return number.intValue();
            if (value instanceof String text) {
                try {
                    return Integer.parseInt(text);
                } catch (NumberFormatException ignored) {
                    return fallback;
                }
            }
            return fallback;
        }, fallback);
    }

    private static boolean readBoolean(Context context, String key, boolean fallback) {
        return GboardPatchesSettings.readRuntimeSetting(context, preferences -> {
            Object value = preferences.getAll().get(key);
            if (value instanceof Boolean bool) return bool;
            if (value instanceof String text) {
                if ("true".equalsIgnoreCase(text)) return true;
                if ("false".equalsIgnoreCase(text)) return false;
            }
            return fallback;
        }, fallback);
    }

    private static String readString(Context context, String key, String fallback) {
        return GboardPatchesSettings.readRuntimeSetting(context, preferences -> {
            Object value = preferences.getAll().get(key);
            return value instanceof String text ? text : fallback;
        }, fallback);
    }

    private static boolean writeInt(Context context, String key, int value) {
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
        return preferences != null && preferences.edit().putInt(key, value).commit();
    }

    private static boolean writeBoolean(Context context, String key, boolean value) {
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
        return preferences != null && preferences.edit().putBoolean(key, value).commit();
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
