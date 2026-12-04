package app.morphe.patches.instaprime.premium

import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

private const val SP_UTILS = "Lcom/primemods/utils/SPUtils;"
private const val GALLERY_PATH = "/storage/emulated/0/DCIM/InstaPrime"

@Suppress("unused")
val instaPrimeSaveToGalleryPatch = bytecodePatch(
    name = "Save downloads to gallery",
    description = "Points the default download path at DCIM so saved media shows up in the gallery immediately.",
) {
    compatibleWith(
        *PRIME_PACKAGES.map {
            Compatibility(name = if (it == "com.instaprime.android") "InstaPrime Clone" else "InstaPrime Unclone", packageName = it, targets = listOf(app.morphe.patcher.patch.AppTarget(version = null)))
        }.toTypedArray(),
    )

    execute {
        val sp = mutableClassDefByOrNull(SP_UTILS)
            ?: throw PatchException("SPUtils not found.")

        sp.pick(listOf("Ljava/lang/String;"), "Ljava/lang/String;", name = "getString")?.let { m ->
            sp.forceOnKeyContains(
                m,
                keys = listOf("download_path", "save_path", "download_dir"),
                registers = 2,
                onMatch = "const-string v0, \"$GALLERY_PATH\"\nreturn-object v0",
                fallback = """
                    invoke-static {}, $SP_UTILS->getPreferences()Landroid/content/SharedPreferences;
                    move-result-object v0
                    invoke-interface {v0, p0}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v0
                """.trimIndent(),
            )
        } ?: throw PatchException("No getString(String) in SPUtils.")
    }
}