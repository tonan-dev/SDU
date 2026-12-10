package com.example.sdustudents.db.user

import androidx.room.*

@Dao
interface UserDao {
    @Query("SELECT * FROM UserList")
    suspend fun getAll(): List<User>

    @Query("SELECT * FROM UserList WHERE :userID = userId")
    suspend fun loadByID(userID: String): User

    @Query("SELECT * FROM UserList WHERE :email = email")
    suspend fun loadByEmail(email: String): User

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: User)

    @Delete
    suspend fun delete(user: User)
}