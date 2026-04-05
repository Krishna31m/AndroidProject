package com.ndhrw.data.local.dao
import androidx.lifecycle.LiveData
import androidx.room.*
import com.ndhrw.data.local.entity.UserEntity

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)
    @Update
    suspend fun updateUser(user: UserEntity)
    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    suspend fun getUserByUid(uid: String): UserEntity?
    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    fun getUserLive(uid: String): LiveData<UserEntity?>
    @Query("SELECT * FROM users WHERE healthId = :healthId LIMIT 1")
    suspend fun getUserByHealthId(healthId: String): UserEntity?
    @Query("DELETE FROM users")
    suspend fun clearAll()
}
