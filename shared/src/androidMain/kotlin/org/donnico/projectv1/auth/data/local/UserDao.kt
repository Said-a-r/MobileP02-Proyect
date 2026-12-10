package org.donnico.projectv1.auth.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface UserDao {
    @Query("SELECT COUNT(*) FROM app_user")
    suspend fun countUsers(): Long

    @Query("SELECT * FROM app_user WHERE username = :username LIMIT 1")
    suspend fun findByUsername(username: String): UserEntity?

    @Query("SELECT * FROM app_user WHERE role = :role ORDER BY name COLLATE NOCASE")
    suspend fun getByRole(role: String): List<UserEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: UserEntity)

    @Query("UPDATE app_user SET name = :name WHERE username = :username")
    suspend fun updateName(username: String, name: String)

    @Query("UPDATE app_user SET password = :password WHERE username = :username")
    suspend fun updatePassword(username: String, password: String)

    @Query("UPDATE app_user SET active = :active WHERE username = :username")
    suspend fun setActive(username: String, active: Boolean)
}
