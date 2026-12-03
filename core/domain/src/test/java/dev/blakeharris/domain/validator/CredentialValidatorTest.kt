package dev.blakeharris.domain.validator

import com.google.testing.junit.testparameterinjector.TestParameter
import com.google.testing.junit.testparameterinjector.TestParameterInjector
import dev.blakeharris.domain.validation.CredentialField
import dev.blakeharris.domain.validation.CredentialValidator
import dev.blakeharris.domain.validation.FieldError
import dev.blakeharris.model.CredentialSecrets
import dev.blakeharris.model.CredentialTestData
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(TestParameterInjector::class)
class CredentialValidatorTest {

    @Test
    fun `a valid credential has no errors`(@TestParameter case: ValidCase) {
        assertEquals(
            emptyMap<CredentialField, FieldError>(),
            CredentialValidator.validate(case.credentialName, case.secrets)
        )
    }

    @Test
    fun `an invalid field reports`(@TestParameter case: InvalidCase) {
        val errors = CredentialValidator.validate(case.credentialName, case.secrets)
        assertEquals(mapOf(case.field to case.error), errors)
    }

    @Test
    fun `every invalid field is reported`() {
        val secrets = CredentialTestData.minimalSecrets().copy(emailAddress = "", password = "")
        val errors = CredentialValidator.validate(name = "", secrets = secrets)

        assertEquals(
            mapOf(
                CredentialField.NAME to FieldError.REQUIRED,
                CredentialField.EMAIL_ADDRESS to FieldError.REQUIRED,
                CredentialField.PASSWORD to FieldError.REQUIRED
            ),
            errors
        )
    }

    enum class ValidCase(val credentialName: String, val secrets: CredentialSecrets) {
        MINIMAL("Netflix", CredentialTestData.minimalSecrets()),
        COMPLETE("Netflix", CredentialTestData.completeSecrets()),
        NAME_AT_MAX_LENGTH("a".repeat(100), CredentialTestData.minimalSecrets()),
        PASSWORD_OF_SPACES("Netflix", CredentialTestData.minimalSecrets().copy(password = "   ")),
        NON_ASCII_NAME("Café ☕", CredentialTestData.minimalSecrets())
    }

    enum class InvalidCase(
        val credentialName: String,
        val secrets: CredentialSecrets,
        val field: CredentialField,
        val error: FieldError
    ) {
        NAME_EMPTY(
            "",
            CredentialTestData.minimalSecrets(),
            CredentialField.NAME,
            FieldError.REQUIRED
        ),
        NAME_BLANK(
            "   ",
            CredentialTestData.minimalSecrets(),
            CredentialField.NAME,
            FieldError.REQUIRED
        ),
        NAME_TOO_LONG(
            "a".repeat(101),
            CredentialTestData.minimalSecrets(),
            CredentialField.NAME,
            FieldError.TOO_LONG
        ),
        EMAIL_EMPTY(
            "Netflix",
            CredentialTestData.minimalSecrets().copy(emailAddress = ""),
            CredentialField.EMAIL_ADDRESS,
            FieldError.REQUIRED
        ),
        EMAIL_WITHOUT_AT(
            "Netflix",
            CredentialTestData.minimalSecrets().copy(emailAddress = "nan.example.com"),
            CredentialField.EMAIL_ADDRESS,
            FieldError.INVALID_FORMAT
        ),
        EMAIL_WITHOUT_DOMAIN_DOT(
            "Netflix",
            CredentialTestData.minimalSecrets().copy(emailAddress = "nan@example"),
            CredentialField.EMAIL_ADDRESS,
            FieldError.INVALID_FORMAT
        ),
        EMAIL_WITH_SPACE(
            "Netflix",
            CredentialTestData.minimalSecrets().copy(emailAddress = "nan @example.com"),
            CredentialField.EMAIL_ADDRESS,
            FieldError.INVALID_FORMAT
        ),
        PASSWORD_EMPTY(
            "Netflix",
            CredentialTestData.minimalSecrets().copy(password = ""),
            CredentialField.PASSWORD,
            FieldError.REQUIRED
        )
    }
}
