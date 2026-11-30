package dev.blakeharris.database.credential

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

/**
 * Room entity representing a stored account credential.
 */
@Entity(
    tableName = "credentials",
    indices = [Index(value = ["name"], unique = true)]
)
data class CredentialEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(collate = ColumnInfo.NOCASE) val name: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "last_updated") val lastUpdated: Long,
    val payload: ByteArray
) {

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is CredentialEntity) return false
        return id == other.id &&
            name == other.name &&
            createdAt == other.createdAt &&
            lastUpdated == other.lastUpdated &&
            payload.contentEquals(other.payload)
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + name.hashCode()
        result = 31 * result + createdAt.hashCode()
        result = 31 * result + lastUpdated.hashCode()
        result = 31 * result + payload.contentHashCode()
        return result
    }

    override fun toString(): String =
        "CredentialEntity(id=$id, name=$name, createdAt=$createdAt, lastUpdated=$lastUpdated, payload=***)"

    fun toPreview(): CredentialPreview = CredentialPreview(
        id = id,
        name = name,
        createdAt = createdAt,
        lastUpdated = lastUpdated
    )
}
