package app.morphe.patches.instaprime.premium

import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch

private val ACCESS_HINTS = listOf("Access", "Premium", "Gate", "Flag", "Entitlement")

@Suppress("unused")
val instaPrimeBlockedProfilePatch = bytecodePatch(
    name = "Unlock View Blocked Profile",
    description = "Best effort. Forces local access flags so the blocked-profile viewer opens without the server check.",
) {
    compatibleWith(
        *PRIME_PACKAGES.map {
            Compatibility(name = if (it == "com.instaprime.android") "InstaPrime Clone" else "InstaPrime Unclone", packageName = it, targets = listOf(app.morphe.patcher.patch.AppTarget(version = null)))
        }.toTypedArray(),
    )

    execute {
        classDefForEach { classDef ->
            if (ACCESS_HINTS.any { classDef.type.contains(it, ignoreCase = true) }) {
                val cd = mutableClassDefBy(classDef.type)
                cd.methods
                    .filter { m ->
                        m.returnType.toString() == "Z" &&
                            m.parameterTypes.size <= 1 &&
                            m.name != "<init>"
                    }
                    .toList()
                    .forEach { cd.forceBoolean(it, true) }
            }
        }
    }
}