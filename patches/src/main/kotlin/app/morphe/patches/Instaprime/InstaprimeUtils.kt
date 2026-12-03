package app.morphe.patches.instaprime.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal val PRIME_PACKAGES = listOf(
    "com.instaprime.android",
    "com.instaprime.android.clone",
    "com.instaprime.android.premium",
    "com.instaprime.android.mod",
)

internal fun MutableClass.pick(
    params: List<String>,
    ret: String,
    name: String? = null,
): MutableMethod? {
    fun candidates(useName: Boolean) = methods.filter { m ->
        m.parameterTypes.map { it.toString() } == params &&
            m.returnType.toString() == ret &&
            (!useName || name == null || m.name == name) &&
            !AccessFlags.NATIVE.isSet(m.accessFlags)
    }

    val pool = if (name != null) candidates(true).ifEmpty { candidates(false) } else candidates(false)

    return pool.minByOrNull {
        runCatching { it.implementation!!.instructions.size }.getOrDefault(Int.MAX_VALUE)
    }
}

internal fun MutableClass.replace(method: MutableMethod, registers: Int, body: String) {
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
    ).apply { addInstructionsWithLabels(0, body) }

    methods.remove(method)
    methods.add(rebuilt)
}

internal fun MutableClass.forceBoolean(method: MutableMethod, value: Boolean) {
    val isStatic = AccessFlags.STATIC.isSet(method.accessFlags)
    replace(method, method.parameterTypes.size + if (isStatic) 1 else 2, "const/4 v0, 0x${if (value) 1 else 0}\nreturn v0")
}

internal fun MutableClass.forceVoid(method: MutableMethod) {
    val isStatic = AccessFlags.STATIC.isSet(method.accessFlags)
    replace(method, method.parameterTypes.size + if (isStatic) 1 else 2, "return-void")
}

/** Returns [onMatch] when the first String argument contains any of [keys], else runs [fallback]. */
internal fun MutableClass.forceOnKeyContains(
    method: MutableMethod,
    keys: List<String>,
    registers: Int,
    onMatch: String,
    fallback: String,
) {
    val checks = keys.mapIndexed { i, key ->
        """
            const-string v0, "$key"
            invoke-virtual {p0, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
            move-result v0
            if-nez v0, :skip$i
            goto :hit
            :skip$i
        """.trimIndent()
    }.joinToString("\n")

    replace(
        method,
        registers,
        """
            $checks
            $fallback
            goto :end
            :hit
            $onMatch
            :end
            return${if (method.returnType.toString() == "V") "-void" else ""}
        """.trimIndent(),
    )
}