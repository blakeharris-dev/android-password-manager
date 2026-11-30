package dev.blakeharris.crypto

import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeysetHandle
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.aead.PredefinedAeadParameters

internal fun inMemoryCryptoService(): CryptoService {
    AeadConfig.register()
    val aead = KeysetHandle
        .generateNew(PredefinedAeadParameters.AES256_GCM)
        .getPrimitive(RegistryConfiguration.get(), Aead::class.java)

    return TinkCryptoService(aead)
}
