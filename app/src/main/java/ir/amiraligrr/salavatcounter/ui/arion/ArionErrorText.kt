package ir.amiraligrr.salavatcounter.ui.arion

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import ir.amiraligrr.salavatcounter.R
import ir.amiraligrr.salavatcounter.data.arion.ArionLoginError

@Composable
fun arionLoginErrorText(error: ArionLoginError): String = stringResource(
    when (error) {
        ArionLoginError.CANCELLED -> R.string.arion_login_cancelled
        ArionLoginError.UNAVAILABLE -> R.string.arion_login_unavailable
        ArionLoginError.DISABLED -> R.string.arion_login_disabled
        ArionLoginError.FAILED -> R.string.arion_login_failed
    },
)
