package dev.blakeharris.crypto

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.security.KeyStore
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class KeysetStoreTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Before
    @After
    fun deleteKeys() {
        context.deleteSharedPreferences(EXPECTED_PREF_FILE)
        androidKeyStore().deleteEntry(EXPECTED_MASTER_KEY_ALIAS)
    }

    @Test
    fun keysetCreatedOnFirstUseIsReloadedOnNextUse() {
        val plaintext = "secret".encodeToByteArray()
        val associatedData = "credential:v1:a".encodeToByteArray()

        val ciphertext = KeysetStore(context).aead().encrypt(plaintext, associatedData)
        val reloaded = KeysetStore(context).aead()

        assertArrayEquals(plaintext, reloaded.decrypt(ciphertext, associatedData))
    }

    @Test
    fun masterKeyIsStoredInTheAndroidKeystoreUnderTheExpectedAlias() {
        KeysetStore(context).aead()

        assertTrue(androidKeyStore().containsAlias(EXPECTED_MASTER_KEY_ALIAS))
    }

    @Test
    fun keysetIsStoredInTheExpectedPreferencesFileUnderTheExpectedName() {
        KeysetStore(context).aead()

        val prefs = context.getSharedPreferences(EXPECTED_PREF_FILE, Context.MODE_PRIVATE)
        assertTrue(prefs.contains(EXPECTED_KEYSET_NAME))
    }

    private fun androidKeyStore(): KeyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }

    private companion object {
        const val EXPECTED_PREF_FILE = "credential_keyset_prefs"
        const val EXPECTED_KEYSET_NAME = "credential_keyset"
        const val EXPECTED_MASTER_KEY_ALIAS = "credential_master_key"
    }
}
