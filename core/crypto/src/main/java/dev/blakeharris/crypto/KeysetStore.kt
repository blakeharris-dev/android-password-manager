package dev.blakeharris.crypto

import android.content.Context
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplate
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.aead.PredefinedAeadParameters
import com.google.crypto.tink.integration.android.AndroidKeysetManager

internal class KeysetStore(private val ctx: Context) {

    /**
     * Loads the keyset, creating it and the Keystore master key on first use, and returns an [Aead] for it.
     *
     * Talks to the Android Keystore, which can take a few hundred milliseconds the first time. Make sure the first
     * injection happens off the main thread, or warm it up in the background at startup.
     */
    fun aead(): Aead {
        AeadConfig.register()
        return AndroidKeysetManager.Builder()
            .withSharedPref(ctx, KEYSET_NAME, PREF_FILE)
            .withKeyTemplate(KEY_TEMPLATE)
            .withMasterKeyUri(MASTER_KEY_URI)
            .build()
            .keysetHandle
            .getPrimitive(RegistryConfiguration.get(), Aead::class.java)
    }

    private companion object {
        /**
         * The key under which the encrypted keyset is saved in [PREF_FILE].
         *
         * Changing this makes Tink generate a new keyset, so everything decrypted with the old one can no longer be
         * decrypted.
         */
        private const val KEYSET_NAME = "credential_keyset"

        /**
         * SharedPreferences file that holds the encrypted keyset.
         *
         * Must be excluded from backup and device transfer in `backup_rules.xml` and `data_extraction_rules.xml`: a
         * restored keyset can't be decrypted on another device, because the Keystore master key doesn't move with it.
         * Changing this has the same effect as changing [KEYSET_NAME].
         */
        private const val PREF_FILE = "credential_keyset_prefs"

        /**
         * Android Keystore alias of the master key that encrypts the keyset.
         *
         * Changing this makes Tink look for a key that doesn't exist, so the stored keyset can't be decrypted.
         */
        private const val MASTER_KEY_URI = "android-keystore://credential_master_key"

        /**
         * Encryption mode used **only when the keyset is first created**.
         *
         * Tink stores the key type inside the keyset, so changing this later has no effect on an existing install.
         * Moving to a different mode means rotating keys: add a new key to the keyset, make it the primary key, and
         * keep the old key so older ciphertexts still decrypt.
         */
        private val KEY_TEMPLATE: KeyTemplate = KeyTemplate.createFrom(PredefinedAeadParameters.AES256_GCM)
    }
}
