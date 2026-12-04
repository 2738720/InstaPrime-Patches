package app.morphe.patches.instaprime.premium

import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch

private val SIG_HINTS = listOf(
    "Signature", "SignatureCheck", "SignatureUtils",
    "License", "LicenseUtils", "Certificate", "Integrity",
)

@Suppress("unused")
val instaPrimeSpoofSignaturePatch = bytecodePatch(
    name = "Spoof signature",
    description = "Makes InstaPrime's own signature and licence checks pass on a re-signed build.",
) {
    compatibleWith(
        *PRIME_PACKAGES.map {
            Compatibility(name = if (it == "com.instaprime.android") "InstaPrime Clone" else "InstaPrime Unclone", packageName = it, targets = listOf(app.morphe.patcher.patch.AppTarget(version = null)))
        }.toTypedArray(),
    )

    execute {
        var hits = 0

        classDefForEach { classDef ->
            if (SIG_HINTS.any { classDef.type.contains(it, ignoreCase = true) }) {
                val cd = mutableClassDefBy(classDef.type)
                cd.methods
                    .filter { m ->
                        m.returnType.toString() == "Z" &&
                            m.parameterTypes.size <= 1 &&
                            m.name != "<init>"
                    }
                    .toList()
                    .forEach { m ->
                        cd.forceBoolean(m, true)
                        hits++
                    }
            }
        }

        if (hits == 0) {
            throw app.morphe.patcher.patch.PatchException(
                "No signature-check class matched. See the discovery recipe in the README.",
            )
        }
    }
}