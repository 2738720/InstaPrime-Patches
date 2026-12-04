package app.morphe.patches.instaprime.premium

import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val SUBSCRIPTION_MANAGER = "Lcom/primemods/module/subscription/SubscriptionManager;"
private const val SP_UTILS = "Lcom/primemods/utils/SPUtils;"
private const val IG_UTILS = "Lcom/primemods/utils/IGUtils;"

private const val FAR_FUTURE_MS = "4102444800000L"

/** Resolves to the smallest matching method, so obfuscation renames and
 *  instruction drift between InstaPrime releases do not break resolution. */

private fun MutableClass.forceLong(original: MutableMethod, registers: Int, fallback: String) {
    val rebuilt = MutableMethod(
        ImmutableMethod(
            original.definingClass,
            original.name,
            original.parameters,
            original.returnType,
            original.accessFlags and AccessFlags.NATIVE.value.inv(),
            original.annotations,
            original.hiddenApiRestrictions,
            MutableMethodImplementation(registers),
        ),
    ).apply {
        addInstructionsWithLabels(
            0,
            """
                const-string v0, "unlock_expiry"
                invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :original
                const-wide v0, $FAR_FUTURE_MS
                return-wide v0
                :original
                $fallback
                return-wide v0
            """.trimIndent(),
        )
    }

    methods.remove(original)
    methods.add(rebuilt)
}

@Suppress("unused")
val instaPrimePremiumPatch = bytecodePatch(
    name = "Enable Premium",
    description = "Enables an unlimited local Premium subscription and removes the forced update.",
) {
    compatibleWith(
        *PRIME_PACKAGES.map {
            Compatibility(name = if (it == "com.instaprime.android") "InstaPrime Clone" else "InstaPrime Unclone", packageName = it, targets = listOf(app.morphe.patcher.patch.AppTarget(version = null)))
        }.toTypedArray(),
    )

    dependsOn(
		instaPrimeSpoofSignaturePatch,
		instaPrimeAboutPatch,
		instaPrimeBannerPatch,
		instaPrimeNoUpdatePatch,
		instaPrimeServerBlockMessagePatch,
	)

    execute {
        val sub = mutableClassDefByOrNull(SUBSCRIPTION_MANAGER)
            ?: throw PatchException("SubscriptionManager not found — InstaPrime may have moved it.")
        val sp = mutableClassDefByOrNull(SP_UTILS)
            ?: throw PatchException("SPUtils not found.")

        sub.pick(emptyList(), "Z")
            ?.let { sub.forceBoolean(it, false) }
            ?: throw PatchException("No ()Z entitlement method in SubscriptionManager.")

        sub.pick(listOf("Landroid/content/Context;"), "Z")
            ?.let { sub.forceBoolean(it, true) }
            ?: throw PatchException("No (Context)Z entitlement method in SubscriptionManager.")

        mutableClassDefByOrNull(IG_UTILS)?.let { ig ->
            ig.pick(listOf("Ljava/lang/String;", "Lcom/primemods/presenter/PrivateCallback;"), "V")
                ?.let { old ->
                    val rebuilt = MutableMethod(
                        ImmutableMethod(
                            old.definingClass,
                            old.name,
                            old.parameters,
                            old.returnType,
                            old.accessFlags and AccessFlags.NATIVE.value.inv(),
                            old.annotations,
                            old.hiddenApiRestrictions,
                            MutableMethodImplementation(3),
                        ),
                    ).apply {
                        addInstructionsWithLabels(
                            0,
                            """
                                const/4 v0, 0x0
                                invoke-interface {p1, v0}, Lcom/primemods/presenter/PrivateCallback;->onResult(Z)V
                                return-void
                            """.trimIndent(),
                        )
                    }
                    ig.methods.remove(old)
                    ig.methods.add(rebuilt)
                }

            ig.pick(emptyList(), "Ljava/lang/String;", name = "getIgObject")?.let { old ->
                val rebuilt = MutableMethod(
                    ImmutableMethod(
                        old.definingClass,
                        old.name,
                        old.parameters,
                        old.returnType,
                        old.accessFlags and AccessFlags.NATIVE.value.inv(),
                        old.annotations,
                        old.hiddenApiRestrictions,
                        MutableMethodImplementation(1),
                    ),
                ).apply {
                    addInstructionsWithLabels(
                        0,
                        "const-string v0, \"welcometoinstaprime\"\nreturn-object v0",
                    )
                }
                ig.methods.remove(old)
                ig.methods.add(rebuilt)
            }
        }

        // Permanence: the unlock expiry always resolves far in the future.
        sp.pick(listOf("Ljava/lang/String;", "J"), "J", name = "getLong")?.let { old ->
            sp.forceLong(
                old,
                5,
                """
                    invoke-static {}, $SP_UTILS->getPreferences()Landroid/content/SharedPreferences;
                    move-result-object v0
                    invoke-interface {v0, p0, p1, p2}, Landroid/content/SharedPreferences;->getLong(Ljava/lang/String;J)J
                    move-result-wide v0
                """.trimIndent(),
            )
        }

        sp.pick(listOf("Ljava/lang/String;"), "J", name = "getLong")?.let { old ->
            sp.forceLong(
                old,
                4,
                """
                    invoke-static {}, $SP_UTILS->getPreferences()Landroid/content/SharedPreferences;
                    move-result-object v0
                    const-wide/16 v1, 0x0
                    invoke-interface {v0, p0, v1, v2}, Landroid/content/SharedPreferences;->getLong(Ljava/lang/String;J)J
                    move-result-wide v0
                """.trimIndent(),
            )
        }
    }
}