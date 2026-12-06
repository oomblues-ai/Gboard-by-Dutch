package patches.gboard.features.keyeffects

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import patches.gboard.Constants.COMPATIBILITY_GBOARD
import patches.gboard.shared.findMutableMethodOrThrow
import patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import patches.gboard.shared.isMethodReference
import patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import patches.gboard.shared.runtimeabi.RuntimeCallId

internal val gboardKeyEffectsLifecyclePatch = bytecodePatch(
    description = "Start the key-press visual effects observer for each Gboard input session.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        listOf(
            GboardKeyEffectsTargets.onStartInput,
            GboardKeyEffectsTargets.onStartInputView,
        ).forEach { target ->
            val method = findMutableMethodOrThrow(target)
            method.applyKeyEffectsEntryDelegate()
        }
    }
}

private fun MutableMethod.applyKeyEffectsEntryDelegate() {
    val call = RuntimeCallId.KEY_EFFECTS_RUNTIME_ON_INPUT_SESSION_STARTED
    val abi = RuntimeAbiCatalog.abi(call)
    val instructions = implementation?.instructions
        ?: error("No instructions in $definingClass->$name")
    val existing = instructions.count { it.isMethodReference(abi.reference) }
    if (existing > 0) {
        check(existing == 1 && instructions[0].isMethodReference(abi.reference)) {
            "Malformed key-effects entry delegate in $definingClass->$name"
        }
        return
    }
    addInstructions(0, RuntimeCallEmitter.invoke(call, "p0"))
}
