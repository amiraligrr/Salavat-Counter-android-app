package ir.amiraligrr.salavatcounter.data.arion

import android.app.Activity
import android.content.Intent
import com.amiraligrr.arion.ARION
import com.amiraligrr.arion.ARIONIdentity
import com.amiraligrr.arion.ArionException
import com.amiraligrr.arion.ArionUser
import ir.amiraligrr.salavatcounter.ui.arion.ArionWebAuthActivity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class ArionLoginError {
    CANCELLED,
    UNAVAILABLE,
    DISABLED,
    FAILED,
}

data class ArionAccountState(
    val isSignedIn: Boolean = false,
    val isBusy: Boolean = false,
    val user: ArionUser? = null,
    val lastError: ArionLoginError? = null,
    val loginAvailable: Boolean = true,
)

/**
 * Owns the Login with ARION flow for the app.
 *
 * The official SDK performs OAuth 2.0 Authorization Code + PKCE S256 in the system browser,
 * exchanges the code, links this installation to the ARION account and refreshes tokens. No
 * ARION password, OTP or client secret ever enters this app.
 */
class ArionAccountRepository {
    private val _state = MutableStateFlow(initialState())

    val state: StateFlow<ArionAccountState> = _state.asStateFlow()

    private val authListener = ARIONIdentity.AuthListener { user ->
        if (user != null) {
            applySignedIn(user)
        } else {
            _state.update { it.copy(isSignedIn = false, user = null, isBusy = false) }
        }
    }

    init {
        runCatching { ARIONIdentity.addAuthListener(authListener) }
        syncFromSdk()
    }

    fun syncFromSdk() {
        val signedIn = runCatching { ARIONIdentity.isSignedIn() }.getOrDefault(false)
        val user = if (signedIn) runCatching { ARIONIdentity.currentUser() }.getOrNull() else null
        _state.value = ArionAccountState(
            isSignedIn = user != null,
            user = user,
            loginAvailable = isLoginAvailable(),
        )
    }

    fun isLoginAvailable(): Boolean =
        runCatching { ARION.config.getBool("identity_login_enabled", true) }.getOrDefault(true)

    fun clearError() {
        _state.update { it.copy(lastError = null) }
    }

    fun login(activity: Activity) {
        if (_state.value.isBusy) return
        _state.update { it.copy(isBusy = true, lastError = null) }
        ArionTelemetry.event("arion_login_started")
        runCatching {
            val callback: (Result<ArionUser>) -> Unit = { result ->
                result.onSuccess { user ->
                    applySignedIn(user)
                }.onFailure { throwable ->
                    val mapped = mapError(throwable as? ArionException)
                    _state.update { it.copy(isBusy = false, lastError = mapped) }
                    ArionTelemetry.event("arion_login_failed", mapOf("error" to mapped.name.lowercase()))
                }
            }
            // Prefer the in-app browser so custom-scheme callbacks return reliably on every device.
            val launcher = ARIONIdentity.BrowserLauncher { hostActivity, url ->
                runCatching {
                    hostActivity.startActivity(
                        Intent(hostActivity, ArionWebAuthActivity::class.java)
                            .putExtra(ArionWebAuthActivity.EXTRA_AUTH_URL, url),
                    )
                    true
                }.getOrDefault(false)
            }
            ARIONIdentity.loginWithLauncher(activity, launcher, callback)
        }.onFailure { throwable ->
            val mapped = mapError(throwable as? ArionException)
            _state.update { it.copy(isBusy = false, lastError = mapped) }
            ArionTelemetry.event("arion_login_failed", mapOf("error" to mapped.name.lowercase()))
        }
    }

    fun refreshProfile() {
        if (_state.value.isBusy || !_state.value.isSignedIn) return
        _state.update { it.copy(isBusy = true, lastError = null) }
        runCatching {
            val callback: (Result<ArionUser>) -> Unit = { result ->
                result.onSuccess { user ->
                    _state.update { it.copy(isBusy = false, user = user, lastError = null) }
                    ArionTelemetry.event("arion_profile_refreshed", mapOf("success" to true))
                }.onFailure { throwable ->
                    val mapped = mapError(throwable as? ArionException)
                    _state.update { it.copy(isBusy = false, lastError = mapped) }
                    ArionTelemetry.event(
                        "arion_profile_refreshed",
                        mapOf("success" to false, "error" to mapped.name.lowercase()),
                    )
                }
            }
            ARIONIdentity.refresh(callback)
        }.onFailure { throwable ->
            _state.update { it.copy(isBusy = false, lastError = mapError(throwable as? ArionException)) }
        }
    }

    fun logout() {
        if (_state.value.isBusy) return
        _state.update { it.copy(isBusy = true, lastError = null) }
        runCatching {
            val callback: (Result<Unit>) -> Unit = { result ->
                result.onSuccess {
                    _state.update {
                        it.copy(isSignedIn = false, user = null, isBusy = false, lastError = null)
                    }
                    ArionTelemetry.event("arion_logout")
                }.onFailure { throwable ->
                    val mapped = mapError(throwable as? ArionException)
                    _state.update { it.copy(isBusy = false, lastError = mapped) }
                    ArionTelemetry.event("arion_logout", mapOf("success" to false))
                }
            }
            ARIONIdentity.logout(callback)
        }.onFailure { throwable ->
            _state.update { it.copy(isBusy = false, lastError = mapError(throwable as? ArionException)) }
        }
    }

    private fun applySignedIn(user: ArionUser) {
        val wasSignedIn = _state.value.isSignedIn
        _state.update {
            it.copy(isSignedIn = true, user = user, isBusy = false, lastError = null)
        }
        if (!wasSignedIn) {
            ArionTelemetry.event(
                "arion_login_success",
                mapOf(
                    "has_username" to !user.username.isNullOrBlank(),
                    "has_display_name" to !user.displayName.isNullOrBlank(),
                ),
            )
        }
    }

    private fun mapError(error: ArionException?): ArionLoginError = when (error?.code) {
        "access_denied", "cancelled" -> ArionLoginError.CANCELLED
        "identity_disabled" -> ArionLoginError.DISABLED
        "identity_unavailable", "activity_unavailable", "browser_unavailable", "not_initialized" ->
            ArionLoginError.UNAVAILABLE
        else -> ArionLoginError.FAILED
    }

    private fun initialState(): ArionAccountState = ArionAccountState()
}
