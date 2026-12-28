package org.donnico.projectv1.auth.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface UserDao {
    @Query("SELECT COUNT(*) FROM app_user")
    suspend fun countUsers(): Long

    @Query("SELECT * FROM app_user WHERE role = 'ADMIN' LIMIT 1")
    suspend fun findAdmin(): UserEntity?

    @Query("SELECT * FROM app_user WHERE username = :username COLLATE NOCASE LIMIT 1")
    suspend fun findByUsername(username: String): UserEntity?

    @Query("SELECT * FROM app_user WHERE role = :role ORDER BY name COLLATE NOCASE")
    suspend fun getByRole(role: String): List<UserEntity>

    @Query("SELECT * FROM app_user")
    suspend fun getAll(): List<UserEntity>

    @Query("DELETE FROM app_user")
    suspend fun deleteAll()

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: UserEntity)

    @Query("UPDATE app_user SET name = :name WHERE username = :username")
    suspend fun updateName(username: String, name: String)

    @Query("UPDATE app_user SET password = :password WHERE username = :username")
    suspend fun updatePassword(username: String, password: String)

    @Query("UPDATE app_user SET active = :active WHERE username = :username")
    suspend fun setActive(username: String, active: Boolean)

    @Query("UPDATE app_user SET username = :newUsername, name = :newUsername, password = :password WHERE username = :oldUsername")
    suspend fun updateAdminCredentials(oldUsername: String, newUsername: String, password: String)
}
