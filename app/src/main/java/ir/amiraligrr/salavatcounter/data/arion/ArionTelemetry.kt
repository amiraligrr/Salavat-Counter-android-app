package ir.amiraligrr.salavatcounter.data.arion

import android.util.Log
import com.amiraligrr.arion.ARION
import ir.amiraligrr.salavatcounter.BuildConfig

/**
 * Safe, fire-and-forget wrapper around the official ARION SDK.
 *
 * Every enabled ARION module is optional from the app's point of view: analytics, records and
 * error reports must never block the UI, crash the app or prevent offline counting. The SDK
 * queues events offline and uploads them when connectivity returns.
 */
object ArionTelemetry {
    private const val TAG = "ArionTelemetry"
    private const val MAX_PROPERTY_STRING = 400

    @Volatile
    private var baseProperties: Map<String, Any?> = emptyMap()

    /** Context attached to every event so usage can be segmented by app state. */
    fun updateContext(
        language: String,
        themeMode: String,
        themeStyle: String,
        isPremium: Boolean,
        isSignedIn: Boolean,
    ) {
        baseProperties = linkedMapOf(
            "language" to language,
            "theme_mode" to themeMode,
            "theme_style" to themeStyle,
            "premium" to isPremium,
            "signed_in" to isSignedIn,
            "account_mode" to if (isSignedIn) "arion" else "guest",
            "app_version" to BuildConfig.VERSION_NAME,
        )
    }

    fun screen(name: String, properties: Map<String, Any?> = emptyMap()) {
        dispatch {
            ARION.screen(name, mergeContext(properties))
        }
    }

    fun event(name: String, properties: Map<String, Any?> = emptyMap()) {
        dispatch {
            ARION.track(name, mergeContext(properties))
        }
    }

    fun record(schema: String, data: Map<String, Any?>) {
        dispatch {
            ARION.record(schema, cleanPrimitives(data)) { result ->
                result.onFailure { error ->
                    if (BuildConfig.DEBUG) Log.w(TAG, "ARION record $schema failed: ${error.message}")
                }
            }
        }
    }

    fun reportError(throwable: Throwable, context: Map<String, Any?> = emptyMap()) {
        dispatch {
            ARION.reportError(throwable, mergeContext(context))
        }
    }

    fun flush() {
        dispatch { ARION.flush() }
    }

    private fun dispatch(block: () -> Unit) {
        runCatching {
            if (!ARION.isInitialized()) return@runCatching
            block()
        }.onFailure { error ->
            if (BuildConfig.DEBUG) Log.w(TAG, "ARION call failed: ${error.message}")
        }
    }

    private fun mergeContext(properties: Map<String, Any?>): Map<String, Any?> {
        val merged = LinkedHashMap<String, Any?>(baseProperties)
        merged.putAll(cleanPrimitives(properties))
        return merged
    }

    private fun cleanPrimitives(source: Map<String, Any?>): Map<String, Any?> {
        val result = LinkedHashMap<String, Any?>()
        for ((key, value) in source) {
            if (!key.matches(Regex("^[a-z][a-z0-9_]{0,47}$"))) continue
            when (value) {
                null -> Unit
                is String -> result[key] = value.take(MAX_PROPERTY_STRING)
                is Boolean -> result[key] = value
                is Int, is Long, is Double, is Float -> result[key] = value
                is Enum<*> -> result[key] = value.name.lowercase()
                is List<*> -> result[key] = value.take(25).mapNotNull { item ->
                    when (item) {
                        is String -> item.take(120)
                        is Number, is Boolean -> item
                        else -> null
                    }
                }
                else -> Unit
            }
        }
        return result
    }
}
