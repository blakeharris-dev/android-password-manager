package dev.blakeharris.common.utils

import java.util.UUID.randomUUID

/**
 * Creates unique identifiers for new records.
 */
fun interface IdGenerator {
    fun newId(): String
}

/**
 * [IdGenerator] that produces random UUIDs.
 */
internal class UuidGenerator : IdGenerator {
    override fun newId(): String = randomUUID().toString()
}
