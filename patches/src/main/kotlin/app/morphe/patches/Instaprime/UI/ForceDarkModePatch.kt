package app.morphe.patches.instaprime.premium

import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

private const val SP_UTILS = "Lcom/primemods/utils/SPUtils;"

@Suppress("unused")
val instaPrimeForceDarkModePatch = bytecodePatch(
    name = "Force dark mode",
    description = "Always reports dark mode as enabled, whatever the stored setting says.",
) {
    compatibleWith(
        *PRIME_PACKAGES.map {
            Compatibility(name = if (it == "com.instaprime.android") "InstaPrime Clone" else "InstaPrime Unclone", packageName = it, targets = listOf(app.morphe.patcher.patch.AppTarget(version = null)))
        }.toTypedArray(),
    )

    execute {
        val sp = mutableClassDefByOrNull(SP_UTILS)
            ?: throw PatchException("SPUtils not found.")

        val target = sp.pick(listOf("Ljava/lang/String;", "Z"), "Z", name = "getBoolean")
            ?: throw PatchException("No getBoolean(String, Z) in SPUtils.")

        sp.forceOnKeyContains(
            target,
            keys = listOf("dark", "night", "theme_mode"),
            registers = 4,
            onMatch = "const/4 v0, 0x1",
            fallback = """
                invoke-static {}, $SP_UTILS->getPreferences()Landroid/content/SharedPreferences;
                move-result-object v0
                invoke-interface {v0, p0, p1}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
                move-result v0
            """.trimIndent(),
        )
    }
}