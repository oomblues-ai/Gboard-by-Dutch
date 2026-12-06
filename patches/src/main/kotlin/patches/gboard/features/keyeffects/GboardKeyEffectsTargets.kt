package patches.gboard.features.keyeffects

import patches.gboard.shared.GboardMethodTarget

internal object GboardKeyEffectsTargets {
    private const val INPUT_METHOD_SERVICE = "Lafae;"

    val onStartInput = lifecycle(
        "onStartInput",
        "Landroid/view/inputmethod/EditorInfo;",
        "Z",
    )
    val onStartInputView = lifecycle(
        "onStartInputView",
        "Landroid/view/inputmethod/EditorInfo;",
        "Z",
    )

    private fun lifecycle(name: String, vararg parameters: String) =
        GboardMethodTarget(INPUT_METHOD_SERVICE, name, parameters.toList(), "V")
}
