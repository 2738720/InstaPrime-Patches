package app.morphe.patches.instaprime.premium

import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch

private val ANALYTICS_TARGETS = listOf(
    "Lcom/google/firebase/analytics/FirebaseAnalytics;" to listOf("logEvent", "setAnalyticsCollectionEnabled"),
    "Lcom/appsflyer/AppsFlyerLib;" to listOf("start", "logEvent"),
    "Lcom/facebook/appevents/AppEventsLogger;" to listOf("logEvent"),
    "Lcom/adjust/sdk/Adjust;" to listOf("trackEvent"),
    "Lcom/google/android/gms/measurement/AppMeasurement;" to listOf("logEvent"),
)

@Suppress("unused")
val instaPrimeRemoveAnalyticsPatch = bytecodePatch(
    name = "Disable analytics",
    description = "Stops the bundled tracking SDKs from recording events.",
) {
    compatibleWith(
        *PRIME_PACKAGES.map {
            Compatibility(name = if (it == "com.instaprime.android") "InstaPrime Clone" else "InstaPrime Unclone", packageName = it, targets = listOf(app.morphe.patcher.patch.AppTarget(version = null)))
        }.toTypedArray(),
    )

    execute {
        ANALYTICS_TARGETS.forEach { (descriptor, names) ->
            val cd = mutableClassDefByOrNull(descriptor) ?: return@forEach

            cd.methods
                .filter { m -> m.name in names && m.returnType.toString() == "V" }
                .toList()
                .forEach { cd.forceVoid(it) }
        }
    }
}