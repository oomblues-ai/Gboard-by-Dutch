package dev.jason.gboardpatches.extension.keyeffects;

import android.content.Context;
import android.util.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

public final class GboardKeyEffectsSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardPatches";

    private final String title;
    private final String summary;
    private final String section;

    public GboardKeyEffectsSettingsFeature(Context context) {
        title = text(context, R.string.gboard_patches_key_effects_title);
        summary = text(context, R.string.gboard_patches_key_effects_summary);
        section = text(context, R.string.gboard_patches_key_effects_section);
    }

    @Override
    public String getEntryTitle() {
        return title;
    }

    @Override
    public String getEntrySummary() {
        return summary;
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.SPARKLE;
    }

    @Override
    public String getEntryTone() {
        return "purple";
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardPatchesFeatureAvailability.hasFeature(
                context, GboardPatchesFeatureAvailability.FEATURE_KEY_PRESS_EFFECTS);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context screenContext = host == null ? null : host.getContext();
        if (screenContext == null) {
            throw new IllegalStateException("Gboard context is required for Key Press Visual Effects.");
        }

        boolean enabled = GboardKeyEffectsSettings.isEffectsMasterEnabled(screenContext);
        List<GboardPatchesSettingsContract.Row> rows = new ArrayList<>();
        rows.add(new GboardPatchesSettingsContract.ToggleRow(
                text(screenContext, R.string.gboard_patches_key_effects_enabled_title),
                text(screenContext, R.string.gboard_patches_key_effects_enabled_summary),
                true,
                enabled,
                value -> save(host, screenContext, "master toggle",
                        GboardKeyEffectsSettings.writeEffectsMasterEnabled(screenContext, value))));
        rows.add(selector(host, screenContext,
                R.string.gboard_patches_key_effects_background_title,
                R.string.gboard_patches_key_effects_background_summary,
                GboardKeyEffectsSettings.getEffectMode(screenContext),
                backgroundValues(),
                backgroundLabels(),
                enabled,
                value -> GboardKeyEffectsSettings.writeEffectMode(screenContext, value)));
        rows.add(selector(host, screenContext,
                R.string.gboard_patches_key_effects_key_color_title,
                R.string.gboard_patches_key_effects_key_color_summary,
                GboardKeyEffectsSettings.getKeyColorMode(screenContext),
                keyColorValues(),
                keyColorLabels(),
                enabled,
                value -> GboardKeyEffectsSettings.writeKeyColorMode(screenContext, value)));
        rows.add(selector(host, screenContext,
                R.string.gboard_patches_key_effects_palette_title,
                R.string.gboard_patches_key_effects_palette_summary,
                GboardKeyEffectsSettings.getEffectPalette(screenContext),
                paletteValues(),
                paletteLabels(),
                enabled,
                value -> GboardKeyEffectsSettings.writeEffectPalette(screenContext, value)));
        rows.add(selector(host, screenContext,
                R.string.gboard_patches_key_effects_key_palette_title,
                R.string.gboard_patches_key_effects_key_palette_summary,
                GboardKeyEffectsSettings.getKeyColorPalette(screenContext),
                paletteValues(),
                paletteLabels(),
                enabled,
                value -> GboardKeyEffectsSettings.writeKeyColorPalette(screenContext, value)));
        rows.add(selector(host, screenContext,
                R.string.gboard_patches_key_effects_intensity_title,
                R.string.gboard_patches_key_effects_intensity_summary,
                GboardKeyEffectsSettings.getEffectIntensity(screenContext),
                new int[]{20, 40, 60, 80, 85, 100},
                new int[]{
                        R.string.gboard_patches_key_effects_intensity_20,
                        R.string.gboard_patches_key_effects_intensity_40,
                        R.string.gboard_patches_key_effects_intensity_60,
                        R.string.gboard_patches_key_effects_intensity_80,
                        R.string.gboard_patches_key_effects_intensity_85,
                        R.string.gboard_patches_key_effects_intensity_100},
                enabled,
                value -> GboardKeyEffectsSettings.writeEffectIntensity(screenContext, value)));

        return new GboardPatchesSettingsContract.Screen(
                title,
                text(screenContext, R.string.gboard_patches_header_badge),
                title,
                summary,
                Collections.emptyList(),
                Collections.singletonList(new GboardPatchesSettingsContract.Section(section, rows)));
    }

    private GboardPatchesSettingsContract.Row selector(
            GboardPatchesSettingsContract.FeatureHost host,
            Context screenContext,
            int titleResource,
            int summaryResource,
            int selected,
            int[] values,
            int[] labelResources,
            boolean enabled,
            IntWriter writer) {
        String rowTitle = text(screenContext, titleResource);
        String[] labels = new String[labelResources.length];
        String[] encodedValues = new String[values.length];
        String selectedLabel = "";
        for (int i = 0; i < values.length; i++) {
            labels[i] = text(screenContext, labelResources[i]);
            encodedValues[i] = Integer.toString(values[i]);
            if (values[i] == selected) selectedLabel = labels[i];
        }
        String currentLabel = selectedLabel;
        return new GboardPatchesSettingsContract.SelectorRow(
                rowTitle,
                text(screenContext, summaryResource),
                currentLabel,
                enabled,
                () -> GboardPatchesSettingsContract.showChoiceDialog(
                        host, rowTitle, labels, encodedValues, Integer.toString(selected), "",
                        () -> { },
                        value -> {
                            try {
                                int parsed = Integer.parseInt(value);
                                save(host, screenContext, rowTitle, writer.write(parsed));
                            } catch (NumberFormatException invalid) {
                                Log.w(TAG, "Invalid Key Press Visual Effects selection");
                                GboardPatchesSettingsContract.showMessage(host,
                                        text(screenContext,
                                                R.string.gboard_patches_dialog_error_save_failed));
                            }
                        }));
    }

    private void save(GboardPatchesSettingsContract.FeatureHost host, Context screenContext,
            String setting, boolean saved) {
        if (!saved) {
            Log.w(TAG, "Failed to save Key Press Visual Effects " + setting);
            GboardPatchesSettingsContract.showMessage(host,
                    text(screenContext, R.string.gboard_patches_dialog_error_save_failed));
        }
        GboardPatchesSettingsContract.refresh(host);
    }

    private static int[] backgroundValues() {
        return new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8};
    }

    private static int[] backgroundLabels() {
        return new int[]{
                R.string.gboard_patches_key_effects_off,
                R.string.gboard_patches_key_effects_splash,
                R.string.gboard_patches_key_effects_bubbles,
                R.string.gboard_patches_key_effects_watercolor,
                R.string.gboard_patches_key_effects_soft_halo,
                R.string.gboard_patches_key_effects_watercolor_wave,
                R.string.gboard_patches_key_effects_color_wave,
                R.string.gboard_patches_key_effects_color_sweep,
                R.string.gboard_patches_key_effects_blossom};
    }

    private static int[] keyColorValues() {
        return new int[]{0, 1, 2, 3, 4, 5, 6};
    }

    private static int[] keyColorLabels() {
        return new int[]{
                R.string.gboard_patches_key_effects_off,
                R.string.gboard_patches_key_effects_paw,
                R.string.gboard_patches_key_effects_solid,
                R.string.gboard_patches_key_effects_watercolor,
                R.string.gboard_patches_key_effects_ink_drop,
                R.string.gboard_patches_key_effects_gradient,
                R.string.gboard_patches_key_effects_border};
    }

    private static int[] paletteValues() {
        return new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8};
    }

    private static int[] paletteLabels() {
        return new int[]{
                R.string.gboard_patches_key_effects_palette_rainbow,
                R.string.gboard_patches_key_effects_palette_mint_sky,
                R.string.gboard_patches_key_effects_palette_pastel_pop,
                R.string.gboard_patches_key_effects_palette_ocean_teal,
                R.string.gboard_patches_key_effects_palette_peach_sky,
                R.string.gboard_patches_key_effects_palette_spring,
                R.string.gboard_patches_key_effects_palette_sunset_berry,
                R.string.gboard_patches_key_effects_palette_neon_violet,
                R.string.gboard_patches_key_effects_palette_emerald_ice};
    }

    private static String text(Context context, int resource) {
        return GboardSettingsText.get(context, resource);
    }

    private interface IntWriter {
        boolean write(int value);
    }
}
