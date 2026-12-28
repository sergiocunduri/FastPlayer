package com.sergiocunduri.fastplayer.data.security

import com.sergiocunduri.fastplayer.domain.provider.PlayerCredentialFailure
import com.sergiocunduri.fastplayer.domain.provider.ProviderSetupFailure
import com.sergiocunduri.fastplayer.domain.provider.ProviderSetupFailureKind

class CredentialDecryptionException(
    message: String = MESSAGE,
    cause: Throwable? = null
) : PlayerCredentialFailure(message, cause), ProviderSetupFailure {
    override val kind: ProviderSetupFailureKind = ProviderSetupFailureKind.CREDENTIALS_UNREADABLE

    companion object {
        const val MESSAGE = "Stored credentials are no longer readable. Please re-enter your provider credentials."
    }
}
