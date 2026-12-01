package dev.blakeharris.data

/**
 * Thrown when a credential can't be stored because another already uses its name.
 *
 * @property name The name that is already taken
 */
internal class DuplicateCredentialNameException(val name: String, cause: Throwable? = null) :
    Exception("A credential named \"$name\" already exists", cause)
