package dev.blakeharris.crypto

import com.google.testing.junit.testparameterinjector.TestParameter
import com.google.testing.junit.testparameterinjector.TestParameterInjector
import dev.blakeharris.model.CredentialSecrets
import dev.blakeharris.model.CredentialTestData
import java.security.GeneralSecurityException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(TestParameterInjector::class)
class SecretsPayloadCodecTest {

    @Test
    fun `encode writes the persisted format`(@TestParameter case: FormatCase) {
        assertEquals(case.json, SecretsPayloadCodec.encode(case.secrets))
    }

    @Test
    fun `decode reads the persisted format`(@TestParameter case: FormatCase) {
        assertEquals(case.secrets, SecretsPayloadCodec.decode(case.json))
    }

    @Test
    fun `decode ignores fields it doesn't know`() {
        val json = """{"v":1,"username":null,"email":"minimal@example.com","password":"password",""" +
            """"pin":null,"2fa":false,"notes":null,"addedLater":"value"}"""

        assertEquals(CredentialTestData.minimalSecrets(), SecretsPayloadCodec.decode(json))
    }

    @Test
    fun `decode throws when`(@TestParameter case: UnreadableCase) {
        assertThrows(GeneralSecurityException::class.java) {
            SecretsPayloadCodec.decode(case.json)
        }
    }

    enum class FormatCase(val secrets: CredentialSecrets, val json: String) {
        MINIMAL(
            CredentialTestData.minimalSecrets(),
            """{"v":1,"username":null,"email":"minimal@example.com","password":"password",""" +
                """"pin":null,"2fa":false,"notes":null}"""
        ),
        COMPLETE(
            CredentialTestData.completeSecrets(),
            """{"v":1,"username":"username","email":"complete@example.com","password":"password",""" +
                """"pin":"1234","2fa":true,"notes":"Some notes"}"""
        )
    }

    enum class UnreadableCase(val json: String) {
        IT_IS_NOT_JSON("not json"),
        IT_IS_EMPTY(""),
        A_REQUIRED_FIELD_IS_MISSING(
            """{"v":1,"username":null,"email":"minimal@example.com","pin":null,"2fa":false,"notes":null}"""
        ),
        A_FIELD_HAS_THE_WRONG_TYPE(
            """{"v":1,"username":null,"email":"minimal@example.com","password":"password",""" +
                """"pin":null,"2fa":"yes","notes":null}"""
        )
    }
}
