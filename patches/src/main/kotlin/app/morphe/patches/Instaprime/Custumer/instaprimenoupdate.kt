package app.morphe.patches.instaprime.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val GLOBALS = "Lcom/primemods/utils/Globals;"

private fun MutableClass.forceFalse(
    params: List<String>,
    name: String? = null,
): Boolean {
    fun candidates(useName: Boolean) = methods.filter { m ->
        m.parameterTypes.map { it.toString() } == params &&
            m.returnType.toString() == "Z" &&
            (!useName || name == null || m.name == name) &&
            !AccessFlags.NATIVE.isSet(m.accessFlags)
    }

    val pool = if (name != null) {
        candidates(true).ifEmpty { candidates(false) }
    } else {
        candidates(false)
    }

    val method = pool.minByOrNull {
        runCatching { it.implementation!!.instructions.size }.getOrDefault(Int.MAX_VALUE)
    } ?: return false

    val isStatic = AccessFlags.STATIC.isSet(method.accessFlags)
    val registers = method.parameterTypes.size + if (isStatic) 1 else 2

    val rebuilt = MutableMethod(
        ImmutableMethod(
            method.definingClass,
            method.name,
            method.parameters,
            method.returnType,
            method.accessFlags and AccessFlags.NATIVE.value.inv(),
            method.annotations,
            method.hiddenApiRestrictions,
            MutableMethodImplementation(registers),
        ),
    ).apply {
        addInstructionsWithLabels(0, "const/4 v0, 0x0\nreturn v0")
    }

    methods.remove(method)
    methods.add(rebuilt)
    return true
}

@Suppress("unused")
val instaPrimeNoUpdatePatch = bytecodePatch(
    name = "Disable update check",
    description = "Turns off the update check so no update dialog or forced update is shown.",
) {
    compatibleWith(
        *PRIME_PACKAGES.map {
            Compatibility(name = if (it == "com.instaprime.android") "InstaPrime Clone" else "InstaPrime Unclone", packageName = it, targets = listOf(app.morphe.patcher.patch.AppTarget(version = null)))
        }.toTypedArray(),
    )

    // Server-block handling belongs to the same group as the update check.
    dependsOn(instaPrimeServerBlockMessagePatch)

    execute {
        val globals = mutableClassDefByOrNull(GLOBALS)
            ?: throw PatchException("Globals not found.")

        val patched = globals.forceFalse(
            listOf("Ljava/lang/String;", "Ljava/lang/String;"),
            name = "A09",
        )

        if (!patched) {
            throw PatchException("No (String, String)Z update-check method in Globals.")
        }
    }
}