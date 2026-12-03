package dev.blakeharris.domain.validation

import dev.blakeharris.model.CredentialSecrets

/**
 * A field of a credential that validation can report on.
 */
enum class CredentialField { NAME, EMAIL_ADDRESS, PASSWORD }

/**
 * Why a field failed validation.
 */
enum class FieldError { REQUIRED, INVALID_FORMAT, TOO_LONG }

/**
 * Checks a credential's fields before it's saved.
 *
 * Expects values already normalised by the presentation layer.
 */
internal object CredentialValidator {

    const val MAX_NAME_LENGTH = 100
    val EMAIL_PATTERN = Regex("""^[^@\s]+@[^@\s]+\.[^@\s]+$""")

    /**
     * Validates [name] and [secrets].
     *
     * @return One error per invalid field, or an empty map if everything is valid.
     */
    fun validate(name: String, secrets: CredentialSecrets): Map<CredentialField, FieldError> = buildMap {
        when {
            name.isBlank() -> put(CredentialField.NAME, FieldError.REQUIRED)
            name.length > MAX_NAME_LENGTH -> put(CredentialField.NAME, FieldError.TOO_LONG)
        }

        when {
            secrets.emailAddress.isBlank() -> put(CredentialField.EMAIL_ADDRESS, FieldError.REQUIRED)

            !EMAIL_PATTERN.matches(secrets.emailAddress) ->
                put(CredentialField.EMAIL_ADDRESS, FieldError.INVALID_FORMAT)
        }

        // Not isBlank: a password made of spaces is weird, but not invalid.
        if (secrets.password.isEmpty()) {
            put(CredentialField.PASSWORD, FieldError.REQUIRED)
        }
    }
}
