package dev.blakeharris.database.credential

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

/**
 * Provides database operations for stored credentials.
 */
@Dao
interface CredentialDao {

    /**
     * Observes credential previews ordered alphabetically by name.
     */
    @Query("SELECT id, name, created_at, last_updated FROM credentials ORDER BY name COLLATE NOCASE ASC")
    fun previews(): Flow<List<CredentialPreview>>

    /**
     * Returns the credential with [id] or `null` if none exist.
     */
    @Query("SELECT * FROM credentials WHERE id = :id")
    suspend fun getById(id: String): CredentialEntity?

    /**
     * Returns `true` if a credential other than [excludingId] already uses [name].
     */
    @Query(
        """
            SELECT EXISTS(
                SELECT 1 FROM credentials
                WHERE name = :name AND (:excludingId IS NULL OR id != :excludingId)
            )
        """
    )
    suspend fun isNameTaken(name: String, excludingId: String? = null): Boolean

    /**
     * Inserts [credential] into the credentials table.
     */
    @Insert
    suspend fun add(credential: CredentialEntity)

    /**
     * Updates the name, payload, and lastUpdated time of the credential with [id] and returns the number of affected
     * rows.
     */
    @Query("UPDATE credentials SET name = :name, payload = :payload, last_updated = :lastUpdated WHERE id = :id")
    suspend fun update(id: String, name: String, payload: ByteArray, lastUpdated: Long): Int

    /**
     * Deletes the credential with [id] and returns the number of affected rows.
     */
    @Query("DELETE FROM credentials WHERE id = :id")
    suspend fun deleteById(id: String): Int
}
