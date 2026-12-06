package patches.gboard.features.keyeffects

import app.morphe.patcher.patch.resourcePatch
import patches.gboard.features.featureflags.applyFeatureMarker
import patches.gboard.Constants.COMPATIBILITY_GBOARD

internal val gboardKeyEffectsFeatureMarkerPatch = resourcePatch(
    description = "Mark Key Press Visual Effects as available in Gboard settings.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(KEY_EFFECTS_FEATURE_MARKER_NAME)
    }
}

private const val KEY_EFFECTS_FEATURE_MARKER_NAME =
    "dev.jason.gboardpatches.feature.key_press_effects"
